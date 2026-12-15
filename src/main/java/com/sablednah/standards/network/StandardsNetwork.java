package com.sablednah.standards.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * The optional client channel.
 *
 * <p>No longer empty, and the comment that used to say so is worth replacing rather than deleting:
 * it said nothing here may ever become load-bearing, and that is still true. What arrived is one
 * clientbound payload saying which buttons to draw — a convenience, and a vanilla client that never
 * receives it loses nothing but the drawing.</p>
 *
 * <p>Formerly empty on purpose. Standards is server-authoritative — every command works for an
 * unmodified vanilla client — so nothing here may ever become load-bearing. The channel exists so
 * the conveniences a modded client could have (a balance readout, a clickable {@code /tpa}
 * prompt, a warmup bar) have somewhere to live when they are added, and so the
 * {@code optional()} registration is in place from the start rather than being retrofitted
 * later.</p>
 *
 * <p>When payloads do arrive: every clientbound send goes through
 * {@link com.sablednah.standards.neoforge.Net#sendIfAble}. {@code optional()} makes the handshake
 * tolerant, not the sends — see that class for what happens otherwise.</p>
 */
public final class StandardsNetwork {

    /** Bump when a payload's wire format changes incompatibly. */
    public static final String VERSION = "1";

    /**
     * FABRIC LINE: the payload TYPE, registered on both sides from the common entrypoint. The
     * receiver is the client entrypoint's ({@code StandardsClient}), so no client class is named
     * from code a dedicated server runs. There is no {@code optional()} here because Fabric has no
     * negotiated-required channels: a vanilla client simply never declares this one, and
     * {@code Net.sendIfAble} asks before every send exactly as on NeoForge.
     */
    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(CapabilitiesPayload.TYPE, CapabilitiesPayload.CODEC);
    }

    private StandardsNetwork() {}
}
