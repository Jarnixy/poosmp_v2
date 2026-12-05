package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.misc.OneOfAKindData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import embinmc.mod.poosmp.item.component.PooComponents;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * One per server (see ShapedRecipeMixin + OneOfAKindData) and a bounty item (#poosmp:bounty_items).
 * Worn: Night Vision and no Darkness. Anywhere in the inventory: you glow, so everyone can find you.
 */
public class AbyssalCrownItem extends Item {
    public AbyssalCrownItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof LivingEntity holder) || level.getGameTime() % 20 != 0) return;
        holder.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false, true));
        if (slot == EquipmentSlot.HEAD) {
            holder.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true)); // >10s so it doesn't flicker
            holder.removeEffect(MobEffects.DARKNESS);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        int ticks = stack.getOrDefault(PooComponents.CROWN_REIGN_TICKS, 0), level = RoyalCrown.reignLevel(stack);
        tooltip.accept(Component.literal("Reign " + level + "/" + RoyalCrown.MAX_REIGN + " (" + ticks / 1200 + " min without dying)").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.literal("Royal Tax, Crown's Mercy, mobs bow to you, /decree").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) { // crafting table (no super: that would claim twice)
        this.claim(stack, player.level(), player);
    }

    @Override
    public void onCraftedPostProcess(ItemStack stack, Level level) { // crafter block
        this.claim(stack, level, null);
    }

    private void claim(ItemStack stack, Level level, @Nullable Player crafter) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        OneOfAKindData data = OneOfAKindData.get(serverLevel.getServer());
        if (data.isCrafted(this)) { // two tables showed the result at the same moment: only the first one counts
            stack.setCount(0);
            if (crafter instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(Component.literal("Someone already crafted the only one.").withStyle(ChatFormatting.RED));
            return;
        }
        data.markCrafted(this);
        Component who = crafter != null ? crafter.getDisplayName() : Component.literal("A crafter");
        serverLevel.getServer().getPlayerList().broadcastSystemMessage(Component.literal("👑 ").append(who)
                .append(" crafted the only ").append(stack.getHoverName()).append(". Kill them to take it.")
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }
}
