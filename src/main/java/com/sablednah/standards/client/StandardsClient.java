package com.sablednah.standards.client;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;

import com.sablednah.standards.Standards;

/**
 * The client half, and the only class a dedicated server must never load.
 *
 * <p>A second {@code @Mod} marked {@link Dist#CLIENT}, the same shape LegendQuest uses. Everything
 * that touches a rendering class hangs off here, so a dedicated server never sees one — which is
 * what lets Standards stay a server mod that happens to be nicer with a client.</p>
 *
 * <p>Nothing here is load-bearing. With this class absent — a vanilla client, or a server — every
 * command still works, which is decision 2 and the reason the bar is allowed to exist at all.</p>
 */
public final class StandardsClient {

    /** Called by {@code Standards} on a client: Forge 47 has no client-only {@code @Mod} entry point. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(StandardsKeys::register);
        MinecraftForge.EVENT_BUS.register(ActionBar.class);
        // Registered BEFORE the bar's own click handling matters, though order between them is not
        // load-bearing: the pane sits in the left margin and the bar sits under the inventory, so
        // their rectangles cannot overlap.
        MinecraftForge.EVENT_BUS.register(
                com.sablednah.standards.client.panels.PanelHost.class);
        MinecraftForge.EVENT_BUS.register(ClientLifecycle.class);
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.TickEvent.ClientTickEvent event) -> {
                    // Forge 47 fires one tick event twice, START and END; NeoForge's Post is END.
                    if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                        StandardsKeys.onClientTick();
                    }
                });
    }
}
