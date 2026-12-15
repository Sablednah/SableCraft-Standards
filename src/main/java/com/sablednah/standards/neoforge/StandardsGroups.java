package com.sablednah.standards.neoforge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;

/**
 * The lightweight groups Standards ships with.
 *
 * <p>Deliberately basic: a name, an owner, some members, some pending invites. No claims, no
 * relations, no ranks — those are gameplay, and gameplay belongs in a mod a server chooses to
 * install. This exists so a small server gets working groups out of the box, the same way the
 * built-in economy ledger exists so {@code /balance} answers something on day one.</p>
 *
 * <p>It registers as a provider of the {@code standards:group} kind through
 * {@link com.sablednah.standards.api.groups.Groups}, which means Standards consumes its own seam
 * rather than reaching past it. That is the point: a seam only one implementation has ever crossed
 * is a seam nobody has tested, and this way the first crossing happens in code we control.</p>
 *
 * <h2>Why SavedData rather than an attachment</h2>
 *
 * <p>Same reason as homes and balances — <b>offline access</b>. "Who is in this group" must be
 * answerable when half of them are asleep, and player attachments are not loaded then. A group
 * that forgets its absent members every restart is not a group.</p>
 */
public final class StandardsGroups extends net.minecraft.world.level.saveddata.SavedData {

    /**
     * @param id      stable, and survives a rename — everything stored elsewhere keys on this
     * @param name    what the players call it, and what they change
     * @param owner   may disband, kick and rename
     * @param members includes the owner
     * @param tag     a short chat label, or empty for none. Optional in the codec so groups
     *                created before tags existed load without one.
     */
    public record Entry(String id, String name, UUID owner, List<UUID> members, String tag) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("id").forGetter(Entry::id),
                Codec.STRING.fieldOf("name").forGetter(Entry::name),
                UUIDUtil.STRING_CODEC.fieldOf("owner").forGetter(Entry::owner),
                UUIDUtil.STRING_CODEC.listOf().optionalFieldOf("members", List.of())
                        .forGetter(Entry::members),
                Codec.STRING.optionalFieldOf("tag", "").forGetter(Entry::tag))
                .apply(i, Entry::new));
    }

    /**
     * A shared home, keyed by group rather than by player.
     *
     * <p>Deliberately separate from personal homes rather than making a member's homes visible to
     * the group. "My bedroom" and "our base" are different things, and merging them means nobody
     * can have a private home any more — the sort of trade that only shows up after people have
     * already put things somewhere.</p>
     */
    private record GroupHome(String group, String name, com.sablednah.standards.core.Waypoint where) {
        static final Codec<GroupHome> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("group").forGetter(GroupHome::group),
                Codec.STRING.fieldOf("name").forGetter(GroupHome::name),
                com.sablednah.standards.core.Waypoint.CODEC.fieldOf("where").forGetter(GroupHome::where))
                .apply(i, GroupHome::new));
    }

    private record Invite(String group, UUID player, long at) {
        static final Codec<Invite> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("group").forGetter(Invite::group),
                UUIDUtil.STRING_CODEC.fieldOf("player").forGetter(Invite::player),
                Codec.LONG.fieldOf("at").forGetter(Invite::at))
                .apply(i, Invite::new));
    }

    private record Snapshot(List<Entry> groups, List<Invite> invites, List<GroupHome> homes,
            String serverGroup, List<UUID> leftServerGroup) {
        static final Codec<Snapshot> CODEC = RecordCodecBuilder.create(i -> i.group(
                Entry.CODEC.listOf().optionalFieldOf("groups", List.of()).forGetter(Snapshot::groups),
                Invite.CODEC.listOf().optionalFieldOf("invites", List.of())
                        .forGetter(Snapshot::invites),
                GroupHome.CODEC.listOf().optionalFieldOf("homes", List.of())
                        .forGetter(Snapshot::homes),
                Codec.STRING.optionalFieldOf("serverGroup", "").forGetter(Snapshot::serverGroup),
                UUIDUtil.STRING_CODEC.listOf().optionalFieldOf("leftServerGroup", List.of())
                        .forGetter(Snapshot::leftServerGroup))
                .apply(i, Snapshot::new));
    }

    private static final Codec<StandardsGroups> CODEC =
            Snapshot.CODEC.xmap(StandardsGroups::new, StandardsGroups::snapshot);

    public static final com.sablednah.standards.neoforge.compat.SavedDataType<StandardsGroups> TYPE =
            new com.sablednah.standards.neoforge.compat.SavedDataType<>(
                    "standards_groups", StandardsGroups::new, CODEC, null);

    /** 1.21.1 still asks each store to write itself; the codec does it, as on the other lines. */
    @Override
    public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag tag,
                                               net.minecraft.core.HolderLookup.Provider registries) {
        return TYPE.save(this, tag, registries);
    }

    /** Keyed by id, which never changes; the name is just a field. */
    private final Map<String, Entry> groups = new LinkedHashMap<>();
    /**
     * Player → the id of the group they are in. Kept in step by {@link #putGroup} and
     * {@link #removeGroup}, the only two places {@link #groups} changes. Without it "which group is
     * this player in" walked every member of every group — and {@code serverGroup} puts every
     * player the server has ever seen into one list, on a path chat and {@code /tpa} take.
     */
    private final Map<UUID, String> memberOf = new java.util.HashMap<>();
    /** "groupId|uuid" → when it was sent. Invites persist: one lost to a restart is a puzzle. */
    private final Map<String, Long> invites = new LinkedHashMap<>();
    /** "groupId|homename" → where. Shared, so it outlives any one member leaving. */
    private final Map<String, com.sablednah.standards.core.Waypoint> homes = new LinkedHashMap<>();
    /**
     * The id of the group {@code serverGroup} puts everyone in, recorded the first time it is
     * made. By id, so the owner renaming it does not make the next login found a second one.
     */
    private String serverGroupId = "";
    /** Who left the server group (or was kicked) and so is not put back in on login. */
    private final java.util.Set<UUID> leftServerGroup = new java.util.LinkedHashSet<>();

    private StandardsGroups() {}

    private StandardsGroups(Snapshot snapshot) {
        snapshot.groups().forEach(this::putGroup);
        snapshot.invites().forEach(i -> invites.put(key(i.group(), i.player()), i.at()));
        snapshot.homes().forEach(h -> homes.put(homeKey(h.group(), h.name()), h.where()));
        serverGroupId = snapshot.serverGroup();
        leftServerGroup.addAll(snapshot.leftServerGroup());
    }

    private Snapshot snapshot() {
        List<Invite> out = new ArrayList<>();
        invites.forEach((k, at) -> {
            int split = k.indexOf('|');
            out.add(new Invite(k.substring(0, split), UUID.fromString(k.substring(split + 1)), at));
        });
        List<GroupHome> savedHomes = new ArrayList<>();
        homes.forEach((k, where) -> {
            int split = k.indexOf('|');
            savedHomes.add(new GroupHome(k.substring(0, split), k.substring(split + 1), where));
        });
        return new Snapshot(List.copyOf(groups.values()), out, savedHomes,
                serverGroupId, List.copyOf(leftServerGroup));
    }

    public static StandardsGroups get(MinecraftServer server) {
        return TYPE.get(server.overworld().getDataStorage());
    }

    private static String key(String group, UUID player) {
        return group + "|" + player;
    }

    /**
     * Ids are opaque and unrelated to the name.
     *
     * <p>Deriving one from the other is the obvious shortcut and it breaks the moment somebody
     * renames: either the id moves — and everything storing it is orphaned — or it stays and no
     * longer resembles the group, which is fine until a second group takes the old name and the
     * two collide. An opaque id has neither problem.</p>
     */
    private static String homeKey(String group, String name) {
        return group + "|" + name.toLowerCase(java.util.Locale.ROOT);
    }

    private static String freshId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    // --- reading ---

    public Optional<Entry> byId(String id) {
        return Optional.ofNullable(groups.get(id));
    }

    /** By the player-facing name, case-insensitively. Names are unique among live groups. */
    public Optional<Entry> byName(String name) {
        return groups.values().stream()
                .filter(g -> g.name().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * The group this player is in, if any.
     *
     * <p>Exclusive by design: one group per player. A lightweight system that allowed several
     * would need a way to say which one a shared home belongs to, and answering that question is
     * the point at which it stops being lightweight.</p>
     */
    public Optional<Entry> of(UUID player) {
        String id = memberOf.get(player);
        return id == null ? Optional.empty() : Optional.ofNullable(groups.get(id));
    }

    /** The id of the group this player is in, or null. One lookup: safe on any hot path. */
    public @org.jetbrains.annotations.Nullable String groupIdOf(UUID player) {
        return memberOf.get(player);
    }

    private void putGroup(Entry entry) {
        Entry old = groups.put(entry.id(), entry);
        if (old != null) {
            old.members().forEach(m -> memberOf.remove(m, entry.id()));
        }
        entry.members().forEach(m -> memberOf.put(m, entry.id()));
    }

    private @org.jetbrains.annotations.Nullable Entry removeGroup(String groupId) {
        Entry old = groups.remove(groupId);
        if (old != null) {
            old.members().forEach(m -> memberOf.remove(m, groupId));
        }
        return old;
    }

    public List<Entry> all() {
        return List.copyOf(groups.values());
    }

    public boolean isInvited(String groupId, UUID player) {
        Long sent = invites.get(key(groupId, player));
        return sent != null && !expired(sent);
    }

    /**
     * Whether an invite sent at this time has lapsed.
     *
     * <p>Zero means never, which is the default: on a small server an invite that quietly
     * evaporates is more annoying than one that lingers, and neither party is told when it goes.
     * The config exists for servers where they pile up.</p>
     */
    private static boolean expired(long sentAt) {
        int seconds = com.sablednah.standards.StandardsConfig.GROUP_INVITE_TIMEOUT.get();
        return seconds > 0 && System.currentTimeMillis() - sentAt > seconds * 1000L;
    }

    /**
     * Drop lapsed invites. Called from the read paths rather than on a timer — there is no
     * observable difference, and a timer is a thing to keep running correctly for no gain.
     */
    public void pruneInvites() {
        if (invites.entrySet().removeIf(e -> expired(e.getValue()))) {
            setDirty();
        }
    }

    public List<Entry> invitesFor(UUID player) {
        pruneInvites();
        return invites.keySet().stream()
                .filter(k -> k.endsWith("|" + player))
                .map(k -> groups.get(k.substring(0, k.indexOf('|'))))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    // --- writing ---

    /** @return the new group, or empty if that name is taken or they are already in one */
    /**
     * A name or tag as it will actually be stored.
     *
     * <p>Colour codes come out. A group name and its tag are printed in other people's chat by
     * the decorator, so leaving them in hands any player a formatting channel into everybody
     * else's screen — the same hole {@code stripCodes} closes for chat itself, arriving through
     * a different door. {@code &k} is the sharp end: an obfuscated tag is unreadable noise on
     * every line its members speak, and a tag of {@code &k} alone measures four characters and
     * displays none.</p>
     *
     * <p>Done here rather than in the commands so that every route in gets it — the commands are
     * the only caller today, and the day they are not is not the day to remember this.</p>
     */
    public static String clean(String text) {
        return com.sablednah.standards.neoforge.Feedback.stripCodes(text).trim();
    }

    public Optional<Entry> create(String rawName, UUID owner) {
        String name = clean(rawName);
        if (name.isEmpty() || byName(name).isPresent() || of(owner).isPresent()) {
            return Optional.empty();
        }
        Entry entry = new Entry(freshId(), name, owner, List.of(owner), "");
        putGroup(entry);
        setDirty();
        return Optional.of(entry);
    }

    public void invite(String groupId, UUID player) {
        invites.put(key(groupId, player), System.currentTimeMillis());
        setDirty();
    }

    public void revokeInvite(String groupId, UUID player) {
        if (invites.remove(key(groupId, player)) != null) {
            setDirty();
        }
    }

    /** @return true if they joined; false if the invite was gone or they are already in a group */
    public boolean join(String groupId, UUID player) {
        Entry entry = groups.get(groupId);
        if (entry == null || !isInvited(groupId, player) || of(player).isPresent()) {
            return false;
        }
        List<UUID> members = new ArrayList<>(entry.members());
        members.add(player);
        putGroup(new Entry(entry.id(), entry.name(), entry.owner(),
                List.copyOf(members), entry.tag()));
        invites.remove(key(groupId, player));
        leftServerGroup.remove(player);
        setDirty();
        return true;
    }

    /**
     * Put a player in without an invite: the server group, on login. Same result as an accepted
     * invite, and false for the same reasons — no such group, or already in one.
     */
    public boolean admit(String groupId, UUID player) {
        Entry entry = groups.get(groupId);
        if (entry == null || of(player).isPresent()) {
            return false;
        }
        List<UUID> members = new ArrayList<>(entry.members());
        members.add(player);
        putGroup(new Entry(entry.id(), entry.name(), entry.owner(),
                List.copyOf(members), entry.tag()));
        invites.remove(key(groupId, player));
        leftServerGroup.remove(player);
        setDirty();
        return true;
    }

    public String serverGroupId() {
        return serverGroupId;
    }

    public void setServerGroupId(String id) {
        if (!serverGroupId.equals(id)) {
            serverGroupId = id;
            setDirty();
        }
    }

    /** Whether they walked out of (or were kicked from) the server group, and so stay out. */
    public boolean leftServerGroup(UUID player) {
        return leftServerGroup.contains(player);
    }

    /**
     * Remove a member. The owner leaving <b>disbands</b> the group.
     *
     * <p>Rather than silently promoting somebody who never asked to run it. If a server wants
     * succession, that is a faction mod's job — and a lightweight group quietly changing hands is
     * a surprise, whereas one that ends when its owner leaves is at least predictable.</p>
     *
     * @return true if anything changed
     */
    public boolean leave(String groupId, UUID player) {
        Entry entry = groups.get(groupId);
        if (entry == null || !entry.members().contains(player)) {
            return false;
        }
        // Leaving and being kicked both come through here, and both should stick: a kicked player
        // put straight back on their next login would make the kick meaningless.
        if (groupId.equals(serverGroupId)) {
            leftServerGroup.add(player);
        }
        if (entry.owner().equals(player)) {
            return disband(groupId);
        }
        List<UUID> members = new ArrayList<>(entry.members());
        members.remove(player);
        putGroup(new Entry(entry.id(), entry.name(), entry.owner(),
                List.copyOf(members), entry.tag()));
        setDirty();
        return true;
    }

    /**
     * Set or clear the short chat label. Pass an empty string to remove it.
     *
     * <p>Unique among live groups, case-insensitively, for the same reason names are: two groups
     * rendering as {@code [TCB]} in chat is worse than either having no tag at all, because a
     * reader cannot tell which is which and has no way to find out.</p>
     *
     * @return false if another group already uses that tag
     */
    public boolean setTag(String groupId, String rawTag) {
        String tag = clean(rawTag);
        Entry entry = groups.get(groupId);
        if (entry == null) {
            return false;
        }
        if (!tag.isEmpty()) {
            boolean taken = groups.values().stream()
                    .anyMatch(g -> !g.id().equals(groupId) && g.tag().equalsIgnoreCase(tag));
            if (taken) {
                return false;
            }
        }
        putGroup(new Entry(entry.id(), entry.name(), entry.owner(), entry.members(), tag));
        setDirty();
        return true;
    }

    /** By its short chat label, case-insensitively. */
    public Optional<Entry> byTag(String tag) {
        return tag.isEmpty() ? Optional.empty()
                : groups.values().stream().filter(g -> g.tag().equalsIgnoreCase(tag)).findFirst();
    }

    // --- shared homes ---

    public Optional<com.sablednah.standards.core.Waypoint> home(String groupId, String name) {
        return Optional.ofNullable(homes.get(homeKey(groupId, name)));
    }

    public List<String> homeNames(String groupId) {
        String prefix = groupId + "|";
        return homes.keySet().stream()
                .filter(k -> k.startsWith(prefix))
                .map(k -> k.substring(prefix.length()))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    /** @return false if the group already has this many and this is a new name */
    public boolean setHome(String groupId, String name,
            com.sablednah.standards.core.Waypoint where, int limit) {
        String key = homeKey(groupId, name);
        if (limit >= 0 && !homes.containsKey(key) && homeNames(groupId).size() >= limit) {
            return false;
        }
        homes.put(key, where);
        setDirty();
        return true;
    }

    public boolean deleteHome(String groupId, String name) {
        if (homes.remove(homeKey(groupId, name)) == null) {
            return false;
        }
        setDirty();
        return true;
    }

    public boolean disband(String groupId) {
        if (removeGroup(groupId) == null) {
            return false;
        }
        invites.keySet().removeIf(k -> k.startsWith(groupId + "|"));
        // The homes go with it. Leaving them orphaned would let a new group with a recycled id
        // inherit somebody else's base, which is exactly why ids are opaque and never reused.
        homes.keySet().removeIf(k -> k.startsWith(groupId + "|"));
        setDirty();
        return true;
    }

    /**
     * Rename, keeping the id.
     *
     * <p>The id is what everything else stores, so a rename must not move it — that is the whole
     * reason {@link Entry#id()} exists separately from {@link Entry#name()}.</p>
     *
     * @return false if the new name is taken by a different group
     */
    public boolean rename(String groupId, String rawName) {
        String newName = clean(rawName);
        Entry entry = groups.get(groupId);
        if (entry == null || newName.isEmpty()) {
            return false;
        }
        Optional<Entry> clash = byName(newName);
        if (clash.isPresent() && !clash.get().id().equals(groupId)) {
            return false;
        }
        putGroup(new Entry(entry.id(), newName, entry.owner(), entry.members(),
                entry.tag()));
        setDirty();
        return true;
    }
}
