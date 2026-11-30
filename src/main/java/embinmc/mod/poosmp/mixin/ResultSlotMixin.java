package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.PooItems;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResultSlot.class)
public class ResultSlotMixin {
    @Inject(method = "getRemainingItems", at = @At("HEAD"), cancellable = true)
    private void poosmp$damageFlintAndSteel(CraftingInput input, Level level, CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
        boolean redPooIngot = false;
        int flintAndSteelSlot = -1;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            redPooIngot |= stack.is(PooItems.RED_POO_INGOT);
            if (flintAndSteelSlot < 0 && stack.is(Items.FLINT_AND_STEEL)) flintAndSteelSlot = i;
        }
        if (!redPooIngot || flintAndSteelSlot < 0) return;

        NonNullList<ItemStack> remainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        ItemStack remainder = input.getItem(flintAndSteelSlot).copyWithCount(1);
        int newDamage = remainder.getDamageValue() + 10;
        if (newDamage < remainder.getMaxDamage()) {
            remainder.setDamageValue(newDamage);
            remainders.set(flintAndSteelSlot, remainder);
        }
        cir.setReturnValue(remainders);
    }
}
