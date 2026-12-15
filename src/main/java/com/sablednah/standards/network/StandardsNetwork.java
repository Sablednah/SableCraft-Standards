package com.sablednah.standards.network;

import com.sablednah.standards.Standards;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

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
 * <p><b>Forge 1.20.1:</b> a {@code SimpleChannel}, which is Forge's shape for this. NeoForge's
 * {@code optional()} is {@code NetworkRegistry.acceptMissingOr} on <b>both</b> sides here: the
 * server accepting a client without the channel is what lets a vanilla client join at all, and
 * the client accepting a server without it is what lets a modded client join a server that does
 * not run Standards. Get either half wrong and somebody is refused at login, with a message about
 * mismatched channels that names nothing.</p>
 *
 * <p>When payloads do arrive: every clientbound send goes through
 * {@link com.sablednah.standards.neoforge.Net#sendIfAble}. {@code optional()} makes the handshake
 * tolerant, not the sends — see that class for what happens otherwise.</p>
 */
public final class StandardsNetwork {

    /** Bump when a payload's wire format changes incompatibly. */
    public static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Standards.MODID, "main"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    /** Called from the mod constructor; Forge 47 registers channels then, not from an event. */
    public static void register() {
        // Clientbound only, and there is no serverbound payload by design: a button runs the command
        // a player would have typed, so every action already has a path to the server that
        // permissions, cooldowns and config switches all understand.
        CHANNEL.messageBuilder(CapabilitiesPayload.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CapabilitiesPayload::encode)
                .decoder(CapabilitiesPayload::decode)
                .consumerMainThread((payload, context) -> {
                    // Safe to name from here: ClientCapabilities holds sets and nothing else, and
                    // touches no rendering class (see the other lines' comment on this).
                    com.sablednah.standards.client.ClientCapabilities.accept(payload);
                    context.get().setPacketHandled(true);
                })
                .add();
    }

    /** The id a payload is listened for under; null for anything that is not one of ours. */
    public static ResourceLocation typeOf(Object payload) {
        return payload instanceof CapabilitiesPayload ? CapabilitiesPayload.TYPE : null;
    }

    private StandardsNetwork() {}
}
