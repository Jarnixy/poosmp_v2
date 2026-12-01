package embinmc.mod.poosmp.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import embinmc.mod.poosmp.item.PooEnchantments;
import embinmc.mod.poosmp.item.PooItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // Hot/Pord Boost Thermometer: ~20 block dash jump where you're facing.
    // Client only: player movement is client-authoritative, the server copy would just be overwritten.
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void poosmp$boostThermometerDash(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide() || !(self.isHolding(PooItems.BOOST_THERMOMETER_HOT) || self.isHolding(PooItems.BOOST_THERMOMETER_PORD))) return;
        Vec3 dash = Vec3.directionFromRotation(0, self.getYRot()).scale(2.2); // 2.2 h + 0.7 v ≈ 20 blocks (simulated with vanilla drag)
        self.setDeltaMovement(dash.x, Math.max(self.getDeltaMovement().y, 0.7), dash.z); // max keeps pord's big jump
    }

    // Executioner: +30% damage per level against targets below 30% health (melee only)
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float poosmp$executioner(float amount, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker || self.getHealth() > self.getMaxHealth() * 0.3F)
            return amount;
        return amount * (1 + 0.3F * PooEnchantments.level(level, attacker.getMainHandItem(), PooEnchantments.EXECUTIONER));
    }
}
