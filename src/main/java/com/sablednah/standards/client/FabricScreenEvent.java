package com.sablednah.standards.client;

import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * The parts of NeoForge's screen events our handlers read, over Fabric's screen API. FABRIC LINE ONLY.
 *
 * <p>Exists so that {@code ActionBar} and {@code PanelHost} are the same code on both loaders, line
 * for line, with only the parameter type differing. Those two are the most-tuned client code in
 * the mod (strata, the recipe-book shift, SDL button numbering), and a port that rewrote them
 * against Fabric's callback shapes would be a second implementation to keep in step. Each factory
 * names the NeoForge event it stands in for; {@code StandardsClient} wires them.</p>
 *
 * <p>"Cancel" means what it means on NeoForge: the handler took the input, and the screen does not
 * see it. Fabric's {@code allow*} callbacks return false for that.</p>
 */
public final class FabricScreenEvent {

    private final Screen screen;
    private final double mouseX;
    private final double mouseY;
    private final int button;
    private final double dragX;
    private final double dragY;
    private final double scrollY;
    private boolean canceled;

    private FabricScreenEvent(Screen screen, double mouseX, double mouseY,
            int button, double dragX, double dragY, double scrollY) {
        this.screen = screen;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.button = button;
        this.dragX = dragX;
        this.dragY = dragY;
        this.scrollY = scrollY;
    }

    /** {@code ScreenEvent.Init.Post}. */
    public static FabricScreenEvent init(Screen screen) {
        return new FabricScreenEvent(screen, 0, 0, -1, 0, 0, 0);
    }

    /** {@code ScreenEvent.Render.Pre/Post}, and {@code ContainerScreenEvent.Render.Foreground}. */
    public static Render render(Screen screen, GuiGraphics graphics, int mouseX, int mouseY) {
        return new Render(screen, graphics, mouseX, mouseY);
    }

    /** A render pass: NeoForge's render events give the mouse in whole pixels, its input events do not. */
    public record Render(Screen getScreen, GuiGraphics getGuiGraphics, int getMouseX, int getMouseY) {
        /** Only asked of a container's foreground, where it always is one. */
        public AbstractContainerScreen<?> getContainerScreen() {
            return (AbstractContainerScreen<?>) getScreen;
        }
    }

    /** {@code ScreenEvent.MouseButtonPressed.Pre} and {@code MouseButtonReleased.Pre}. */
    public static FabricScreenEvent mouse(Screen screen, double mouseX, double mouseY, int button) {
        return new FabricScreenEvent(screen, mouseX, mouseY, button, 0, 0, 0);
    }

    /** {@code ScreenEvent.MouseDragged.Pre}. */
    public static FabricScreenEvent drag(Screen screen, double mouseX, double mouseY, int button,
            double dragX, double dragY) {
        return new FabricScreenEvent(screen, mouseX, mouseY, button, dragX, dragY, 0);
    }

    /** {@code ScreenEvent.MouseScrolled.Pre}. */
    public static FabricScreenEvent scroll(Screen screen, double mouseX, double mouseY,
            double scrollY) {
        return new FabricScreenEvent(screen, mouseX, mouseY, -1, 0, 0, scrollY);
    }

    public Screen getScreen() {
        return screen;
    }

    public double getMouseX() {
        return mouseX;
    }

    public double getMouseY() {
        return mouseY;
    }

    public int getButton() {
        return button;
    }

    /** The drag's button: NeoForge names it differently from a click's. */
    public int getMouseButton() {
        return button;
    }

    public double getDragX() {
        return dragX;
    }

    public double getDragY() {
        return dragY;
    }

    public double getScrollDeltaY() {
        return scrollY;
    }

    /** Forge 1.20.1's name for the same thing, which the 1.20.1 PanelHost calls. */
    public double getScrollDelta() {
        return scrollY;
    }

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    /** {@code Init.Post.addListener}: Fabric's button list registers it as drawn and clickable. */
    public void addListener(net.minecraft.client.gui.components.AbstractWidget widget) {
        Screens.getButtons(screen).add(widget);
    }

    @SuppressWarnings("unchecked")
    public List<GuiEventListener> getListenersList() {
        return (List<GuiEventListener>) screen.children();
    }
}
