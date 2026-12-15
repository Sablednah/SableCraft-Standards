package com.sablednah.standards.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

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
     * FABRIC 1.20.1: nothing to register. Fabric API 0.92 predates payload types - a channel is an
     * id and a byte buffer, declared by the client's {@code registerGlobalReceiver}
     * ({@code StandardsClient}), and {@code Net.sendIfAble} asks {@code canSend} before every send
     * exactly as on the newer lines. Kept so the common entrypoint reads the same on every line.
     */
    public static void register() {}

    /** The channel a payload travels on, or null for something that is not ours. */
    public static ResourceLocation typeOf(Object payload) {
        return payload instanceof CapabilitiesPayload ? CapabilitiesPayload.TYPE : null;
    }

    /** The payload on the wire, encoded by its own codec. */
    public static FriendlyByteBuf encode(Object payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        CapabilitiesPayload.CODEC.encode(buf, (CapabilitiesPayload) payload);
        return buf;
    }

    private StandardsNetwork() {}
}
