package com.sablednah.standards.neoforge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import com.sablednah.standards.neoforge.compat.SavedDataType;

/**
 * Minutes each player has been online and not away, in a file of its own.
 *
 * <p>⚠ <b>Split out of {@link StandardsData} for its write rate, not its meaning.</b> Promotions
 * add a minute for every active player every minute, so while anybody was online the main store
 * was always dirty — and every autosave re-encoded every home, warp, balance, name and standing
 * on the server thread to save one changed number. Here, an autosave re-encodes a map of longs.</p>
 *
 * <p>Reached only through {@code StandardsData}'s own playtime methods, so callers did not change.
 * A save from before the split still carries {@code playedMinutes} in the main file; it is moved
 * here the first time the store is opened, and the main file stops carrying it.</p>
 */
public final class Playtime extends SavedData {

    private static final Codec<Playtime> CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG)
                    .xmap(Playtime::new, p -> Map.copyOf(p.minutes));

    public static final SavedDataType<Playtime> TYPE = new SavedDataType<>(
            "standards_playtime", Playtime::new, CODEC, null);

    /** 1.21.1 still asks each store to write itself; the codec does it, as on the other lines. */
    @Override
    public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag tag,
                                               net.minecraft.core.HolderLookup.Provider registries) {
        return TYPE.save(this, tag, registries);
    }

    private final Map<UUID, Long> minutes = new LinkedHashMap<>();

    private Playtime() {}

    private Playtime(Map<UUID, Long> saved) {
        minutes.putAll(saved);
    }

    static Playtime get(MinecraftServer server) {
        return TYPE.get(server.overworld().getDataStorage());
    }

    long of(UUID player) {
        return minutes.getOrDefault(player, 0L);
    }

    List<UUID> players() {
        return List.copyOf(minutes.keySet());
    }

    void add(UUID player, long count) {
        minutes.merge(player, count, Long::sum);
        setDirty();
    }

    boolean forget(UUID player) {
        if (minutes.remove(player) == null) {
            return false;
        }
        setDirty();
        return true;
    }

    /**
     * Take over the counts a pre-split main file still held. The larger of the two wins, so a
     * migration that somehow ran twice cannot double anybody's time.
     */
    void adopt(Map<UUID, Long> legacy) {
        legacy.forEach((id, m) -> minutes.merge(id, m, Math::max));
        setDirty();
    }
}
