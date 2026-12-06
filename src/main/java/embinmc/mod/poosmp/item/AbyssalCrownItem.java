package embinmc.mod.poosmp.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import embinmc.mod.poosmp.item.component.PooComponents;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * One per server (#poosmp:one_of_a_kind) and a bounty item (#poosmp:bounty_items).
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
        tooltip.accept(Component.literal("Mobs bow to you, /decree").withStyle(ChatFormatting.GRAY));
    }
}
