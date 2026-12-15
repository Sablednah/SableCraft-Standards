package com.sablednah.standards.platform;

import java.nio.file.Path;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

/**
 * The loader, behind one door. FABRIC LINE ONLY: on NeoForge these answers come from
 * {@code ServerLifecycleHooks} and {@code FMLPaths}; here from Fabric Loader and a server reference
 * held across the lifecycle events. Same shape as CityWorld's {@code platform/Platform}, which is
 * the precedent this line follows.
 */
public final class Platform {

    private static volatile MinecraftServer server;

    /** Set on SERVER_STARTING, cleared on SERVER_STOPPED. */
    public static void server(MinecraftServer running) {
        server = running;
    }

    /** The running server, or null between worlds: NeoForge's {@code getCurrentServer()}. */
    public static MinecraftServer server() {
        return server;
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static boolean isModLoaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    public static boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    private Platform() {}
}
