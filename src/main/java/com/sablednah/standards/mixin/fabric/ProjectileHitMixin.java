package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FABRIC LINE ONLY: NeoForge's {@code ProjectileImpactEvent}, for vanish invulnerability. NeoForge
 * cancels the impact so the arrow flies on; here we answer the question vanilla asks before any
 * impact, "can this projectile hit that entity", which has the same effect from one place instead
 * of one patch per projectile class. Subclasses that override it call this first.
 */
@Mixin(Projectile.class)
public abstract class ProjectileHitMixin {

    @Inject(method = "canHitEntity", at = @At("HEAD"), cancellable = true)
    private void standards$passThrough(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (FabricHooks.passThrough.test(this, entity)) {
            cir.setReturnValue(false);
        }
    }
}
