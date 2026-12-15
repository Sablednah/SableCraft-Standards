package com.sablednah.standards;

import com.mojang.logging.LogUtils;
import com.sablednah.standards.neoforge.StandardsAttachments;
import com.sablednah.standards.neoforge.StandardsCommands;
import com.sablednah.standards.neoforge.StandardsEconomy;
import com.sablednah.standards.neoforge.StandardsEvents;
import com.sablednah.standards.neoforge.StandardsPermissions;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

/**
 * Standards — the commands a server always ends up needing.
 *
 * <p>Server-authoritative by design: every command works for an unmodified vanilla client,
 * because the point of a server utility mod is that players do not have to install anything.
 * The optional client half only adds convenience.</p>
 *
 * <p>Layout follows the house style: loader-light logic under {@code core}, NeoForge glue under
 * {@code neoforge}, wire formats under {@code network}, and the stable surface other mods
 * compile against under {@code api} — nothing in {@code api} may move without a version bump.</p>
 */
@Mod(Standards.MODID)
public class Standards {

    /** Must match mod_id in gradle.properties and modId in mods.toml. */
    public static final String MODID = "standards";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * ⚠ No arguments: MinecraftForge 47 constructs a {@code @Mod} through a no-arg constructor and
     * injects nothing (NeoForge passes the bus and container). The bus comes from the loading context.
     * CityWorld's 1.20.1 port lost a round to exactly this.
     */
    public Standards() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // Which bytes, not just which release — see BuildInfo. This line is what a bug report can
        // quote, and the only record of what actually ran.
        LOGGER.info("SableCraft Standards {}", BuildInfo.describe());

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, StandardsConfig.SPEC);

        // Mod bus: attachments and the optional network channel.
        StandardsAttachments.register(modEventBus);
        com.sablednah.standards.network.StandardsNetwork.register();
        // Common setup, not the constructor: the economy provider's priority is a config value,
        // and config is not loaded yet while mods are still being constructed. Setup still runs
        // long before any server starts, so the choice of ledger is settled before it can matter.
        modEventBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) ->
                event.enqueueWork(() -> {
                    StandardsEconomy.registerIfEnabled();
                    // Same reason as the economy above: the priority is a config value, so this
                    // cannot happen in the constructor.
                    com.sablednah.standards.neoforge.StandardsReputation.registerIfEnabled();
                    // After config is loaded, because which actions exist depends on which
                    // commands the config left registered.
                    com.sablednah.standards.neoforge.StandardsActions.registerAll();
                    com.sablednah.standards.neoforge.Vanish.install();
                    com.sablednah.standards.neoforge.FireProtection.install();
                    com.sablednah.standards.neoforge.StandardsEvents.installChatGates();
                    installCombat();
                }));

        // Game bus: player lifecycle, teleport bookkeeping, permissions, commands.
        MinecraftForge.EVENT_BUS.register(StandardsEvents.class);
        MinecraftForge.EVENT_BUS.register(StandardsPermissions.class);
        // Dormant unless -Dstandards.selftest=true; see SelfTest.
        MinecraftForge.EVENT_BUS.register(com.sablednah.standards.neoforge.SelfTest.class);
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                StandardsCommands.register(event.getDispatcher(), event.getBuildContext()));

        // Forge 47 has no @Mod(dist = CLIENT) second entry point, so the client half is started from
        // here. Named only inside this branch, so a dedicated server never loads a client class.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.sablednah.standards.client.StandardsClient.init(modEventBus);
        }
    }

    /**
     * Hand the combat facade its durations.
     *
     * <p>At setup rather than in the constructor, because these are config values and config is
     * not loaded while mods are still being built — the same reason the economy provider registers
     * here. Until this runs every duration is zero, which means no tagging at all: the safe
     * direction for a facade another mod may call before we are ready.</p>
     */
    private static void installCombat() {
        com.sablednah.standards.api.combat.Combat.install(
                ordinal -> switch (com.sablednah.standards.api.combat.CombatKind.values()[ordinal]) {
                    case PVE -> StandardsConfig.COMBAT_PVE_SECONDS.get();
                    case PVP -> StandardsConfig.COMBAT_PVP_SECONDS.get();
                    case SKILL -> StandardsConfig.COMBAT_SKILL_SECONDS.get();
                },
                kind -> switch (kind) {
                    case PVE -> StandardsConfig.COMBAT_PVE_BLOCKS_TELEPORT.get();
                    case PVP -> StandardsConfig.COMBAT_PVP_BLOCKS_TELEPORT.get();
                    case SKILL -> StandardsConfig.COMBAT_SKILL_BLOCKS_TELEPORT.get();
                });
    }
}
