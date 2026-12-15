package com.sablednah.standards.platform;

import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;

/**
 * A permission node: a name and the answer when nothing has an opinion. FABRIC LINE ONLY.
 *
 * <p>Deliberately the same shape as NeoForge's {@code PermissionNode}, so the seventy-odd nodes
 * in {@code StandardsPermissions} and every command that checks one read identically on both
 * loaders. Fabric has no node registry of its own (lucko's API asks by string), which is why the
 * default lives here, and why {@link PermissionAPI} keeps the list of what was declared.</p>
 */
public final class PermissionNode<T> {

    /** Who gets a node when no permissions manager says. {@code player} is null for an offline check. */
    @FunctionalInterface
    public interface Resolver<T> {
        T resolve(ServerPlayer player, UUID uuid, Object... context);
    }

    private final String name;
    private final Resolver<T> fallback;

    public PermissionNode(String modId, String path, Resolver<T> fallback) {
        this.name = modId + "." + path;
        this.fallback = fallback;
    }

    public String getNodeName() {
        return name;
    }

    public Resolver<T> getDefaultResolver() {
        return fallback;
    }

    @Override
    public String toString() {
        return name;
    }
}
