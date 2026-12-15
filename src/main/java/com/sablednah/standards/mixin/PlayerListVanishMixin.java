package com.sablednah.standards.mixin;

import com.sablednah.standards.core.VanishGate;

import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A player who logs in vanished is not announced to those who cannot see them.
 *
 * <p>"Steve joined the game" is broadcast from the middle of {@code placeNewPlayer}, with no event
 * to cancel it. Redirected with {@code require = 0}, because Forge 1.20.1 does not ship MixinExtras
 * and two redirects on one call cannot coexist. If a join-message mod already owns this call, ours
 * steps aside and the player is announced, rather than the server refusing to start.</p>
 *
 * <p>The other half is {@link ServerGamePacketListenerVanishMixin}.</p>
 */
@Mixin(PlayerList.class)
public abstract class PlayerListVanishMixin {

    @Redirect(method = "placeNewPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"), require = 0)
    private void standards$joinQuietly(PlayerList list, Component message, boolean overlay,
            Connection connection, ServerPlayer player) {
        if (!VanishGate.announcedQuietly(player, message)) {
            list.broadcastSystemMessage(message, overlay);
        }
    }
}
