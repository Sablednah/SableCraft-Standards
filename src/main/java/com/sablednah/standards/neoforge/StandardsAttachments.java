package com.sablednah.standards.neoforge;

import com.sablednah.standards.Standards;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * The player's switches and their trail home, on MinecraftForge 1.20.1.
 *
 * <p><b>A capability, because Forge 47 has no attachments.</b> On NeoForge this class registers one
 * {@code AttachmentType} with {@code copyOnDeath()} and the loader does the rest. Here the same
 * three jobs are done by hand: attach to every player, save with them, and copy across death (and
 * the End-portal return, which also makes a new player object - NeoForge copies on that one
 * regardless). The copy is the part that matters: without it {@code /back} after dying takes you
 * nowhere, and a flying player respawns grounded.</p>
 *
 * <p>Callers only ever see {@link #of(ServerPlayer)}, which is why the rest of the mod is the same
 * on every line. The saved form is {@code PlayerState}'s own codec, as on NeoForge, though under
 * Forge's {@code ForgeCaps} tag rather than NeoForge's attachments tag - so these per-player flags
 * (not homes or balances, which live in {@code StandardsData}) do not follow a world from Forge
 * 1.20.1 to a NeoForge line.</p>
 */
public final class StandardsAttachments {

    /**
     * FABRIC LINE: Fabric's Data Attachment API, the same three promises as NeoForge's builder:
     * created on first ask, saved with the player, and carried across death (which is the whole
     * point of {@code /back}). Saved under {@code fabric:attachments} rather than NeoForge's
     * key, so a world moved between loaders starts players' switches and trail afresh.
     */
    // 1.20.1: Fabric API 0.92's builder object rather than the newer create(id, builder -> ...).
    public static final AttachmentType<PlayerState> STATE = AttachmentRegistry.<PlayerState>builder()
            .initializer(PlayerState::new)
            .persistent(PlayerState.MAP_CODEC.codec())
            .copyOnDeath()
            .buildAndRegister(new ResourceLocation(Standards.MODID, "state"));

    public static PlayerState of(ServerPlayer player) {
        return player.getAttachedOrCreate(STATE);
    }

    /** Touch the class so {@link #STATE} registers during mod initialisation, not on first use. */
    public static void register() {
    }

    private StandardsAttachments() {}
}
