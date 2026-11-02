package com.sablednah.standards.neoforge;

import java.util.Optional;
import java.util.UUID;

import com.sablednah.standards.StandardsConfig;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code serverGroup}: one world, one party. The first player on founds the group; everybody
 * after them who is in no group is put in it on login.
 *
 * <p>Asked for by ZARP, whose multiplayer is a single crew and whose party quests run on the
 * built-in groups. Off unless the config names a group.</p>
 *
 * <p>The group is found by the <b>id</b> recorded when it was made, never by the configured name
 * after that: the owner renaming it must not make the next login found a second one. The name is
 * consulted only while no recorded group exists, which is also what lets an admin found it first.</p>
 */
public final class ServerGroup {

    private ServerGroup() {}

    /** What {@link #place} did. */
    public enum Outcome { NOTHING, FOUNDED, JOINED }

    public record Placed(Outcome outcome, Optional<StandardsGroups.Entry> group) {
        static final Placed NOTHING = new Placed(Outcome.NOTHING, Optional.empty());
    }

    /**
     * The whole decision, with the config passed in so the self-test can drive it against the real
     * store. Nothing here sends a message.
     */
    public static Placed place(StandardsGroups store, UUID player, String configuredName, boolean rejoin) {
        String name = StandardsGroups.clean(configuredName == null ? "" : configuredName);
        if (name.isEmpty() || store.of(player).isPresent()) {
            return Placed.NOTHING;
        }
        if (store.leftServerGroup(player) && !rejoin) {
            return Placed.NOTHING;
        }
        Optional<StandardsGroups.Entry> group = store.byId(store.serverGroupId());
        if (group.isEmpty()) {
            group = store.byName(name);
        }
        if (group.isEmpty()) {
            Optional<StandardsGroups.Entry> made = store.create(name, player);
            made.ifPresent(e -> store.setServerGroupId(e.id()));
            return made.isPresent() ? new Placed(Outcome.FOUNDED, made) : Placed.NOTHING;
        }
        store.setServerGroupId(group.get().id());
        if (!store.admit(group.get().id(), player)) {
            return Placed.NOTHING;
        }
        // Re-read: the entry above predates this member.
        return new Placed(Outcome.JOINED, store.byId(group.get().id()));
    }

    static void onLogin(ServerPlayer player) {
        if (!StandardsConfig.ENABLE_GROUPS.get()) {
            return;
        }
        var server = player.level().getServer();
        Placed placed = place(StandardsGroups.get(server), player.getUUID(),
                StandardsConfig.SERVER_GROUP.get(), StandardsConfig.SERVER_GROUP_REJOIN.get());
        if (placed.group().isEmpty()) {
            return;
        }
        StandardsGroups.Entry group = placed.group().get();
        if (placed.outcome() == Outcome.FOUNDED) {
            Feedback.chat(player, Lang.fmt("msg.group.server_founded", "name", group.name()));
            return;
        }
        Feedback.chat(player, Lang.fmt("msg.group.server_joined", "name", group.name()));
        String joined = Lang.fmt("msg.group.member_joined", "player", player.getName().getString());
        // Walk who is online, not who is a member: the server group holds everyone ever seen.
        StandardsGroups store = StandardsGroups.get(server);
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
            if (online != player && group.id().equals(store.groupIdOf(online.getUUID()))) {
                Feedback.chat(online, joined);
            }
        }
    }
}
