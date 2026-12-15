package com.sablednah.standards.mixin;

import com.sablednah.standards.core.VanishGate;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The leaving half of {@link PlayerListVanishMixin}, for the same reasons. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerVanishMixin {

    @Shadow
    public ServerPlayer player;

    @Redirect(method = "onDisconnect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"), require = 0)
    private void standards$leaveQuietly(PlayerList list, Component message, boolean overlay) {
        if (!VanishGate.announcedQuietly(this.player, message)) {
            list.broadcastSystemMessage(message, overlay);
        }
    }
}
