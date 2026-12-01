package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.PooEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin {
    // Magnet: block drops go straight into the breaker's inventory (anything that doesn't fit drops as normal)
    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private static void poosmp$magnet(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player) || PooEnchantments.level(level, tool, PooEnchantments.MAGNET) == 0)
            return;
        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity, entity, tool)) {
            player.getInventory().add(drop);
            if (!drop.isEmpty()) Block.popResource(level, pos, drop);
        }
        state.spawnAfterBreak(serverLevel, pos, tool, true); // same as vanilla: xp orbs, silverfish
        ci.cancel();
    }
}
