package com.sablednah.standards.mixin.fabric;

import com.sablednah.standards.platform.FabricHooks;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FABRIC 1.20.1 ONLY: NeoForge's {@code PlayerLoggedInEvent}, fired where it fires - at the end of
 * {@code placeNewPlayer}, once the player is in the world and has been sent the player list.
 *
 * <p>Fabric API 0.92 has no {@code ServerPlayerEvents.JOIN} (the newer lines use it, at this same
 * point). Its {@code ServerPlayConnectionEvents.JOIN} is not a substitute: it fires at the brand
 * packet near the START of {@code placeNewPlayer}, and {@code Vanish.onLogin} withdrawing vanished
 * players from the newcomer's Tab list there is undone a moment later when vanilla sends the full
 * list. That is the exact bug 1.13.3 fixed, reintroduced by timing alone.</p>
 */
@Mixin(PlayerList.class)
public abstract class PlayerListJoinMixin {

    @Inject(method = "placeNewPlayer", at = @At("RETURN"))
    private void standards$joined(Connection connection, ServerPlayer player, CallbackInfo ci) {
        FabricHooks.playerJoined.accept(player);
    }
}
