package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.PooItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // Hot Boost Thermometer: ~20 block dash jump where you're facing.
    // Client only: player movement is client-authoritative, the server copy would just be overwritten.
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void poosmp$boostThermometerDash(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide() || !self.isHolding(PooItems.BOOST_THERMOMETER_HOT)) return;
        Vec3 dash = Vec3.directionFromRotation(0, self.getYRot()).scale(2.2); // 2.2 h + 0.7 v ≈ 20 blocks (simulated with vanilla drag)
        self.setDeltaMovement(dash.x, 0.7, dash.z);
    }
}
