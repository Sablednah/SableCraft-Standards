package com.sablednah.standards.mixin.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * FABRIC LINE ONLY: the other half of NeoForge's {@code LivingChangeTargetEvent} — its
 * {@code BEHAVIOR_TARGET} firing, which NeoForge patches into exactly this spot. Brain-driven mobs
 * (piglins, hoglins, zoglins, wardens, breezes) never call {@code Mob.setTarget}; they pick a
 * target here, inside {@code StartAttacking}'s behaviour lambda, so {@link MobTargetMixin} alone
 * left a vanished player fair game for half the Nether.
 *
 * <p>Wrapped on the {@code canAttack} check rather than the memory write: answering "no" there is
 * what NeoForge's cancellation does (the behaviour returns false and nothing is remembered), and it
 * is the one call in the class, so the injection cannot land somewhere unintended.</p>
 *
 * <p>⚠ <b>{@code lambda$create$3} is javac's synthetic name for the lambda</b>, numbered by its
 * place in the source. 26.x is unobfuscated, so there is no intermediary name any more (1.21.x
 * used {@code method_47123}) and this string is whatever Mojang's compiler emitted — a lambda added
 * above it renumbers it. Check it with {@code javap -p} on every new Minecraft version: the one
 * that calls {@code Mob.canAttack}. {@code defaultRequire: 1} makes a miss a startup crash rather
 * than a silent gap.</p>
 */
@Mixin(StartAttacking.class)
public abstract class StartAttackingMixin {

    @WrapOperation(method = "lambda$create$3", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private static boolean standards$refuseTarget(Mob mob, LivingEntity target,
            Operation<Boolean> original) {
        if (FabricHooks.refuseTarget.test(mob, target)) {
            return false;
        }
        return original.call(mob, target);
    }
}
