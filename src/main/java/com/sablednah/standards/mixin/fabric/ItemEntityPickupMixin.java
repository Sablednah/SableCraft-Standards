package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FABRIC LINE ONLY: NeoForge's {@code ItemEntityPickupEvent.Pre}, for
 * {@code vanish.vanishPickup = false}: an item vanishing from the ground with nobody visibly there
 * gives a hidden player away (see decision 9).
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void standards$refusePickup(Player player, CallbackInfo ci) {
        if (FabricHooks.refusePickup.test(this, player)) {
            ci.cancel();
        }
    }
}
