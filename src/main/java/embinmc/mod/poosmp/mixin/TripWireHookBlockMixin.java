package embinmc.mod.poosmp.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TripWireHookBlock.class)
public abstract class TripWireHookBlockMixin {
    // Tripwire hook dupe fix (vanilla fixed it in 26.1): the hook updates the opposite hook first, which can pop
    // this hook off (dropping it); vanilla then puts this hook back anyway. Don't re-place a hook that's gone.
    @WrapWithCondition(method = "calculateState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean poosmp$noHookDupe(Level level, BlockPos target, BlockState newState, int flags,
                                             @Local(argsOnly = true) BlockPos hookPos, @Local(argsOnly = true, ordinal = 0) BlockState hookState) {
        return !target.equals(hookPos) || level.getBlockState(hookPos).is(hookState.getBlock());
    }
}
