package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.PooEnchantments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Unique private static final double HOMING_RANGE = 64;
    @Unique private static final double HOMING_CONE = 0.97; // cos(~14 deg) around the crosshair
    @Unique private static final double HOMING_TURN = 0.25; // how hard the arrow steers each tick

    @Shadow protected abstract boolean isInGround();
    @Shadow public abstract ItemStack getWeaponItem();

    @Unique private boolean poosmp$homingChecked;
    @Unique private LivingEntity poosmp$homingTarget;

    @Inject(method = "tick", at = @At("HEAD"))
    private void poosmp$homing(CallbackInfo ci) {
        AbstractArrow self = (AbstractArrow) (Object) this;
        if (!(self.level() instanceof ServerLevel level) || this.isInGround()) return;
        if (!this.poosmp$homingChecked) {
            this.poosmp$homingChecked = true;
            ItemStack weapon = this.getWeaponItem();
            if (self.getOwner() instanceof LivingEntity owner && weapon != null && PooEnchantments.level(level, weapon, PooEnchantments.HOMING) > 0)
                this.poosmp$homingTarget = poosmp$findTarget(owner);
        }
        LivingEntity target = this.poosmp$homingTarget;
        if (target == null || !target.isAlive()) return;
        Vec3 velocity = self.getDeltaMovement();
        Vec3 toTarget = target.getBoundingBox().getCenter().subtract(self.position()).normalize();
        self.setDeltaMovement(velocity.normalize().lerp(toTarget, HOMING_TURN).normalize().scale(velocity.length()));
    }

    // the living thing closest to the shooter's crosshair, within range and line of sight
    @Unique
    private static LivingEntity poosmp$findTarget(LivingEntity owner) {
        Vec3 eye = owner.getEyePosition();
        Vec3 look = owner.getLookAngle();
        return owner.level().getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(HOMING_RANGE),
                        e -> e != owner && e.isAlive() && !e.isSpectator() && owner.hasLineOfSight(e))
                .stream()
                .map(e -> new Object() { final LivingEntity entity = e; final double aim = look.dot(e.getBoundingBox().getCenter().subtract(eye).normalize()); })
                .filter(c -> c.aim > HOMING_CONE)
                .max(Comparator.comparingDouble(c -> c.aim))
                .map(c -> c.entity)
                .orElse(null);
    }
}
