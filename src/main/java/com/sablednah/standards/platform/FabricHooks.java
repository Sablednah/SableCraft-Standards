package com.sablednah.standards.platform;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

/**
 * Where the Fabric-only mixins hand off. FABRIC LINE ONLY.
 *
 * <p>NeoForge fires an event at each of these points; Fabric API has none, so a mixin asks the
 * question vanilla already asks and passes the answer here. The rule that keeps that safe is
 * {@code VanishGate}'s (decision 9): <b>a mixin touches this class and nothing of ours beyond
 * it</b>, because whatever a mixin references loads while vanilla's class is mid-transform. So
 * this holds plain {@code java.util.function} slots with harmless defaults, typed on {@code Object}
 * so it imports nothing at all, and {@code StandardsEvents.register()} fills them at start-up.</p>
 *
 * <p>The NeoForge event each slot stands in for is named beside it.</p>
 */
public final class FabricHooks {

    /** {@code CommandEvent}: (source, typed line) at the start of every dispatched command. */
    public static volatile BiConsumer<Object, String> commandStarting = (source, line) -> {};

    /**
     * 1.20.1 ONLY. {@code PlayerEvent.PlayerLoggedInEvent}: (player) at the end of
     * {@code PlayerList.placeNewPlayer}. The newer lines have Fabric's {@code ServerPlayerEvents.JOIN}
     * at the same point; Fabric API 0.92 does not, and its connection JOIN fires too early.
     */
    public static volatile Consumer<Object> playerJoined = player -> {};

    /** {@code PlayerChangeGameModeEvent}, but AFTER the change: (player) whose mode just changed. */
    public static volatile Consumer<Object> gameModeChanged = player -> {};

    /** {@code LivingChangeTargetEvent}: (mob, new target) - true to refuse the new target. */
    public static volatile BiPredicate<Object, Object> refuseTarget = (mob, target) -> false;

    /** {@code ItemEntityPickupEvent.Pre}: (item entity, player) - true to refuse the pickup. */
    public static volatile BiPredicate<Object, Object> refusePickup = (item, player) -> false;

    /** {@code ProjectileImpactEvent}: (projectile, entity) - true to let it fly straight through. */
    public static volatile BiPredicate<Object, Object> passThrough = (projectile, entity) -> false;

    /**
     * CLIENT. {@code ContainerScreenEvent.Render.Foreground}: (screen, graphics, mouseX, mouseY),
     * after a container's contents and before the carried stack and the deferred tooltips, inside
     * the screen's translate to its top-left corner.
     */
    public static volatile ContainerForeground containerForeground = (s, g, x, y) -> {};

    @FunctionalInterface
    public interface ContainerForeground {
        void draw(Object screen, Object graphics, int mouseX, int mouseY);
    }

    /**
     * CLIENT, 1.21.1 only. {@code ScreenEvent.MouseDragged.Pre} on a container screen: true when
     * the handler took the drag. Fabric's screen API has a drag event only from 1.21.9.
     */
    public static volatile ContainerDrag containerDrag = (s, x, y, b, dx, dy) -> false;

    @FunctionalInterface
    public interface ContainerDrag {
        boolean drag(Object screen, double mouseX, double mouseY, int button, double dragX,
                double dragY);
    }

    private FabricHooks() {}
}
