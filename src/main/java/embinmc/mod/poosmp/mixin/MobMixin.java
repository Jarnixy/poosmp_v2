package embinmc.mod.poosmp.mixin;

import embinmc.mod.poosmp.item.RoyalCrown;
import embinmc.mod.poosmp.tag.PooEntityTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
    // Royal Presence: normal hostile mobs won't pick the crown's wearer as a target (bosses still do, and anything the wearer hits fights back)
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void poosmp$royalPresence(@Nullable LivingEntity target, CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (target != null && self instanceof Enemy && !self.getType().is(PooEntityTags.BOSSES)
                && self.getLastHurtByMob() != target && RoyalCrown.isWearing(target)) ci.cancel();
    }
}
