package embinmc.mod.poosmp.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import embinmc.mod.poosmp.item.AbyssalCrownItem;
import embinmc.mod.poosmp.misc.OneOfAKindData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {
    @Shadow @Final ItemStack result;

    // one-per-server items: once crafted, their recipe never matches again (crafting table and crafter)
    @ModifyReturnValue(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z", at = @At("RETURN"))
    private boolean poosmp$oneOfAKind(boolean original, @Local(argsOnly = true) Level level) {
        return original && !(this.result.getItem() instanceof AbyssalCrownItem
                && level instanceof ServerLevel serverLevel && OneOfAKindData.get(serverLevel.getServer()).isCrafted(this.result.getItem()));
    }
}
