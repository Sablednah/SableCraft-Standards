package com.sablednah.standards.mixin;

import java.util.Optional;

import com.sablednah.standards.core.VanishGate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The locator bar does not point at a vanished player.
 *
 * <p>Since 1.21.6 vanilla draws a dot above the hotbar for every other player, at any distance. It
 * is a third system beside the entity tracker and the tab list and knows about neither, so a
 * vanished player could be followed across the map by anyone. Found on 2026-12-15 in the
 * background of a screenshot taken to check something else.</p>
 *
 * <p>Vanilla asks this method, per pair, whether {@code receiver} gets a dot for this entity;
 * empty means no, and takes down one already showing. There is no event. The obvious
 * mixin-free route, zeroing the player's {@code WAYPOINT_TRANSMIT_RANGE} attribute, hides them
 * from everybody, including the staff who are meant to see them.</p>
 *
 * <p>It is only asked when a connection is made or breaks, so {@code Vanish.refreshLocator} asks
 * again whenever the answer may have changed. 1.21.1 and older have no locator bar and no
 * counterpart of this class.</p>
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityLocatorMixin {

    @Inject(method = "makeWaypointConnectionWith", at = @At("HEAD"), cancellable = true)
    private void standards$noDotWhenVanished(ServerPlayer receiver,
            CallbackInfoReturnable<Optional<WaypointTransmitter.Connection>> cir) {
        if (VanishGate.anyVanished() && (Object) this instanceof ServerPlayer player
                && VanishGate.hidden(player.getUUID(), receiver.getUUID())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
