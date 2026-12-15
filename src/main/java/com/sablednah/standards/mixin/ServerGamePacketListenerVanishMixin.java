package com.sablednah.standards.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sablednah.standards.core.VanishGate;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The leaving half of {@link PlayerListVanishMixin}, for the same reasons. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerVanishMixin {

    @Shadow
    public ServerPlayer player;

    @WrapOperation(method = "removePlayerFromWorld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"))
    private void standards$leaveQuietly(PlayerList list, Component message, boolean overlay,
            Operation<Void> original) {
        if (!VanishGate.announcedQuietly(this.player, message)) {
            original.call(list, message, overlay);
        }
    }
}
