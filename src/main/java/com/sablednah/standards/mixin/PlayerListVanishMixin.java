package com.sablednah.standards.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sablednah.standards.core.VanishGate;

import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A player who logs in vanished is not announced to those who cannot see them.
 *
 * <p>"Steve joined the game" is broadcast from the middle of {@code placeNewPlayer}, with no event
 * to cancel it. Wrapped rather than redirected: mods that restyle join messages are common, they
 * change this same call, and two redirects on one call cannot coexist where wraps stack.</p>
 *
 * <p>The other half is {@link ServerGamePacketListenerVanishMixin}.</p>
 */
@Mixin(PlayerList.class)
public abstract class PlayerListVanishMixin {

    @WrapOperation(method = "placeNewPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private void standards$joinQuietly(PlayerList list, Component message, boolean overlay,
            Operation<Void> original, Connection connection, ServerPlayer player,
            CommonListenerCookie cookie) {
        if (!VanishGate.announcedQuietly(player, message)) {
            original.call(list, message, overlay);
        }
    }
}
