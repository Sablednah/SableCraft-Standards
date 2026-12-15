package com.sablednah.standards.neoforge;

import com.sablednah.standards.Standards;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Attachment registration. One attachment: the player's switches and their trail home. */
public final class StandardsAttachments {

    /**
     * FABRIC LINE: Fabric's Data Attachment API, the same three promises as NeoForge's builder:
     * created on first ask, saved with the player, and carried across death (which is the whole
     * point of {@code /back}). Saved under {@code fabric:attachments} rather than NeoForge's
     * key, so a world moved between loaders starts players' switches and trail afresh.
     */
    public static final AttachmentType<PlayerState> STATE = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(Standards.MODID, "state"),
            builder -> builder
                    .initializer(PlayerState::new)
                    .persistent(PlayerState.MAP_CODEC.codec())
                    .copyOnDeath());

    public static PlayerState of(ServerPlayer player) {
        return player.getAttachedOrCreate(STATE);
    }

    /** Touch the class so {@link #STATE} registers during mod initialisation, not on first use. */
    public static void register() {
    }

    private StandardsAttachments() {}
}
