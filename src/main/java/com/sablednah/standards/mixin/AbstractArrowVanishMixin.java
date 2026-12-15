package com.sablednah.standards.mixin;

import com.sablednah.standards.core.VanishGate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A vanished player does not collect arrows that were shot.
 *
 * <p>Dropped items have a pickup event and {@code StandardsEvents.onVanishedPickup} uses it. A
 * landed arrow is an {@code AbstractArrow}: it is collected here, with no event on any loader, so
 * an arrow shot at a vanished player's feet disappeared into them. Tridents come through here too,
 * because their own {@code playerTouch} ends in a call to this one.</p>
 */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowVanishMixin {

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void standards$leaveItWhereItLanded(Player player, CallbackInfo ci) {
        if (VanishGate.leavesPickups(player.getUUID())) {
            ci.cancel();
        }
    }
}
