package com.sablednah.standards.neoforge.compat;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 1.21.11's {@code SavedDataType}, rebuilt on 1.20.1's {@code DimensionDataStorage}.
 *
 * <p><b>1.20.1:</b> as the 1.21.1 line's adapter, one step older still - no {@code Factory} record
 * and no registries (an {@code ItemStack}'s NBT needs none before data components), so the
 * storage takes a loader function, a constructor and a name.</p>
 *
 * <p>From 1.21.5 a saved-data store is described by one value — id, constructor, codec — and vanilla
 * does the encoding. 1.21.1 predates that: a store overrides {@code save(CompoundTag, Provider)} and
 * hands {@code DimensionDataStorage} a factory plus a name. Every Standards store is written the newer
 * way, so this class keeps that shape and drives the older API with the same codec. The stores then
 * differ from the other lines by an import and a one-line {@link #save} override, rather than seven
 * hand-written NBT serialisers that would drift from the codecs the other branches still use.</p>
 *
 * <p><b>The file on disk is the same.</b> 1.21.1 writes {@code {data: <what save returned>,
 * DataVersion}} and 1.21.11 writes {@code {data: <what the codec encoded>, DataVersion}}; with the
 * same codec those are the same bytes, so a 1.21.1 world taken up to 1.21.11 keeps its homes, warps
 * and balances.</p>
 *
 */
public record SavedDataType<T extends SavedData>(
        String id, Supplier<T> constructor, Codec<T> codec, @Nullable DataFixTypes dataFixType) {

    /** {@code storage.computeIfAbsent(TYPE)} on 1.21.11. */
    public T get(DimensionDataStorage storage) {
        return storage.computeIfAbsent(this::read, constructor, id);
    }

    /** What {@code DimensionDataStorage} calls with the file's {@code data} tag. Public for the self-test. */
    public T read(CompoundTag tag) {
        return codec.parse(NbtOps.INSTANCE, tag)
                .getOrThrow(false, msg -> { throw new IllegalStateException("Could not read " + id + ": " + msg); });
    }

    /** The body of each store's {@code save(CompoundTag, Provider)}. */
    public CompoundTag save(T data, CompoundTag tag) {
        Tag encoded = codec.encodeStart(NbtOps.INSTANCE, data)
                .getOrThrow(false, msg -> { throw new IllegalStateException("Could not write " + id + ": " + msg); });
        if (encoded instanceof CompoundTag compound) {
            tag.merge(compound);
            return tag;
        }
        // Every Standards codec encodes a map or a record, so this is a programming error, and it must
        // be loud: a store that silently saved nothing would read back as a brand new world.
        throw new IllegalStateException(id + " did not encode to a compound: " + encoded.getType().getName());
    }
}
