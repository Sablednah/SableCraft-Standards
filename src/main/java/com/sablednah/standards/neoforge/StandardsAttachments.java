package com.sablednah.standards.neoforge;

import com.mojang.serialization.Codec;
import com.sablednah.standards.Standards;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The player's switches and their trail home, on MinecraftForge 1.20.1.
 *
 * <p><b>A capability, because Forge 47 has no attachments.</b> On NeoForge this class registers one
 * {@code AttachmentType} with {@code copyOnDeath()} and the loader does the rest. Here the same
 * three jobs are done by hand: attach to every player, save with them, and copy across death (and
 * the End-portal return, which also makes a new player object - NeoForge copies on that one
 * regardless). The copy is the part that matters: without it {@code /back} after dying takes you
 * nowhere, and a flying player respawns grounded.</p>
 *
 * <p>Callers only ever see {@link #of(ServerPlayer)}, which is why the rest of the mod is the same
 * on every line. The saved form is {@code PlayerState}'s own codec, as on NeoForge, though under
 * Forge's {@code ForgeCaps} tag rather than NeoForge's attachments tag - so these per-player flags
 * (not homes or balances, which live in {@code StandardsData}) do not follow a world from Forge
 * 1.20.1 to a NeoForge line.</p>
 */
public final class StandardsAttachments {

    private static final ResourceLocation ID = new ResourceLocation(Standards.MODID, "state");
    private static final Codec<PlayerState> CODEC = PlayerState.MAP_CODEC.codec();

    /** Holds the state rather than being it, so a copy across death can replace it whole. */
    public static final class Holder {
        private PlayerState state = new PlayerState();
    }

    public static final Capability<Holder> STATE = CapabilityManager.get(new CapabilityToken<>() {});

    /** The state for a player, creating the default on first touch. */
    public static PlayerState of(ServerPlayer player) {
        return player.getCapability(STATE)
                .orElseThrow(() -> new IllegalStateException(
                        "No Standards state on " + player.getScoreboardName()))
                .state;
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterCapabilitiesEvent event) -> event.register(Holder.class));
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, StandardsAttachments::attach);
        MinecraftForge.EVENT_BUS.addListener(StandardsAttachments::copy);
    }

    private static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(ID, new Provider());
        }
    }

    /** NeoForge's {@code copyOnDeath}, by hand. Through the codec, so the copy is the saved form. */
    private static void copy(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        // A dead player's capabilities are invalidated before Clone fires; revive them to read.
        original.reviveCaps();
        try {
            original.getCapability(STATE).ifPresent(old -> event.getEntity().getCapability(STATE)
                    .ifPresent(fresh -> fresh.state = decode(encode(old.state))));
        } finally {
            original.invalidateCaps();
        }
    }

    private static Tag encode(PlayerState state) {
        return CODEC.encodeStart(NbtOps.INSTANCE, state)
                .getOrThrow(false, msg -> Standards.LOGGER.error("Could not write player state: {}", msg));
    }

    private static PlayerState decode(Tag tag) {
        return CODEC.parse(NbtOps.INSTANCE, tag).resultOrPartial(
                        msg -> Standards.LOGGER.error("Could not read player state, starting fresh: {}", msg))
                .orElseGet(PlayerState::new);
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final Holder holder = new Holder();
        private final LazyOptional<Holder> optional = LazyOptional.of(() -> holder);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return STATE.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return encode(holder.state) instanceof CompoundTag tag ? tag : new CompoundTag();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            holder.state = decode(tag);
        }
    }

    private StandardsAttachments() {}
}
