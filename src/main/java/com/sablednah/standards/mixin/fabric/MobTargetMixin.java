package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FABRIC LINE ONLY: NeoForge's {@code LivingChangeTargetEvent}, for {@code vanish.targeted = false}
 * (mobs do not hunt a vanished player), its {@code MOB_TARGET} half. {@code Mob.setTarget} is where
 * goal-driven mobs choose; brain-driven ones (piglin, warden) choose in {@code StartAttacking}, which
 * is {@link StartAttackingMixin}. Damage to a vanished player is refused regardless.
 */
@Mixin(Mob.class)
public abstract class MobTargetMixin {

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void standards$refuseTarget(LivingEntity target, CallbackInfo ci) {
        if (target != null && FabricHooks.refuseTarget.test(this, target)) {
            ci.cancel();
        }
    }
}
