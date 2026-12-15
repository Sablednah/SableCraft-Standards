package com.sablednah.standards;

import com.mojang.logging.LogUtils;
import com.sablednah.standards.neoforge.StandardsAttachments;
import com.sablednah.standards.neoforge.StandardsCommands;
import com.sablednah.standards.neoforge.StandardsEconomy;
import com.sablednah.standards.neoforge.StandardsEvents;

// Forge Config API Port 8.x (1.20.1): Forge's config API, not NeoForge's - ForgeConfigSpec and
// net.minecraftforge's ModConfig, registered through the v2 ForgeConfigRegistry. The same API the
// 1.20.1 Forge line uses natively, so StandardsConfig is that line's file.
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import fuzs.forgeconfigapiport.api.config.v2.ModConfigEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraftforge.fml.config.ModConfig;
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
public class Standards implements ModInitializer {

    /** Must match mod_id in gradle.properties and modId in mods.toml. */
    public static final String MODID = "standards";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Setup runs once, on the first config load; a later reload must not install twice. */
    private static boolean setUp;

    /**
     * FABRIC LINE: the common entrypoint, named in fabric.mod.json. It does what the NeoForge
     * constructor does, with Fabric API's callbacks where NeoForge has buses.
     */
    @Override
    public void onInitialize() {
        // Which bytes, not just which release - see BuildInfo. This line is what a bug report can
        // quote, and the only record of what actually ran.
        LOGGER.info("SableCraft Standards {}", BuildInfo.describe());

        // NeoForge's FMLCommonSetupEvent, and for the same reason: the economy provider's priority
        // is a config value, so it cannot be read before config is loaded. Listening BEFORE
        // registering covers both ways Forge Config API Port might load a common config (during
        // register, or later), so the order here does not depend on knowing which.
        ModConfigEvents.loading(MODID).register(config -> {
            if (setUp || config.getSpec() != StandardsConfig.SPEC) {
                return;
            }
            setUp = true;
            StandardsEconomy.registerIfEnabled();
            com.sablednah.standards.neoforge.StandardsReputation.registerIfEnabled();
            // After config is loaded, because which actions exist depends on which commands the
            // config left registered.
            com.sablednah.standards.neoforge.StandardsActions.registerAll();
            com.sablednah.standards.neoforge.Vanish.install();
            com.sablednah.standards.neoforge.FireProtection.install();
            com.sablednah.standards.neoforge.StandardsEvents.installChatGates();
            installCombat();
        });
        ForgeConfigRegistry.INSTANCE.register(MODID, ModConfig.Type.COMMON, StandardsConfig.SPEC);

        StandardsAttachments.register();
        com.sablednah.standards.network.StandardsNetwork.register();
        com.sablednah.standards.neoforge.permissions.StandardsPermissionHandler.install();

        // Player lifecycle, teleport bookkeeping, permissions: what NeoForge.EVENT_BUS.register
        // does with the @SubscribeEvent methods.
        StandardsEvents.register();
        // Dormant unless -Dstandards.selftest=true; see SelfTest.
        com.sablednah.standards.neoforge.SelfTest.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                StandardsCommands.register(dispatcher, buildContext));
    }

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
