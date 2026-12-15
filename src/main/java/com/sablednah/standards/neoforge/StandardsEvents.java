package com.sablednah.standards.neoforge;

import com.sablednah.standards.Standards;
import com.sablednah.standards.StandardsConfig;
import com.sablednah.standards.api.economy.Economy;
import com.sablednah.standards.core.Waypoint;

import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import com.sablednah.standards.api.chat.Chat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Game-bus handlers: player lifecycle, keeping the switches applied, and driving teleport warmups.
 *
 * <p>Most of this file exists because <b>Minecraft does not keep a player's abilities for us.</b>
 * Respawning, changing dimension and changing game mode all rebuild the ability flags from the
 * game mode, so a player who was flying stops flying and never gets told why. Every essentials
 * package eventually grows these handlers; putting them in from the start is cheaper than
 * discovering them one bug report at a time.</p>
 */
public final class StandardsEvents {


    /**
     * Note which command a player is running, so a teleport made during it can say so.
     *
     * <p>Cleared straight after. The event fires around the whole dispatch, so a teleport queued
     * with a warmup lands long after this has gone — {@link Teleports} therefore takes the label
     * when the teleport is <em>requested</em>, not when it arrives.</p>
     */
    @SubscribeEvent
    static void onCommand(net.neoforged.neoforge.event.CommandEvent event) {
        var source = event.getParseResults().getContext().getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            return;
        }
        CommandTrace.begin(player.getUUID(), event.getParseResults().getReader().getString());
        // Cleared next tick rather than here: the dispatcher has not run yet when this fires, so
        // clearing now would clear it before the command it describes has done anything.
        player.level().getServer().execute(() -> CommandTrace.end(player.getUUID()));
    }

    @SubscribeEvent
    static void onServerStarting(ServerAboutToStartEvent event) {
        // Before anything reads saved data. 26.1 moved every store into a namespaced folder, so a
        // world upgraded from 1.21.11 would otherwise find no file, make an empty one, and lose
        // every home on the server without a single error.
        SaveMigration.run(event.getServer());
        // messages.yml: written with the full catalogue on first run, merged thereafter.
        Lang.load();
    }

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        Teleports.tick(event.getServer());
        TeleportRequests.tick(event.getServer());
        Afk.tick(event.getServer());
        com.sablednah.standards.neoforge.permissions.Promotions.tick(event.getServer());
        // Twice a second, and only sends where the answer moved. See Capabilities.tick for why
        // this is polled rather than notified from every command that could change an answer.
        //
        // Not driven by the inventory opening, which was the obvious idea and is not available:
        // a player's own inventory is a client-side screen with no server round trip, so there is
        // no event to hang a refresh on. PlayerContainerEvent.Open fires for chests, not for this.
        // A serverbound "resend me" payload would work and would be the first serverbound payload
        // in the seam; at half a second it is not worth the surface, and the on/off state is read
        // live every frame so a toggle lights up without the button list changing at all.
        if (++capabilityTicks % 10 == 0) {
            Capabilities.tick(event.getServer());
            // Same cadence and the same reason: a permission can move from anywhere, and only a
            // poll hears all of them. See Vanish.TOLD.
            Vanish.tick(event.getServer());
        }
    }

    private static int capabilityTicks;

    // --- lifecycle ---

    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        healStaleWalkSpeed(player);

        // The name cache is what makes /eco give <offline player> and /baltop rows possible.
        StandardsData data = StandardsData.get(player.level().getServer());
        data.rememberName(player);
        // The wall clock a promotion rule waits on. Recorded on every login rather than only on a
        // detectably-first one: a server that installs this today has players it has seen for
        // months, and starting their clock now is the only honest option available.
        data.rememberFirstSeen(player.getUUID(), System.currentTimeMillis());
        placeInStartingGroup(player);
        ServerGroup.onLogin(player);
        if (StandardsConfig.ENABLE_ECONOMY.get() && Economy.isAvailable()) {
            Economy.createAccount(player.getUUID());
        }
        applySwitches(player);
        Vanish.onLogin(player);
        // Guarded inside: a vanilla client never negotiated the channel and must not be sent to.
        Capabilities.send(player);
        remindOfPersistedSwitches(player);
        if (StandardsConfig.ENABLE_MAIL.get()) {
            com.sablednah.standards.neoforge.commands.MailCommands.announceOnLogin(player);
        }
        // The MOTD last, so it sits at the bottom of the join spam where it will actually be
        // read rather than being pushed off by the switch reminder and the mail notice.
        if (StandardsConfig.ENABLE_MOTD.get()) {
            String motd = com.sablednah.standards.neoforge.commands.InfoCommands.render("msg.motd", player);
            if (!motd.isEmpty()) {
                Feedback.chat(player, motd);
            }
        }
    }

    /**
     * Undo a walking speed persisted by a broken earlier build of this mod.
     *
     * <p>Between the first {@code /speed walk} and its fix, Standards wrote
     * {@code abilities.walkingSpeed}. That value is saved in the player's NBT, and
     * {@code Player.readAdditionalSaveData} seeds the {@code MOVEMENT_SPEED} base from it at every
     * login — so our multiplier would apply on top of an already-inflated base and double again on
     * each relog. 2x becomes 4x becomes 8x, silently.</p>
     *
     * <p>Only fires when the value is not vanilla's <em>and</em> the attribute base matches it,
     * which together mean it was seeded from the ability rather than set by somebody else. And
     * only at login, because that is the one moment the stale value can do any harm — repeating it
     * on every respawn would stomp any mod that legitimately sets a walking baseline, which is
     * exactly the complaint we would raise if it were done to us.</p>
     */
    private static void healStaleWalkSpeed(ServerPlayer player) {
        var abilities = player.getAbilities();
        if (abilities.getWalkingSpeed() == 0.1F) {
            return;
        }
        AttributeInstance walking = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (walking == null || walking.getBaseValue() != abilities.getWalkingSpeed()) {
            return;
        }
        Standards.LOGGER.info("Resetting a stale walking speed of {} for {}",
                abilities.getWalkingSpeed(), player.getName().getString());
        abilities.setWalkingSpeed(0.1F);
        walking.setBaseValue(0.1D);
        player.onUpdateAbilities();
    }

    /**
     * Tell a returning player which switches are still on.
     *
     * <p>Flight, god mode and vanish all survive a logout on purpose. The trouble is that two of
     * them are <em>silent</em>: a vanished player looks exactly like a lonely server, and the only
     * hint is mobs quietly ignoring you. Reported by exactly that route — "interesting, zombies
     * are ignoring me" — after being invisible across three server restarts without knowing.</p>
     *
     * <p>Only mentions what is actually on, so an ordinary player sees nothing at all.</p>
     */
    private static void remindOfPersistedSwitches(ServerPlayer player) {
        PlayerState state = StandardsAttachments.of(player);
        boolean vanished = Vanish.isVanished(player);

        // Order is by how surprising the state is to be in without knowing.
        java.util.List<String> states = new java.util.ArrayList<>();
        java.util.List<String> commands = new java.util.ArrayList<>();
        if (vanished) {
            states.add(Lang.get("term.state.vanished"));
            commands.add("/vanish off");
        }
        if (state.god()) {
            states.add(Lang.get("term.state.god"));
            commands.add("/god off");
        }
        if (state.fly()) {
            states.add(Lang.get("term.state.fly"));
            commands.add("/fly off");
        }
        if (states.isEmpty()) {
            return;
        }

        // Vanish takes damage away too, which reads exactly like being stuck in god mode. Say so.
        boolean hidden = vanished && StandardsConfig.VANISH_INVULNERABLE.get();
        Feedback.chat(player, Lang.fmt(hidden ? "msg.toggle.still_on_hidden" : "msg.toggle.still_on",
                "what", joinStates(states),
                "commands", String.join(", ", commands)));
    }

    /** "a", "a and b", "a, b and c" — so the reminder reads as a sentence, not a list. */
    static String joinStates(java.util.List<String> parts) {
        int last = parts.size() - 1;
        if (last == 0) {
            return parts.get(0);
        }
        return String.join(", ", parts.subList(0, last))
                + " " + Lang.get("term.list.and") + " " + parts.get(last);
    }

        @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Teleports.forget(event.getEntity().getUUID());
        com.sablednah.standards.api.combat.Combat.forget(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer leaving) {
            // Where they stood, for /tpoffline. Written once, on the way out.
            StandardsData.get(leaving.level().getServer()).rememberLogout(leaving);
        }
        // Their open requests go with them. Leaving them would let someone accept a request from
        // a player who logged off ten minutes ago and teleport to wherever they happened to be.
        TeleportRequests.closeAllInvolving(event.getEntity().getUUID());
        com.sablednah.standards.neoforge.commands.MessageCommands.forget(
                event.getEntity().getUUID());
        Afk.forget(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) {
            Vanish.onLogout(player);
        }
    }

    /**
     * Re-apply the switches <em>before</em> the client is told anything, on death.
     *
     * <p>{@code PlayerList.respawn} runs in this order:</p>
     *
     * <pre>
     *   restoreFrom(...)                  // PlayerEvent.Clone fires at the end of this
     *   send(ClientboundRespawnPacket)    // the client draws whatever it is given here
     *   firePlayerRespawnEvent(...)       // PlayerRespawnEvent — too late
     * </pre>
     *
     * <p>So anything repaired on {@code PlayerRespawnEvent} is repaired after the client has
     * already been sent the wrong values. LegendQuest hit the visible version of this — a health
     * bar showing ten hearts for a tick before snapping to twenty-eight — and passed the finding
     * on. Ours is less visible and worse: there is a window in which {@code invulnerable} is false
     * for a {@code /god} player and {@code mayfly} is false for a flying one, so respawning into
     * lava can cost a hit and a flying player can drop.</p>
     *
     * <p><b>Split rather than moved.</b> {@code applySwitches} ends with
     * {@code onUpdateAbilities()}, which sends a packet, and at Clone time the player is not in a
     * level yet. So the state is written here and the packet is left to the respawn event below,
     * which stays as an idempotent safety net for respawn paths that never clone.</p>
     */
    @SubscribeEvent
    static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return; // returning from the End keeps everything; nothing to repair
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            applySwitches(player, false);
        }
    }

    @SubscribeEvent
    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applySwitches(player);
        }
    }

    @SubscribeEvent
    static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applySwitches(player);
        }
    }

    /**
     * A game-mode change rebuilds the ability flags wholesale, so the switches have to be put
     * back afterwards — and after, not during: the event fires before the change is applied, so
     * writing abilities here would simply be overwritten a moment later.
     */
    @SubscribeEvent
    static void onGameModeChange(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        GameType next = event.getNewGameMode();
        player.level().getServer().execute(() -> {
            if (player.isRemoved()) return;
            // Creative and spectator fly on their own terms; re-asserting ours would fight the
            // game mode rather than serve the player.
            if (next != GameType.CREATIVE && next != GameType.SPECTATOR) {
                applySwitches(player);
            }
        });
    }

    /** Our flight grant, held as an attribute modifier so it can be removed without collateral. */
    private static final Identifier FLIGHT_MODIFIER =
            Identifier.fromNamespaceAndPath(Standards.MODID, "fly_command");

    /** Our slice of movement speed, so /speed composes with potions and other mods' modifiers. */
    private static final Identifier WALK_SPEED_MODIFIER =
            Identifier.fromNamespaceAndPath(Standards.MODID, "walk_speed");

    /**
     * Put the player's saved switches back into effect.
     *
     * <h2>Why flight is an attribute and not a flag</h2>
     *
     * <p>The obvious implementation is {@code abilities.mayfly = true}, and NeoForge has
     * deprecated exactly that: it is a single boolean that any number of mods want to own, so
     * whoever writes {@code false} last takes flight away from everyone else's feature. The
     * replacement is {@code NeoForgeMod.CREATIVE_FLIGHT}, a boolean attribute where each grant is
     * a modifier with its own id — ours goes on and comes off without touching anybody else's.</p>
     *
     * <p><b>But the attribute alone is not enough here</b>, and this is the part worth writing
     * down: {@code ClientboundPlayerAbilitiesPacket} is built from {@code abilities.mayfly}
     * directly, so a <em>vanilla</em> client is never told about the attribute. The server would
     * happily accept it flying while its own client refuses to leave the ground — the mod's
     * central promise broken in the quietest possible way. So the attribute stays the source of
     * truth and {@code mayfly} is written as a derived cache of it, purely so the packet carries
     * the right answer.</p>
     */
    public static void applySwitches(ServerPlayer player) {
        applySwitches(player, true);
    }

    /**
     * @param sync whether to push the result to the client. False only from
     *             {@link #onClone}, where the player has no level yet and the respawn packet
     *             that follows carries the values anyway.
     */
    @SuppressWarnings("deprecation") // mayfly: deliberately mirrored, see the class notes above
    public static void applySwitches(ServerPlayer player, boolean sync) {
        PlayerState state = StandardsAttachments.of(player);
        boolean creativeish = player.isCreative() || player.isSpectator();

        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight != null) {
            flight.removeModifier(FLIGHT_MODIFIER);
            if (state.fly()) {
                // Transient: our copy of the truth is the attachment, re-applied on every login,
                // respawn and dimension change. A saved modifier would just be a second one to
                // keep in sync.
                flight.addTransientModifier(new AttributeModifier(
                        FLIGHT_MODIFIER, 1.0D, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        var abilities = player.getAbilities();
        boolean mayFly = creativeish
                || (flight != null && flight.getValue() > 0.0D)
                || abilities.instabuild;
        abilities.mayfly = mayFly;
        if (!mayFly) {
            // Otherwise /fly off leaves them airborne until they happen to touch a block.
            abilities.flying = false;
        }

        // WALKING SPEED IS AN ATTRIBUTE, mirrored to the ability — decision 3 all over again.
        //
        // abilities.walkingSpeed is what the client is told, and it drives the FOV stretch and
        // the client's own movement prediction. It is NOT what the server moves the player by:
        // that is minecraft:movement_speed, and the server validates incoming positions against
        // it. Set only the ability and you get the exact symptom reported — "the FOV changed but
        // it felt the same" — because the client is showing a speed the server will not honour.
        //
        // So the attribute is the whole of the truth here, and the ability is deliberately left
        // at vanilla's 0.1 — see the note further down, which is the other half of this fix.
        AttributeInstance walking = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (walking != null) {
            walking.removeModifier(WALK_SPEED_MODIFIER);
            if (state.walkSpeed() != 1.0F) {
                walking.addTransientModifier(new AttributeModifier(
                        WALK_SPEED_MODIFIER, state.walkSpeed() - 1.0D,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }

        // WALKING SPEED IS NEVER WRITTEN HERE, and that is the fix rather than an omission.
        //
        // Player.readAdditionalSaveData does, at LOGIN ONLY:
        //     getAttribute(MOVEMENT_SPEED).setBaseValue(abilities.getWalkingSpeed())
        //
        // so the ability seeds the attribute's BASE, once, and the client's FOV is the ratio
        //     getAttributeValue(MOVEMENT_SPEED) / abilities.getWalkingSpeed()
        // which is precisely "how much faster than your own baseline are you". Leaving the
        // ability at vanilla's 0.1 therefore gets the speed-potion behaviour for free: the
        // modifier above makes the player genuinely faster AND widens their view, with no packet
        // of our own.
        //
        // Writing it breaks both halves. Set it at runtime and the attribute base does not follow
        // until the next login, so the player sees a changed FOV and moves at the old speed —
        // the reported symptom. Set it alongside the modifier and the ratio becomes 1, so a
        // genuinely faster player gets no visual cue at all. And worst, the value persists in the
        // abilities NBT, so at the next login it seeds the base and our modifier multiplies it
        // AGAIN: /speed walk 2 becomes 4x, then 8x.
        //
        // Not written here at all. Normalising a stale value is a one-time migration and belongs
        // at login (see healStaleWalkSpeed) — doing it on every respawn, dimension change and
        // game-mode change would stomp any other mod that legitimately sets a walking baseline,
        // which is precisely the complaint we would raise if somebody did it to us.

        // Flying is genuinely the other way round: there is no flight-speed attribute, so
        // abilities.flyingSpeed IS the authority. Which is why /speed fly worked all along.
        abilities.setFlyingSpeed(0.05F * state.flySpeed());

        if (state.god()) {
            abilities.invulnerable = true;
        } else if (!creativeish) {
            abilities.invulnerable = false;
        }
        if (sync) {
            player.onUpdateAbilities();
        }
    }

    /**
     * Mobs lose interest in a vanished player.
     *
     * <p>The gap a consumer found rather than a test: a storyteller mod asked whether vanish
     * covered mob targeting before claiming it did, and it did not. Everything else was in place —
     * hidden from players, not pushable, still solid and still subject to gravity — and a zombie
     * chasing an invisible man across the build was the one thing left that gave the game away.</p>
     *
     * <p>An event rather than a mixin, which matters: {@code CLAUDE.md} treats every mixin as a
     * version-fragile surface to be justified, and NeoForge fires this one precisely so nobody has
     * to inject into targeting goals.</p>
     *
     * <p>It only clears the target. It does not stop a mob already swinging, and it cannot un-anger
     * something that was hunting them before they vanished — that is the {@code /vanish} equivalent
     * of walking away from a fight, and pretending otherwise would be a claim this cannot keep.</p>
     */
    @SubscribeEvent
    static void onVanishedTargeted(
            net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (StandardsConfig.VANISH_TARGETED.get()) {
            return; // the owner wants mobs to keep hunting them
        }
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer target
                && Vanish.isVanished(target)) {
            event.setCanceled(true);
        }
    }

    /**
     * A vanished player walks past items rather than hoovering them up.
     *
     * <p>Reported from a live test: an arrow passed through a vanished player, stuck in the wall
     * behind them, and was then silently collected. An item disappearing off the floor with
     * nobody standing there is as much of a give-away as being seen — and unlike the chest
     * animation, which stays visible on purpose, this is not an act the player chose.</p>
     *
     * <p>⚠ This covers DROPPED items only. An arrow that was shot is an {@code AbstractArrow}, not an
     * {@code ItemEntity}, and fires no pickup event at all, so the very case reported above went
     * on happening until {@code AbstractArrowVanishMixin}. Tridents are the same.</p>
     */
    @SubscribeEvent
    static void onVanishedPickup(
            net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre event) {
        if (StandardsConfig.VANISH_PICKUP.get()) {
            return; // the owner wants vanish to still tidy up
        }
        if (event.getPlayer() instanceof ServerPlayer player && Vanish.isVanished(player)) {
            event.setCanPickup(net.minecraft.util.TriState.FALSE);
        }
    }

    // --- god mode ---

    /**
     * {@code abilities.invulnerable} covers most damage but not all of it — starvation, the void
     * and {@code /kill} route around it — so god mode also vetoes the damage event outright.
     * High priority so it settles before anything that reacts to damage having landed.
     */
    /** Both ends of the shot, so a safe zone stops arrows into it as well as out of it. */
    private static boolean whereFightingIsAllowed(ServerPlayer attacker, ServerPlayer victim) {
        return (!(attacker.level() instanceof ServerLevel from)
                        || com.sablednah.standards.api.groups.Claims.pvpAllowed(
                                from, attacker.blockPosition()))
                && (!(victim.level() instanceof ServerLevel to)
                        || com.sablednah.standards.api.groups.Claims.pvpAllowed(
                                to, victim.blockPosition()));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (StandardsAttachments.of(player).god()) {
            event.setCanceled(true);
            return;
        }
        // Invisible is not the same as untouchable, and the gap is exploitable: an entity that is
        // hidden still has a hitbox, so someone who knows roughly where staff are standing can
        // find them with arrows. Found by hitting a vanished player on purpose, aiming from the
        // other screen.
        if (StandardsConfig.VANISH_INVULNERABLE.get() && Vanish.isVanished(player)) {
            event.setCanceled(true);
            return;
        }
        // Who may hurt whom, asked once for the whole server rather than by each mod that has an
        // opinion. Before the combat tag: a blow that was never allowed did not start a fight.
        var attacker = com.sablednah.standards.api.combat.Combat.playerBehind(event.getSource());
        if (attacker.isPresent()) {
            var refusal = com.sablednah.standards.api.combat.Harm.forbidden(attacker.get(), player);
            // And the place, which is a different question from the pair. Both ends are checked:
            // a safe zone has to stop somebody being shot INTO it as well as out of it, or the
            // safety is one arrow's flight from useless.
            if (refusal.isEmpty() && !whereFightingIsAllowed(attacker.get(), player)) {
                refusal = java.util.Optional.of(
                        Feedback.colored(Lang.get("msg.combat.no_pvp_here")));
            }
            if (refusal.isPresent()) {
                event.setCanceled(true);
                // On the action bar, to the attacker. They are mid-swing and not reading chat, and
                // a swing that silently does nothing reads as lag — so they try again, harder.
                Feedback.actionBar(attacker.get(), refusal.get());
                return;
            }
        }
    }

    /**
     * What a hit that actually lands does: cancel a warmup, start a fight.
     *
     * <p>⚠ <b>LOWEST, and cancelled events are not delivered</b> — so this runs after every other
     * mod has had its say. It used to sit at the end of the HIGHEST handler above, which meant a
     * hit another mod went on to cancel (ZombieMod's {@code /zm observe}, at normal priority) had
     * already cancelled a warmup and tagged a fight. A hit that never landed must not put anybody
     * in a fight; the HIGHEST handler keeps only the refusals, which must come first.</p>
     *
     * <p>Every entity, not just players: hitting a mob tags the attacker. That used to be a
     * separate normal-priority handler with the same cancelled-later flaw.</p>
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onDamageLanding(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Teleports.onDamaged(player, event.getSource());
        }
        Combatants.onDamage(event.getEntity(), event.getSource());
    }

    /**
     * A muted player's chat does not reach anyone.
     *
     * <p>Cancelled rather than silently swallowed: they are told how long is left and why, every
     * time they try. A mute that gives no feedback just reads as broken chat, and the player
     * spends the next ten minutes asking staff why nobody can hear them — in a channel that also
     * does not work.</p>
     */
    @SubscribeEvent
    static void onChat(net.neoforged.neoforge.event.ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        Afk.onActivity(player);
        var server = player.level().getServer();
        if (server == null) return;
        // Decoration happens after the mute check below, so a muted player's message is stopped
        // rather than formatted and then thrown away.
        Mutes.get(server).active(player.getUUID()).ifPresent(mute -> {
            event.setCanceled(true);
            long left = mute.remaining(System.currentTimeMillis());
            Feedback.chat(player, mute.permanent()
                    ? Lang.fmt("msg.mod.mute_blocked_perm", "reason", mute.reason())
                    : Lang.fmt("msg.mod.mute_blocked",
                            "duration", com.sablednah.standards.core.Duration.describe(left),
                            "reason", mute.reason()));
        });
        if (event.isCanceled()) return;

        // Cancel and broadcast, rather than setMessage. ServerChatEvent.setMessage replaces the
        // message *body* only — vanilla still wraps whatever it is given in its own "<name> %s"
        // chat type, so handing it a finished "Lord Steve the saintly: hello" line produces
        // "<Steve> Lord Steve the saintly: hello" and the name appears twice. There is no
        // set-the-whole-line on the event, so the formatted path has to take over delivery.
        //
        // Reported from the LegendQuest side, against a genuinely unmodded client — and invisible
        // here until then, because with no decorator registered format() returns empty and this
        // line never runs. The first real decorator was the first execution of this code path.
        // Offer the message to any registered channel before it goes to the server at large.
        // Deliberately AFTER the mute gate and the AFK note above: a channel that could bypass
        // those would make a mute a lie, which is the entire reason this seam exists rather than
        // channel mods cancelling the event themselves. See ChatRouter.
        //
        // Screened before routing, and for the same reason the mute gate is: a party channel is
        // still somebody talking, and a filter a channel can step around is a suggestion.
        String raw = event.getRawText();
        com.sablednah.standards.api.chat.Screening screening = Chat.screen(player, raw,
                com.sablednah.standards.api.chat.MessageFilter.CHAT);
        if (screening.blocked()) {
            event.setCanceled(true);
            screening.reason().ifPresent(player::sendSystemMessage);
            return;
        }
        if (screening.shadowed()) {
            // The sender's own line, rendered exactly as everyone else would have seen it; nobody
            // else gets it. Not routed — see Screening.shadow — and logged so a moderator can see
            // what was held back.
            event.setCanceled(true);
            Component line = ChatFormatter.format(player, raw).orElseGet(() -> plainLine(player, raw));
            player.sendSystemMessage(line);
            Standards.LOGGER.info("[chat] (shadowed) {}: {}", player.getName().getString(), raw);
            return;
        }
        // A router renders the line itself and has no per-viewer hook, so it gets the censored
        // form — the sender included. Only Standards' own delivery below can do better.
        java.util.Optional<String> claimed = Chat.route(player, screening.text(raw));
        if (claimed.isPresent()) {
            event.setCanceled(true);
            Standards.LOGGER.debug("chat claimed by router '{}'", claimed.get());
            return;
        }

        // /ignore has to filter public chat too, not just /msg — and ServerChatEvent is
        // all-or-nothing, with no way to drop a single recipient. So the only way to hide a line
        // from one person is to take delivery over for everybody.
        //
        // Which is why it is asked rather than assumed: the cost of taking over is that the line
        // becomes a system message, losing signed chat and hover cards for every viewer, and it
        // would be wrong to charge that to a whole server for a feature nobody is using. Checked
        // per message because it is a cheap scan of who is online, and it is false almost always.
        //
        // Found when the self-test's leaked decorators were removed: until then EVERY line was
        // decorated, so /ignore silently worked on public chat for the wrong reason, and fixing
        // the leak exposed that it had never worked on its own.
        boolean hiddenFromSomeone = anyoneIgnoring(server, player);

        java.util.Optional<Component> formatted = ChatFormatter.format(player, raw);
        if (formatted.isEmpty() && !hiddenFromSomeone) {
            // Nothing to add and nobody to hide it from: leave vanilla alone — unless a filter
            // censored the line and has not already arranged vanilla's delivery of that (through
            // the client's filter mask). Then the body is rewritten for everyone, which keeps the
            // line vanilla chat and costs only the per-viewer copy.
            if (screening.censored() && !screening.isVanillaHandled()) {
                event.setMessage(Component.literal(screening.text(raw)));
            }
            return;
        }
        event.setCanceled(true);
        Component original = formatted.orElseGet(() -> plainLine(player, raw));
        if (!screening.censored()) {
            deliver(server, player, viewer -> original, original);
            return;
        }
        // Censored: two renderings, and each viewer gets the one the filter says is theirs. The
        // console gets the original, because the log is where a moderator goes afterwards.
        String censoredText = screening.text(raw);
        Component censored = ChatFormatter.format(player, censoredText)
                .orElseGet(() -> plainLine(player, censoredText));
        deliver(server, player,
                viewer -> screening.textFor(viewer, raw).equals(raw) ? original : censored,
                original);
    }

    /** The undecorated line, used when the only reason to take delivery over was a filter or an ignore. */
    private static Component plainLine(ServerPlayer player, String text) {
        return Feedback.colored(Lang.fmt("msg.chat.plain",
                // The nickname, not the real name: this is the same chat line, reached when the
                // only reason to take delivery over was somebody's ignore list.
                "player", ChatFormatter.displayName(player),
                "message", Feedback.stripCodes(text)));
    }

    /** Whether anybody online has this player on their ignore list. */
    private static boolean anyoneIgnoring(MinecraftServer server, ServerPlayer speaker) {
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (StandardsAttachments.of(viewer).ignores(speaker.getUUID())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Publish the built-in groups once the server exists.
     *
     * <p>Not at {@code FMLCommonSetupEvent} like the economy: the store lives in the overworld's
     * saved data, so there is no server to hand the provider until one has started. Removed again
     * on stop, or a single-player world opened twice would try to register a second provider for
     * the same kind and be refused — correctly, but confusingly.</p>
     */
    @SubscribeEvent
    static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        if (StandardsConfig.ENABLE_GROUPS.get()) {
            StandardsGroupProvider.install(event.getServer());
        }
        if (StandardsConfig.PUBLISH_PERMISSION_ROLES.get()) {
            com.sablednah.standards.neoforge.permissions.PermissionRoles.install(event.getServer());
        }
        // After the provider, so a kind listed in config already has one to resolve against —
        // though the decorator copes either way, since a mod may register a kind later still.
        GroupTags.install();

        // Say out loud what came off disk, so a save migration that went wrong is visible on the
        // first boot rather than the first player to notice their home is gone.
        Standards.LOGGER.info("Standards: loaded {}.",
                StandardsData.get(event.getServer()).summary());
        announcePermissions(event.getServer());
        com.sablednah.standards.neoforge.permissions.Promotions.announce(event.getServer());
    }

    /**
     * Put a brand new player into the configured starting group.
     *
     * <p>Only if they are in <em>no</em> group at all — somebody an admin has already ranked must
     * not be quietly demoted back to guest on their next login, which is what an unconditional
     * add would do the moment a promotion moved them out.</p>
     */
    private static void placeInStartingGroup(ServerPlayer player) {
        String group = StandardsConfig.STARTING_GROUP.get();
        if (group.isBlank()
                || !com.sablednah.standards.neoforge.permissions.StandardsPermissionHandler
                        .isActive()) {
            return;
        }
        var store = com.sablednah.standards.neoforge.permissions.PermissionStore
                .get(player.level().getServer());
        if (store.group(group).isEmpty() || !store.groupsOf(player.getUUID()).isEmpty()) {
            return;
        }
        if (store.addToGroup(player.getUUID(), group)) {
            Standards.LOGGER.info("Placed new player {} in the starting group {}",
                    player.getName().getString(), group);
        }
    }

    /**
     * Say who is answering permission questions, and what our store holds if it is us.
     *
     * <p>Two failures this exists for, both paid for already. An unhealthy LuckPerms answers
     * <em>false</em> to everything and every gated command silently vanishes from the tree, which
     * a player experiences as "Unknown or incomplete command" and an admin experiences as a broken
     * mod — an hour went into that before the LP error at the top of the boot log was spotted.
     * Naming the active handler on every start puts the first question where it will be read.</p>
     *
     * <p>And the count, because <b>a write is not a success until something reads it back</b>: an
     * empty store is indistinguishable from a server nobody has configured, and that ambiguity is
     * what let a migration bug survive a whole day of testing next door.</p>
     */
    private static void announcePermissions(net.minecraft.server.MinecraftServer server) {
        if (com.sablednah.standards.neoforge.permissions.StandardsPermissionHandler.isActive()) {
            Standards.LOGGER.info("Permissions: Standards' own handler is active, holding {}",
                    com.sablednah.standards.neoforge.permissions.PermissionStore.get(server)
                            .summary());
            return;
        }
        var active = net.neoforged.neoforge.server.permission.PermissionAPI
                .getActivePermissionHandler();
        Standards.LOGGER.info("Permissions: answered by {} — /rank is not registered."
                + " Set permissionHandler = \"standards:permissions\" in neoforge-server.toml"
                + " to use Standards' own groups instead.", active);
    }

    /**
     * Fire a bound power tool on right-click.
     *
     * <p><b>Main hand only.</b> Vanilla raises this for the off-hand too, so without the check a
     * bound tool runs its command twice per click — which for {@code /jump} means going twice as
     * far as you meant to, and for anything with a cost means paying it twice.</p>
     *
     * <p>Cancelled when it fires, or right-clicking a bound block would also place it. A staff
     * member flying around a build with a bound stick is exactly who would notice.</p>
     */
    @SubscribeEvent
    static void onPowerToolUse(
            net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        firePowerTool(event, event.getEntity(), event.getHand());
    }

    @SubscribeEvent
    static void onPowerToolUseOnBlock(
            net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        firePowerTool(event, event.getEntity(), event.getHand());
    }

    private static void firePowerTool(net.neoforged.bus.api.Event event,
            net.minecraft.world.entity.player.Player who,
            net.minecraft.world.InteractionHand hand) {
        if (!StandardsConfig.ENABLE_POWERTOOL.get()
                || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(who instanceof ServerPlayer player)) {
            return;
        }
        if (com.sablednah.standards.neoforge.commands.PowerToolCommand.use(player)
                && event instanceof net.neoforged.bus.api.ICancellableEvent cancellable) {
            cancellable.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onServerStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        StandardsGroupProvider.uninstall();
        com.sablednah.standards.neoforge.permissions.PermissionRoles.uninstall();
    }

    /**
     * Hand the Chat API the two questions it cannot answer itself.
     *
     * <p>Functions rather than direct calls, because {@code Mutes} and {@code Afk} live here in
     * {@code neoforge} and the API must not depend on the implementation it is a seam for. Same
     * arrangement as {@code VanishGate}, installed at setup for the same reason.</p>
     */
    public static void installChatGates() {
        Chat.installGates(StandardsEvents::muteReason, Afk::onActivity);
    }

    /** The mute check, worded for the player — shared by chat, {@code /msg}, {@code /me}. */
    private static java.util.Optional<Component> muteReason(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return java.util.Optional.empty();
        }
        return Mutes.get(server).active(player.getUUID()).map(mute -> {
            long left = mute.remaining(System.currentTimeMillis());
            return Feedback.colored(mute.permanent()
                    ? Lang.fmt("msg.mod.mute_blocked_perm", "reason", mute.reason())
                    : Lang.fmt("msg.mod.mute_blocked",
                            "duration", com.sablednah.standards.core.Duration.describe(left),
                            "reason", mute.reason()));
        });
    }

    /**
     * Send a formatted chat line ourselves, now that vanilla is not going to.
     *
     * <p>Taking over delivery means taking over what delivery did for us: {@code /ignore} was
     * vanilla's job a moment ago and is ours now, and the line still has to reach the console or
     * chat vanishes from the server log entirely.</p>
     */
    /**
     * Send a chat line to everyone who has not ignored its sender, and to the console.
     *
     * @param lineFor what each viewer sees — one line for all, or per viewer when a filter censored
     * @param console what the log keeps, which is always the original
     */
    private static void deliver(MinecraftServer server, ServerPlayer from,
            java.util.function.Function<ServerPlayer, Component> lineFor, Component console) {
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            if (StandardsAttachments.of(viewer).ignores(from.getUUID())) {
                continue;
            }
            viewer.sendSystemMessage(lineFor.apply(viewer));
        }
        server.sendSystemMessage(console);
    }

/**
     * Projectiles pass straight through a vanished player.
     *
     * <p>Cancelling the damage alone was not enough, and the half-fix was <em>worse</em> than
     * doing nothing: the arrow still collided, so it visibly bounced off empty air and rebounded
     * onto the shooter. An arrow deflecting off nothing does not hint that someone is there, it
     * marks the spot exactly. Found by shooting at a vanished player from close range.</p>
     *
     * <p>Note where this sits relative to the line vanish draws elsewhere (see {@link Vanish}):
     * the world's <em>reactions</em> stay visible — chests open, doors swing, footsteps sound —
     * because those are a trail worth leaving. A deflecting arrow is not a reaction to something
     * the hidden player did; it is the player's own body giving its position away, which is the
     * thing vanish exists to prevent.</p>
     */
    @SubscribeEvent
    static void onProjectileImpact(
            net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!StandardsConfig.VANISH_INVULNERABLE.get()) return;
        if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof ServerPlayer target
                && Vanish.isVanished(target)) {
            event.setCanceled(true);
        }
    }

    // --- /back on death ---

    /**
     * Record where a player died so {@code /back} can return them to it. Gated on a permission
     * that is not granted by default: on a server where death is meant to cost something, handing
     * the way back to the corpse to everyone silently removes the cost.
     */
    @SubscribeEvent
    static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        // A corpse is not in combat, and a respawning player who cannot get home is being
        // punished for having already lost.
        if (StandardsConfig.COMBAT_CLEAR_ON_DEATH.get()) {
            com.sablednah.standards.api.combat.Combat.clear(player);
        }
        PlayerState state = StandardsAttachments.of(player);
        if (!StandardsConfig.BACK_ON_DEATH.get()
                || !StandardsPermissions.hasOr(player, StandardsPermissions.BACK_ON_DEATH,
                        StandardsConfig.BACK_ON_DEATH_ACCESS::get)) {
            // Remember THAT they died even though we will not record WHERE, so /back can explain
            // itself rather than silently sending them to their last warp. See deathNotRecorded.
            state.setDeathNotRecorded(true);
            return;
        }
        state.pushBack(Waypoint.of(player), true);
    }

    private StandardsEvents() {}
}
