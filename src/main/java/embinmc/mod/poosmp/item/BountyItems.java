package embinmc.mod.poosmp.item;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Items in #poosmp:bounty_items: dropped when another player kills you (even with keepInventory), never despawn,
 * can't be destroyed, come back to spawn from the void, and their position is broadcast while they lie on the ground.
 */
public interface BountyItems {
    int ANNOUNCE_EVERY_TICKS = 20 * 60;
    Map<ItemEntity, Long> TRACKED = new HashMap<>(); // dropped bounty item -> game time of last announcement (-1 = not yet)

    static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof ServerPlayer victim) || !(source.getEntity() instanceof Player killer) || killer == victim) return;
            Inventory inventory = victim.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (inventory.getItem(slot).is(PooItemTags.BOUNTY_ITEMS)) // still there only when keepInventory is on
                    victim.level().addFreshEntity(new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(), inventory.removeItemNoUpdate(slot)));
            }
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (!(entity instanceof ItemEntity item) || !item.getItem().is(PooItemTags.BOUNTY_ITEMS)) return;
            item.setUnlimitedLifetime();
            item.setInvulnerable(true); // lava, fire, cactus, explosions
            item.setGlowingTag(true);
            TRACKED.put(item, -1L);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.overworld().getGameTime();
            List<ItemEntity> fellIntoVoid = new ArrayList<>(); // teleport after the loop: it can re-fire ENTITY_LOAD
            for (Map.Entry<ItemEntity, Long> entry : TRACKED.entrySet()) {
                ItemEntity item = entry.getKey();
                if (item.isRemoved()) continue;
                if (item.getY() < item.level().getMinY()) {
                    fellIntoVoid.add(item);
                } else if ((item.onGround() || item.isInWater() || item.isInLava())
                        && (entry.getValue() < 0 || now - entry.getValue() >= ANNOUNCE_EVERY_TICKS)) {
                    entry.setValue(now);
                    announce(server, item);
                }
            }
            TRACKED.keySet().removeIf(ItemEntity::isRemoved); // picked up, merged, unloaded or moved
            fellIntoVoid.forEach(item -> backToSpawn(server, item));
        });
    }

    private static void announce(MinecraftServer server, ItemEntity item) {
        BlockPos pos = item.blockPosition();
        server.getPlayerList().broadcastSystemMessage(Component.literal("⚠ ").append(item.getItem().getHoverName())
                .append(" is lying at %d %d %d in the %s!".formatted(pos.getX(), pos.getY(), pos.getZ(), item.level().dimension().identifier().getPath()))
                .withStyle(ChatFormatting.GOLD), false);
    }

    private static void backToSpawn(MinecraftServer server, ItemEntity item) {
        LevelData.RespawnData spawn = server.overworld().getRespawnData();
        ServerLevel level = server.getLevel(spawn.dimension());
        if (level == null) level = server.overworld();
        item.setDeltaMovement(Vec3.ZERO);
        item.teleport(new TeleportTransition(level, Vec3.atBottomCenterOf(spawn.pos().above()), Vec3.ZERO, 0, 0, TeleportTransition.DO_NOTHING));
    }
}
