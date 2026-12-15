package com.sablednah.standards.neoforge;

import java.util.List;
import java.util.UUID;

import com.sablednah.standards.core.VanishGate;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.minecraft.server.level.ServerPlayer;

/**
 * Being invisible properly.
 *
 * <p>Not {@code setInvisible(true)} — that is the potion effect, and it still shows armour,
 * particles, held items and a name tag. A vanished player is <em>absent</em>: not tracked, not in
 * the tab list, not targeted by mobs, not picking things up in front of people.</p>
 *
 * <h2>What vanish hides, and what it deliberately does not</h2>
 *
 * <p><b>Vanish hides the player, not their effects on the world.</b> That line is deliberate and
 * settled — do not "complete" the feature by suppressing the second half.</p>
 *
 * <table>
 * <tr><th>Hidden</th><th>Not hidden</th></tr>
 * <tr><td>the body itself (entity tracking)</td><td>doors and chests opening</td></tr>
 * <tr><td>the tab list</td><td>blocks broken or placed</td></tr>
 * <tr><td>mob targeting</td><td>footsteps and item sounds</td></tr>
 * <tr><td>incoming damage</td><td>anything else the world does in reaction</td></tr>
 * <tr><td>being pushed</td><td></td></tr>
 * <tr><td>being messaged by those who cannot see you</td><td></td></tr>
 * <tr><td>the locator bar (1.21.6+)</td><td></td></tr>
 * <tr><td>join, leave and AFK messages</td><td></td></tr>
 * <tr><td>picking up items, arrows and tridents</td><td></td></tr>
 * </table>
 *
 * <p>Two reasons. It is more fun — a chest opening by itself is the point of being a ghost. And it
 * is the only accountability left: a staff member who is <em>completely</em> undetectable can go
 * through anyone's belongings with no trace whatever. Leaving the world's reaction visible means
 * the trail still exists, it is merely anonymous. (Owner's call, and their reasoning: "this is why
 * you need mods you can trust to play not abuse".)</p>
 *
 * <p>The hiding itself happens in {@link com.sablednah.standards.mixin.ServerPlayerVanishMixin},
 * which answers vanilla's own visibility question. This class holds the state that mixin consults
 * and the extra consequences the tracker does not cover.</p>
 */
public final class Vanish {

    /**
     * Teach {@link VanishGate} how to answer the permission half of its question.
     *
     * <p>The gate holds the state because the mixin must not reach into this class — see
     * {@link com.sablednah.standards.mixin.ServerPlayerVanishMixin}. This is the one wire between
     * them, connected once the mod is up and the permission API is safe to touch.</p>
     */
    public static void install() {
        VanishGate.setSeeThroughCheck((subject, viewerId) -> {
            // What this viewer's tab list was last told, when we have told it anything: the body
            // must follow the tab list, never lead it. A client sent a player's spawn before that
            // player's tab entry drops the spawn ("added prior to sending player info"), and the
            // tracker, believing it paired them, never sends it again. See TOLD.
            Boolean told = TOLD.get(viewerId);
            if (told != null) return told;
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) return true;
            ServerPlayer viewer = server.getPlayerList().getPlayer(viewerId);
            return viewer == null || canSee(viewer);
        });
        VanishGate.setQuietAnnouncer((player, message) ->
                announceQuietly((ServerPlayer) player, (Component) message));
        VanishGate.setLeavesPickups(player ->
                !com.sablednah.standards.StandardsConfig.VANISH_PICKUP.get());
    }

    /**
     * A vanished player's "joined the game" and "left the game", told only to those who can see
     * them. Everyone else learning that somebody invisible just arrived is vanish undone by a line
     * of chat. The server log still gets it: an owner reading back must see who was on.
     *
     * <p>The saved flag is asked as well as the live hold. Vanilla announces a join before any
     * login event, so {@link #onLogin} has not restored the hold yet; and on some loaders the
     * logout event has already dropped it by the time the leave is announced.</p>
     *
     * @return true if handled, so vanilla's broadcast must not run
     */
    static boolean announceQuietly(ServerPlayer player, Component message) {
        if (!isVanished(player) && !StandardsAttachments.of(player).vanished()) {
            return false;
        }
        MinecraftServer server = player.level().getServer();
        if (server == null) return false;
        server.sendSystemMessage(message);
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (viewer == player || canSee(viewer)) {
                viewer.sendSystemMessage(message);
            }
        }
        return true;
    }

    /**
     * Have vanilla decide again who gets a locator bar dot for this player.
     *
     * <p>The answer itself is {@code LivingEntityLocatorMixin}'s. This is the prompt: a dot already
     * on somebody's bar is only reconsidered when its connection "breaks", which is a matter of
     * distance and never of vanishing. Call it after {@link #TOLD} and the hold are up to date.</p>
     */
    private static void refreshLocator(ServerPlayer player) {
        player.level().getWaypointManager().remakeConnections(player);
    }

    /**
     * What each online viewer's tab list currently says about vanished players: {@code true} if it
     * lists them (staff), {@code false} if we removed them. Server thread only.
     *
     * <p>⚠ <b>The tab list is not re-evaluated by anything but us.</b> The body is: the tracker asks
     * {@code broadcastToPlayer} every pass, so it follows a permission change within a tick. The
     * tab list is told once — vanilla sends every newcomer the whole list, vanished players
     * included, and our removal used to be sent only at the moment of vanishing, to whoever was
     * online then. So a player joining after an admin vanished saw the admin listed, on every line
     * since vanish shipped, and a moderator de-opped mid-vanish kept seeing them too. Found on
     * 2026-12-14 by a two-player test on the Fabric port; the self-test has no clients and every
     * earlier hand test vanished somebody after everyone was already online.</p>
     *
     * <p>So now: {@link #onLogin} corrects a newcomer's list, and {@link #tick} notices a viewer
     * whose permission moved and corrects theirs. Polled rather than notified, like
     * {@code Capabilities}, because a permission can change from op/deop, {@code /rank}, LuckPerms
     * or anything else, and only a poll hears all of them. Emptied whenever nobody is vanished, so
     * it costs nothing on a server that never uses the feature.</p>
     */
    private static final java.util.Map<UUID, Boolean> TOLD = new java.util.HashMap<>();

    private static boolean canSee(ServerPlayer viewer) {
        return StandardsPermissions.has(viewer, StandardsPermissions.VANISH_SEE);
    }

    /**
     * Correct the tab list of any viewer whose right to see vanished players changed since we
     * last told them. Half-second cadence, from the same tick as {@code Capabilities}.
     */
    static void tick(MinecraftServer server) {
        if (!VanishGate.anyVanished()) {
            TOLD.clear();
            return;
        }
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            boolean sees = canSee(viewer);
            Boolean told = TOLD.put(viewer.getUUID(), sees);
            if (told == null || told == sees) {
                continue; // first sight was already handled by whoever recorded it, or no change
            }
            if (sees) {
                showVanishedTo(viewer);
            } else {
                hideVanishedFrom(viewer);
            }
        }
    }

    /** For the self-test: record what a viewer was told, as onLogin and tick do. */
    static void recordTold(UUID viewer, Boolean sees) {
        if (sees == null) {
            TOLD.remove(viewer);
        } else {
            TOLD.put(viewer, sees);
        }
    }

    public static boolean isVanished(ServerPlayer player) {
        return VanishGate.isVanished(player.getUUID());
    }

    /**
     * Restore the in-memory holds from a returning player's saved state.
     *
     * <p>Only the <b>command</b> hold persists, and deliberately: a hold another mod placed belongs
     * to whatever that mod was doing at the time, and a scene that ended while somebody was offline
     * should not still be hiding them a week later. A mod that wants its hold back re-places it.</p>
     */
    static void onLogin(ServerPlayer player) {
        if (StandardsAttachments.of(player).vanished()) {
            VanishGate.hold(player.getUUID(), COMMAND_KEY, true);
            hideFromEveryone(player);
        }
        // ...and the other direction, which is the one that was missing: vanilla has just sent
        // this newcomer the whole tab list, vanished players included. Every loader's login event
        // fires after that packet (NeoForge's firePlayerLoggedIn and Fabric's JOIN are both at the
        // end of placeNewPlayer), so a removal sent here lands second and wins.
        if (VanishGate.anyVanished()) {
            boolean sees = canSee(player);
            TOLD.put(player.getUUID(), sees);
            if (!sees) {
                hideVanishedFrom(player);
            }
        }
    }

    static void onLogout(ServerPlayer player) {
        Capabilities.forget(player);
        TOLD.remove(player.getUUID());
        // Every hold, not just ours. The live map is rebuilt on login from the saved flag, and a
        // foreign hold left behind would hide a player nobody is holding any more — the same
        // reasoning that makes /f bypass and the teleport warmups die with the session.
        VanishGate.clear(player.getUUID());
    }

    /**
     * Vanish or reappear.
     *
     * <p>Both directions are then handled by vanilla's tracker within a tick, because
     * {@code broadcastToPlayer} has changed its answer. Vanishing additionally pushes removal
     * packets immediately — a ghost that lingers for two ticks is exactly the kind of detail that
     * makes a vanish feel unreliable, and it costs one packet per viewer to avoid.</p>
     */
    /** The hold {@code /vanish} itself places. Named so another mod cannot release it by accident. */
    public static final String COMMAND_KEY = "standards:command";

    /**
     * Hide or reveal a player under a named hold.
     *
     * <p>Several things may want somebody hidden at once — the player's own {@code /vanish}, and a
     * storyteller mod running a scene. Each holds under its own key and releases only its own, so
     * a scene ending cannot reveal somebody who had vanished themselves first. The player is hidden
     * while <b>any</b> hold stands.</p>
     *
     * @return true if the visible/hidden state actually changed, so a caller can tell a real change
     *         from a no-op and say something honest about it
     */
    public static boolean hold(ServerPlayer player, String key, boolean held) {
        boolean changed = VanishGate.hold(player.getUUID(), key, held);
        if (!changed) {
            // Somebody else still holds them, or already did. Nothing to send and nothing to
            // announce: the state on the wire is already right.
            return false;
        }
        apply(player, VanishGate.isVanished(player.getUUID()));
        return true;
    }

    /** Who is hiding this player. Empty means nobody. */
    public static java.util.Set<String> holders(ServerPlayer player) {
        return VanishGate.holders(player.getUUID());
    }

    /**
     * What {@code /vanish} drives. Releases only the command's own hold.
     *
     * <p>So a player who types {@code /vanish off} while a storyteller mod is running a scene
     * through them stays hidden — and is <b>told so</b>. The switch would otherwise report "off"
     * while they were still invisible, which is the worst of both: they walk out in front of
     * somebody believing they can be seen.</p>
     */
    public static void set(ServerPlayer player, boolean vanished) {
        hold(player, COMMAND_KEY, vanished);
        if (!vanished && VanishGate.isVanished(player.getUUID())) {
            Feedback.chat(player, Lang.fmt("msg.vanish.still_held",
                    "holders", String.join(", ", holders(player))));
        }
    }

    private static void apply(ServerPlayer player, boolean vanished) {
        if (vanished) {
            hideFromEveryone(player);
            forgetTargets(player);
        } else {
            // Nothing to send: the next tracking pass re-pairs them and vanilla sends the proper
            // spawn packets itself. Faking that by hand would mean reimplementing sendPairingData.
            showToEveryone(player);
        }
        StandardsAttachments.of(player).setVanished(vanished);

        // Last, so a listener asking Vanish.isVanished gets the new answer rather than the old
        // one. Anything another mod has drawn on this player - a nameplate, a health bar, a
        // hologram - is invisible to our tracker and can only be taken down by whoever put it
        // there. See api/vanish for why that division is the right one.
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new com.sablednah.standards.api.vanish.VanishEvent(player, vanished));
    }

    /**
     * Make anything currently hunting this player forget them.
     *
     * <p>Blocking new targets is the easy half and {@code StandardsEvents.onVanishedTargeted} does
     * it: every acquisition path runs through {@code Mob.setTarget}, which fires
     * {@code LivingChangeTargetEvent}. But a mob that already had you when you vanished never calls
     * {@code setTarget} again, so nothing fires and it keeps coming — the one hole left, and the
     * one a storyteller would meet the instant they vanished to run a scene while something was
     * chasing them.</p>
     *
     * <p>Clearing the target rather than trying to reset anger: an angered enderman or piglin will
     * try to re-acquire, and re-acquisition goes through {@code setTarget} and is refused. So the
     * two halves together close it, where either alone leaves a gap.</p>
     *
     * <p>64 blocks, comfortably past any vanilla follow range, and only on the rare act of
     * vanishing rather than per tick. What it cannot undo is a blow already in flight or a creeper
     * already lit — vanishing is walking away from a fight, not rewinding it.</p>
     */
    private static void forgetTargets(ServerPlayer player) {
        net.minecraft.world.phys.AABB around = player.getBoundingBox().inflate(64.0D);
        for (net.minecraft.world.entity.Mob mob : player.level().getEntitiesOfClass(
                net.minecraft.world.entity.Mob.class, around, m -> m.getTarget() == player)) {
            mob.setTarget(null);
        }
    }

    private static void hideFromEveryone(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (viewer == player) {
                continue;
            }
            boolean sees = canSee(viewer);
            TOLD.put(viewer.getUUID(), sees);
            if (sees) {
                continue;
            }
            unlist(viewer, player);
        }
        refreshLocator(player);
    }

    /** Take every vanished player out of one viewer's world and tab list. */
    private static void hideVanishedFrom(ServerPlayer viewer) {
        for (ServerPlayer other : viewer.level().getServer().getPlayerList().getPlayers()) {
            if (other != viewer && VanishGate.isVanished(other.getUUID())) {
                unlist(viewer, other);
                refreshLocator(other);
            }
        }
    }

    /**
     * Put every vanished player back in one viewer's tab list — a viewer who has just become
     * staff. The body follows on the next tracking pass, because {@link #TOLD} now says yes, and
     * strictly after this packet, which is the order the client needs.
     */
    private static void showVanishedTo(ServerPlayer viewer) {
        for (ServerPlayer other : viewer.level().getServer().getPlayerList().getPlayers()) {
            if (other != viewer && VanishGate.isVanished(other.getUUID())) {
                viewer.connection.send(net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
                        .createPlayerInitializing(List.of(other)));
                refreshLocator(other);
            }
        }
    }

    private static void unlist(ServerPlayer viewer, ServerPlayer hidden) {
        viewer.connection.send(new ClientboundRemoveEntitiesPacket(hidden.getId()));
        // The tab list is a separate system from entity tracking — a player removed from the
        // world but still listed is the giveaway that gives every half-built vanish away.
        viewer.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(hidden.getUUID())));
    }

    private static void showToEveryone(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (viewer == player) continue;
            viewer.connection.send(net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
                    .createPlayerInitializing(List.of(player)));
        }
        refreshLocator(player);
    }

    private Vanish() {}
}
