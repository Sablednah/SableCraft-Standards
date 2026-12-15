package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FABRIC LINE ONLY: NeoForge's {@code PlayerChangeGameModeEvent}. Decision 3 is why it matters:
 * Minecraft rebuilds the ability flags on a game-mode change, so leaving creative would ground a
 * player who has /fly on. NeoForge's event fires BEFORE the change and the handler defers; here we
 * can simply ask AFTER it, and only when it really changed ({@code setGameMode} returns false for
 * "already in that mode").
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerGameModeMixin {

    @Inject(method = "setGameMode", at = @At("RETURN"))
    private void standards$gameModeChanged(GameType mode, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            FabricHooks.gameModeChanged.accept(this);
        }
    }
}
