package embinmc.mod.poosmp.item;

import com.mojang.brigadier.arguments.StringArgumentType;
import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.item.component.PooComponents;
import embinmc.mod.poosmp.misc.PooSavedData;
import embinmc.mod.poosmp.misc.PooUtil;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * What the Abyssal Crown does for whoever wears it:
 * Royal Tax (cut of every /sell), Reign (grows every 30 min worn without dying), Crown's Mercy (a totem every 20 min),
 * Royal Presence (normal hostile mobs ignore you, see MobMixin) and /decree.
 */
public final class RoyalCrown {
    public static final double TAX_RATE = 0.02;
    public static final int TICKS_PER_REIGN_LEVEL = 20 * 60 * 30;
    public static final int MAX_REIGN = 5;
    private static final int MERCY_COOLDOWN = 20 * 60 * 20;
    private static final long DECREE_COOLDOWN = 20 * 60 * 5;
    private static final Identifier REIGN_HEALTH = PooSMPMod.id("crown_reign_health");
    private static final Identifier REIGN_STRENGTH = PooSMPMod.id("crown_reign_strength");
    private static final Identifier REIGN_SPEED = PooSMPMod.id("crown_reign_speed");
    private static final Identifier LONG_LIVE_THE_KING = PooSMPMod.id("poosmp/long_live_the_king");
    private static final Map<UUID, Long> LAST_DECREE = new HashMap<>();

    private RoyalCrown() {}

    public static boolean isWearing(@Nullable Entity entity) {
        return entity instanceof ServerPlayer player && player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof AbyssalCrownItem;
    }

    public static @Nullable ServerPlayer wearer(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) if (isWearing(player)) return player;
        return null;
    }

    public static int reignLevel(ItemStack crown) {
        return Math.min(MAX_REIGN, crown.getOrDefault(PooComponents.CROWN_REIGN_TICKS, 0) / TICKS_PER_REIGN_LEVEL);
    }

    /** Royal Tax: called by /sell. Pays the wearer and returns how much of the sale goes to them instead of the seller. */
    public static double collectTax(MinecraftServer server, ServerPlayer seller, double profit) {
        ServerPlayer king = wearer(server);
        if (king == null || king == seller) return 0;
        double tax = PooUtil.roundTwo(profit * TAX_RATE);
        if (tax <= 0) return 0;
        PooSavedData.get(server).addBalance(king, tax);
        king.displayClientMessage(Component.literal("👑 +$%,.2f royal tax from ".formatted(tax)).append(seller.getDisplayName()).withStyle(ChatFormatting.GOLD), true);
        return tax;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) tickReign(player);
        });

        // Crown's Mercy: one free save, then a 20 minute recharge (shown as the item's cooldown)
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!isWearing(entity) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
            ServerPlayer player = (ServerPlayer) entity;
            ItemStack crown = player.getItemBySlot(EquipmentSlot.HEAD);
            if (player.getCooldowns().isOnCooldown(crown)) return true;
            player.getCooldowns().addCooldown(crown, MERCY_COOLDOWN);
            player.setHealth(2.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
            player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0.4);
            player.displayClientMessage(Component.literal("👑 The crown refuses to let you fall").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return false;
        });

        // the reign ends when its king dies, or when the crown hits the ground
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof ServerPlayer player)) return;
            for (ItemStack stack : player.getInventory()) if (stack.getItem() instanceof AbyssalCrownItem) stack.remove(PooComponents.CROWN_REIGN_TICKS);
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof ItemEntity item && item.getItem().getItem() instanceof AbyssalCrownItem) item.getItem().remove(PooComponents.CROWN_REIGN_TICKS);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(Commands.literal("decree")
            .then(Commands.argument("message", StringArgumentType.greedyString()).executes(context -> {
                ServerPlayer king = context.getSource().getPlayerOrException();
                if (!isWearing(king)) {
                    context.getSource().sendFailure(Component.literal("Only the one wearing the Abyssal Crown may decree"));
                    return 0;
                }
                long now = king.level().getGameTime();
                Long last = LAST_DECREE.get(king.getUUID());
                if (last != null && now - last < DECREE_COOLDOWN) {
                    context.getSource().sendFailure(Component.literal("You can decree again in %d s".formatted((DECREE_COOLDOWN - (now - last)) / 20)));
                    return 0;
                }
                LAST_DECREE.put(king.getUUID(), now);
                String message = StringArgumentType.getString(context, "message");
                Component text = Component.literal(message.length() > 80 ? message.substring(0, 80) : message);
                for (ServerPlayer listener : king.level().getServer().getPlayerList().getPlayers()) {
                    listener.connection.send(new ClientboundSetTitleTextPacket(Component.literal("👑 Royal Decree").withStyle(ChatFormatting.GOLD)));
                    listener.connection.send(new ClientboundSetSubtitleTextPacket(text));
                    listener.sendSystemMessage(Component.literal("👑 ").append(king.getDisplayName()).append(" decrees: ").append(text).withStyle(ChatFormatting.GOLD));
                }
                return 1;
            }))));
    }

    // Reign: +2 hearts, +Strength, +4 hearts, +Resistance, +6 hearts & Speed, one step per 30 minutes worn
    private static void tickReign(ServerPlayer player) {
        ItemStack crown = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(crown.getItem() instanceof AbyssalCrownItem)) {
            removeReign(player);
            return;
        }
        int before = reignLevel(crown);
        crown.set(PooComponents.CROWN_REIGN_TICKS, crown.getOrDefault(PooComponents.CROWN_REIGN_TICKS, 0) + 20);
        int level = reignLevel(crown);
        if (level > before) {
            player.level().getServer().getPlayerList().broadcastSystemMessage(Component.literal("👑 ").append(player.getDisplayName())
                .append(" has reigned for %s hours: Reign %d".formatted(level * 30 / 60.0, level)).withStyle(ChatFormatting.GOLD), false);
            if (level == MAX_REIGN) {
                AdvancementHolder advancement = player.level().getServer().getAdvancements().get(LONG_LIVE_THE_KING);
                if (advancement != null) player.getAdvancements().award(advancement, "reign");
            }
        }
        int hearts = level >= 5 ? 6 : level >= 3 ? 4 : level >= 1 ? 2 : 0;
        set(player, Attributes.MAX_HEALTH, REIGN_HEALTH, hearts * 2, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.ATTACK_DAMAGE, REIGN_STRENGTH, level >= 2 ? 3 : 0, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.MOVEMENT_SPEED, REIGN_SPEED, level >= 5 ? 0.2 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (level >= 4) player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, true, false, true));
    }

    private static void removeReign(ServerPlayer player) {
        set(player, Attributes.MAX_HEALTH, REIGN_HEALTH, 0, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.ATTACK_DAMAGE, REIGN_STRENGTH, 0, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.MOVEMENT_SPEED, REIGN_SPEED, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    // transient modifiers: never saved, so a crown taken off (or a server restart) can't leave stats behind
    private static void set(ServerPlayer player, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (amount == 0) {
            if (current != null) instance.removeModifier(id);
        } else if (current == null || current.amount() != amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
        if (attribute == Attributes.MAX_HEALTH && player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }
}
