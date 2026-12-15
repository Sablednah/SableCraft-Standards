package com.sablednah.standards.platform;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.server.level.ServerPlayer;

/**
 * Permission questions, answered through lucko's fabric-permissions-api. FABRIC LINE ONLY.
 *
 * <p>The contract is NeoForge's {@code PermissionAPI}, kept on purpose: a manager that has an
 * opinion answers, and {@link TriState#DEFAULT} falls through to the node's own resolver. That is
 * exactly what makes LuckPerms honour our op-level defaults on NeoForge, and it is what lucko's
 * API does on Fabric, because LuckPerms answers on both through the same rule.</p>
 *
 * <p><b>What does not carry over is the choice of handler.</b> NeoForge has a setting
 * ({@code permissionHandler} in {@code neoforge-server.toml}) and the owner picks one; Fabric has
 * no selector at all: every listener on {@code PermissionCheckEvent} gets asked and the first that
 * answers wins. See {@code StandardsPermissionHandler.isActive()} for the rule this line uses.</p>
 */
public final class PermissionAPI {

    private static final Map<String, PermissionNode<?>> REGISTERED = new LinkedHashMap<>();

    /** The handler NeoForge would name: ours, LuckPerms, or nobody. Informational only. */
    public static String getActivePermissionHandler() {
        if (com.sablednah.standards.neoforge.permissions.StandardsPermissionHandler.isActive()) {
            return com.sablednah.standards.neoforge.permissions.StandardsPermissionHandler.IDENTIFIER
                    .toString();
        }
        return Platform.isModLoaded("luckperms") ? "luckperms" : "fabric-permissions-api (no manager)";
    }

    /** Replace the gathered set: NeoForge's {@code PermissionGatherEvent.Nodes}, run at server start. */
    public static synchronized void setRegisteredNodes(Collection<? extends PermissionNode<?>> nodes) {
        REGISTERED.clear();
        nodes.forEach(node -> REGISTERED.put(node.getNodeName(), node));
    }

    public static synchronized Collection<PermissionNode<?>> getRegisteredNodes() {
        return Collections.unmodifiableCollection(new java.util.ArrayList<>(REGISTERED.values()));
    }

    public static <T> T getPermission(ServerPlayer player, PermissionNode<T> node) {
        TriState said = Permissions.getPermissionValue(player, node.getNodeName());
        if (said != TriState.DEFAULT) {
            @SuppressWarnings("unchecked")
            T answer = (T) (Object) said.get();
            return answer;
        }
        return node.getDefaultResolver().resolve(player, player.getUUID());
    }

    /**
     * The offline question, through lucko's offline dispatch (so the self-test exercises the path
     * a real manager answers on). Waits for the answer: ours is immediate, and an offline check
     * is an admin's question, never a hot path.
     */
    public static <T> T getOfflinePermission(java.util.UUID player, PermissionNode<T> node) {
        TriState said = Permissions.getPermissionValue(player, node.getNodeName()).join();
        if (said != TriState.DEFAULT) {
            @SuppressWarnings("unchecked")
            T answer = (T) (Object) said.get();
            return answer;
        }
        return node.getDefaultResolver().resolve(null, player);
    }

    private PermissionAPI() {}
}
