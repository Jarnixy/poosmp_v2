package embinmc.mod.poosmp.item;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;

/** Server-side behaviour for enchantments that can't be expressed as enchantment data. */
public interface PooEnchantmentEvents {
    float LIFESTEAL_PER_LEVEL = 0.1F;
    float RIFTSTRIKE_CHANCE = 0.25F;
    int CURSE_OF_POO_ONE_IN = 1200; // ticks, so about once a minute

    static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, baseDamage, damageTaken, blocked) -> {
            if (blocked || !(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return; // melee only
            Level level = victim.level();
            ItemStack weapon = attacker.getMainHandItem();
            int lifesteal = PooEnchantments.level(level, weapon, PooEnchantments.LIFESTEAL);
            if (lifesteal > 0) attacker.heal(damageTaken * LIFESTEAL_PER_LEVEL * lifesteal);
            if (victim.isAlive() && PooEnchantments.level(level, weapon, PooEnchantments.RIFTSTRIKE) > 0 && level.getRandom().nextFloat() < RIFTSTRIKE_CHANCE)
                new TeleportRandomlyConsumeEffect().apply(level, weapon, victim); // chorus fruit teleport
        });

        // Replant: harvesting a fully grown crop with a Replant hoe puts it back, paid with one of its seeds
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide() || !(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)
                    || PooEnchantments.level(level, player.getMainHandItem(), PooEnchantments.REPLANT) == 0) return;
            Item seed = crop.asItem();
            ItemEntity droppedSeed = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1), e -> e.getItem().is(seed))
                    .stream().findFirst().orElse(null);
            if (droppedSeed != null) {
                droppedSeed.getItem().shrink(1);
            } else { // Magnet already put the drops in the inventory
                int slot = player.getInventory().findSlotMatchingItem(new ItemStack(seed));
                if (slot < 0) return;
                player.getInventory().removeItem(slot, 1);
            }
            level.setBlockAndUpdate(pos, crop.getStateForAge(0));
        });

        ServerTickEvents.END_WORLD_TICK.register(level -> {
            for (ServerPlayer player : level.players()) {
                ItemStack held = player.getMainHandItem();
                if (!held.isEmpty() && level.getRandom().nextInt(CURSE_OF_POO_ONE_IN) == 0
                        && PooEnchantments.level(level, held, PooEnchantments.CURSE_OF_POO) > 0)
                    player.drop(true); // like pressing Ctrl+Q
            }
        });
    }
}
