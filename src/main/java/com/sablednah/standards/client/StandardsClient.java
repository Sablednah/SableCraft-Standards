package com.sablednah.standards.client;

import com.sablednah.standards.client.panels.PanelHost;
import com.sablednah.standards.network.CapabilitiesPayload;
import com.sablednah.standards.platform.FabricHooks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * The client half, and the only class a dedicated server must never load.
 *
 * <p>FABRIC LINE: the {@code client} entrypoint in fabric.mod.json, where NeoForge has a second
 * {@code @Mod} marked {@code Dist.CLIENT}. Everything that touches a rendering class hangs off
 * here, so a dedicated server never sees one, which is what lets Standards stay a server mod that
 * happens to be nicer with a client.</p>
 *
 * <p>Nothing here is load-bearing. With this class absent (a vanilla client, or a server) every
 * command still works, which is decision 2 and the reason the bar is allowed to exist at all.</p>
 */
public class StandardsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        StandardsKeys.register();
        // The receiving half of StandardsNetwork; the type itself is registered from common code.
        // 1.20.1: an id and a byte buffer, handled on the NETTY thread - decode here, while the
        // buffer is still live, and hand the result to the client thread, which is where the
        // newer API runs its handlers for us.
        ClientPlayNetworking.registerGlobalReceiver(CapabilitiesPayload.TYPE,
                (client, handler, buf, responseSender) -> {
                    CapabilitiesPayload payload = CapabilitiesPayload.CODEC.decode(buf);
                    client.execute(() -> ClientCapabilities.accept(payload));
                });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientLifecycle.onLogin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientLifecycle.onLogout());
        ClientTickEvents.END_CLIENT_TICK.register(client -> StandardsKeys.onClientTick());

        FabricHooks.containerForeground = (screen, graphics, mouseX, mouseY) ->
                ActionBar.onRender(FabricScreenEvent.render((AbstractContainerScreen<?>) screen,
                        (GuiGraphics) graphics, mouseX, mouseY));

        // ScreenEvent.MouseDragged: Fabric's screen API on 1.21.1 has no drag event (1.21.9+ does),
        // so a client mixin on the container's mouseDragged feeds it. Only containers matter: the
        // one thing dragged is a panel's scrollbar, and panels live on the inventory.
        FabricHooks.containerDrag = (screen, mouseX, mouseY, button, dragX, dragY) -> {
            FabricScreenEvent event = FabricScreenEvent.drag(
                    (net.minecraft.client.gui.screens.Screen) screen, mouseX, mouseY, button,
                    dragX, dragY);
            PanelHost.onDrag(event);
            return event.isCanceled();
        };

        // NeoForge's ScreenEvent family. Fabric's per-screen events are reset whenever a screen is
        // (re)initialised, so they are registered from AFTER_INIT each time: the documented
        // pattern, and the same moment NeoForge's Init.Post fires.
        //
        // Order is the NeoForge registration order (the bar, then the panel host), and a handler
        // that takes the input stops the next one seeing it, as a cancelled NeoForge event does.
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            ActionBar.onScreenInit(FabricScreenEvent.init(screen));
            PanelHost.onInit(FabricScreenEvent.init(screen));

            ScreenEvents.beforeRender(screen).register((s, graphics, mouseX, mouseY, partial) ->
                    PanelHost.onLayout(FabricScreenEvent.render(s, graphics, mouseX, mouseY)));
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, partial) ->
                    PanelHost.onRender(FabricScreenEvent.render(s, graphics, mouseX, mouseY)));

            ScreenMouseEvents.allowMouseClick(screen).register((s, mouseX, mouseY, button) -> {
                FabricScreenEvent event = FabricScreenEvent.mouse(s, mouseX, mouseY, button);
                ActionBar.onClick(event);
                if (!event.isCanceled()) {
                    PanelHost.onClick(event);
                }
                return !event.isCanceled();
            });
            ScreenMouseEvents.allowMouseRelease(screen).register((s, mouseX, mouseY, button) -> {
                FabricScreenEvent event = FabricScreenEvent.mouse(s, mouseX, mouseY, button);
                PanelHost.onRelease(event);
                return !event.isCanceled();
            });
            ScreenMouseEvents.allowMouseScroll(screen).register((s, mouseX, mouseY, scrollX, scrollY) -> {
                FabricScreenEvent event = FabricScreenEvent.scroll(s, mouseX, mouseY, scrollY);
                PanelHost.onScroll(event);
                return !event.isCanceled();
            });
        });
    }
}
