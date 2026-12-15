package com.sablednah.standards.neoforge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.sablednah.standards.Standards;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Every string Standards ever shows a player, keyed and owner-editable.
 *
 * <p>Not vanilla translatable components, and the reason matters: a vanilla client does not carry
 * our lang file, so a {@code Component.translatable} would show it the raw key. Standards is
 * server-authoritative and its whole promise is that unmodified clients get the full experience,
 * so the <em>server</em> resolves text itself from {@code config/standards/messages.yml}.</p>
 *
 * <p>Owners edit that file for translation, for tone, or for terminology: a server whose currency
 * is "credits" sets {@code term.currency} once and every message follows. Templates use
 * <code>{placeholder}</code> for runtime values and may reference terms as
 * <code>{term.home}</code>; {@code &} colour codes work everywhere. The file is written with the
 * complete catalogue on first run, and missing keys fall back to the baked defaults — so an
 * upgrade that adds messages never breaks a customised file, and trimming the file down to just
 * your changes is fine.</p>
 */
public final class Lang {

    /** Baked defaults: the complete catalogue. Registration order is file order. */
    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();
    private static Map<String, String> active = new LinkedHashMap<>();

    static String def(String key, String template) {
        DEFAULTS.put(key, template);
        return key;
    }

    // --- term.* : the nouns a server re-skins ---
    static {
        // The colour of a parenthetical aside — coordinates, timestamps, counts. &8 sits at
        // #555555, which on a transparent black chat background is close to unreadable, and an
        // aside you cannot read is not an aside, it is noise. This is deliberately between &8 and
        // &7 rather than equal to either: dimmer than the body so the hierarchy survives, light
        // enough to actually read. One key, so an owner who disagrees changes it once.
        def("term.dim", "&#8A8A8A");
        def("term.prefix", "&7[&bStandards&7]&r");
        def("term.home", "home");
        def("term.homes", "homes");
        def("term.warp", "warp");
        def("term.warps", "warps");
        def("term.spawn", "spawn");
        def("term.balance", "balance");
        // What the built-in permission handler calls one of its groups. A server
        // that says "rank", "role" or "grade" changes it once and /rank follows.
        def("term.rank", "rank");
        def("term.ranks", "ranks");
    }

    // --- msg.common.* : the things every command needs to say ---
    static {
        def("msg.common.players_only", "&cOnly a player can run that.");
        def("msg.common.no_permission", "&cYou do not have permission to do that.");
        def("msg.common.player_not_found", "&cNo player called &f{name}&c.");
        def("msg.common.player_offline", "&c{name} is not online.");
        def("msg.common.unknown_world", "&cThat {what} is in a world this server no longer has ({dim}).");
        def("msg.common.disabled", "&cThat command is switched off on this server.");
        def("msg.common.for_other", " &7(for {player})");
    }

    // --- msg.toggle.* : /fly, /god and every other switch ---
    static {
        def("msg.toggle.self", "{term.prefix} &f{what}&7 is now {state}&7.");
        def("msg.toggle.other", "{term.prefix} &f{what}&7 for &f{player}&7 is now {state}&7.");
        def("msg.toggle.notified", "{term.prefix} &f{what}&7 was turned {state}&7 for you by &f{by}&7.");
        def("msg.toggle.on", "&aon");
        def("msg.toggle.off", "&coff");
        def("msg.toggle.already", "{term.prefix} &f{what}&7 was already {state}&7.");
        def("msg.toggle.many", "{term.prefix} &f{what}&7 {state} for &f{count}&7 players.");
        def("msg.toggle.flipped", "&eflipped");
        def("msg.toggle.fly", "Flight");
        def("msg.toggle.god", "God mode");
        def("msg.toggle.vanish", "Vanish");
        def("msg.actions.header", "{term.prefix} &7What you can do:");
        def("msg.actions.home", "Home");
        def("msg.actions.warp", "Warps");
        def("msg.actions.spawn", "Spawn");
        def("msg.actions.back", "Back");
        def("msg.actions.button_on", "&a[{name}{hint}]");
        def("msg.actions.button_off", "&7[&f{name}{hint}&7]");
        def("msg.actions.none", "&7Nothing to offer you here. {term.dim}(no actions you have permission for)");
        // ⚠ These five exist because a WITHHELD button is indistinguishable from a broken one.
        // Four of Factions' five buttons and all five of StoryTeller's were correctly hidden — the
        // player was in no faction and was not a storyteller — and the report that came back was
        // "the panel button draws the chat map" and "still no storytellers". It cost most of a day
        // of log archaeology to establish that nothing was wrong. `/actions all` answers it in one
        // line, so the next such report is a question the player can answer themselves.
        def("msg.actions.all_header", "{term.prefix} &7Every registered action:");
        def("msg.actions.all_row", "&8 {id} &7p{priority} {state}{extra}");
        def("msg.actions.all_offered", "&aoffered");
        def("msg.actions.all_withheld", "&cwithheld &8(its own mod says no)");
        def("msg.actions.all_none", "&7No mod has registered an action.");
        def("msg.vanish.still_held", "&e...but something else is still hiding you: &f{holders}&e. {term.dim}(you are not visible yet — whatever placed that hold has to drop it)");
        // Persisted switches are invisible by definition — say so on login, or
        // staff spend a week wondering why the server feels quiet.
        def("msg.toggle.still_on", "{term.prefix} &eYou are {what}&7. {term.dim}({commands})");
        // Vanish quietly implies invulnerability, which reads as being stuck in god
        // mode — say so rather than leaving them to work it out.
        def("msg.toggle.still_on_hidden", "{term.prefix} &eYou are {what} &7— hidden and unhittable. {term.dim}({commands})");
    }

    // --- msg.tp.* : teleporting ---
    static {
        def("msg.tp.unsafe", "&cNowhere safe to land there.");
        def("msg.tp.no_world", "&cThat place is in a world this server no longer has.");
        def("msg.tp.warmup", "{term.prefix} &7Hold still for &f{sec}s&7...");
        def("msg.tp.warmup_tick", "&7Teleporting in &f{sec}&7...");
        def("msg.tp.warmup_moved", "&cTeleport cancelled — you moved.");
        def("msg.tp.warmup_damaged", "&cTeleport cancelled — you took damage.");
        def("msg.tp.cooldown", "&cYou must wait &f{sec}s&c before teleporting again.");
        def("msg.tp.done", "{term.prefix} &7Teleported.");
        def("msg.tp.top", "{term.prefix} &7Up you go — &f{y}&7 blocks above where you were.");
        def("msg.tp.to_player", "{term.prefix} &7Off to &f{player}&7.");
        def("msg.tp.to_pos", "{term.prefix} &7Off to &f{where}&7.");
        def("msg.tp.moved", "{term.prefix} &7Moved &f{player}&7 to &f{to}&7.");
        def("msg.tp.summoned", "{term.prefix} &7Summoned by &f{by}&7.");
        def("msg.tp.summoned_count", "{term.prefix} &7Summoned &f{count}&7 player(s).");
        def("msg.butcher.done", "{term.prefix} &7Cleared &f{count}&7 mob(s) within &f{radius}&7 blocks.");
        def("msg.butcher.none", "{term.prefix} &7Nothing to clear within &f{radius}&7 blocks.");
        // Vanilla's own shape, used only when we must take delivery over without decorating —
        // see StandardsEvents.onChat. Matches chat.type.text so nobody notices the handover.
        def("msg.chat.group_tag", "&b[{tag}]&r");
        def("msg.chat.plain", "<{player}> {message}");
        def("msg.chat.emote", "&o* {player} {action}");
        def("msg.chat.emote_vanished", "{term.prefix} &7Narrating at a room that cannot see you rather gives the game away.");
        def("msg.admin.testchat", "{term.prefix} &7Chat pipeline: &f{result}&7.");
        def("msg.admin.testchat_through", "&adelivered");
        def("msg.admin.testchat_stopped", "&cstopped &7(muted, or claimed by a channel)");
        def("msg.group.none", "{term.prefix} &7You are not in a {term.group}. &8(/group create <name>)");
        def("msg.group.none_on_server", "{term.prefix} &7No {term.groups} on this server yet.");
        def("msg.group.created", "{term.prefix} &7Founded &f{name}&7. &8(/group invite <player>)");
        def("msg.group.name_taken", "&cSomething is already called &f{name}&c.");
        def("msg.group.already_in_one", "&cYou are already in a {term.group} — leave it first.");
        def("msg.group.they_are_in_one", "&c{player} is already in a {term.group}.");
        def("msg.group.unknown", "&cNo {term.group} called &f{name}&c.");
        def("msg.group.not_owner", "&cOnly the owner can do that.");
        def("msg.group.invited", "{term.prefix} &7Invited &f{player}&7 to &f{name}&7.");
        def("msg.group.invite_received", "{term.prefix} &f{player}&7 invited you to &f{name}&7. &8(/group accept {name})");
        def("msg.group.invites_waiting", "{term.prefix} &7Waiting for an answer: &f{list}&7.");
        def("msg.group.no_invite", "&cYou have no invite to &f{name}&c.");
        def("msg.group.joined", "{term.prefix} &7You joined &f{name}&7.");
        def("msg.group.server_founded", "{term.prefix} &7First one here, so &f{name}&7 is yours. Everyone who joins after you will be put in it.");
        def("msg.group.server_joined", "{term.prefix} &7You've been put in &f{name}&7 with everyone else. &8(/group leave if you'd rather not be)");
        def("msg.group.denied", "{term.prefix} &7Turned down &f{name}&7.");
        def("msg.group.member_joined", "{term.prefix} &f{player}&7 joined the {term.group}.");
        def("msg.group.member_left", "{term.prefix} &f{player}&7 left the {term.group}.");
        def("msg.group.you_left", "{term.prefix} &7You left &f{name}&7.");
        def("msg.group.disbanded", "{term.prefix} &7&f{name}&7 has been disbanded by its owner.");
        def("msg.group.you_disbanded", "{term.prefix} &7Disbanded &f{name}&7.");
        def("msg.group.not_a_member", "&c{player} is not in your {term.group}.");
        def("msg.group.kick_self", "&cUse &f/group leave&c — leaving as the owner disbands it.");
        def("msg.group.kicked", "{term.prefix} &7Removed &f{player}&7.");
        def("msg.group.you_were_kicked", "{term.prefix} &7You were removed from &f{name}&7.");
        def("msg.group.renamed", "{term.prefix} &f{old}&7 is now called &f{name}&7.");
        def("msg.group.tag_set", "{term.prefix} &7Chat tag set to &f[{tag}]&7.");
        def("msg.group.tag_cleared", "{term.prefix} &7Chat tag removed.");
        def("msg.group.tag_taken", "&cAnother {term.group} already uses &f[{tag}]&c.");
        def("msg.group.tag_too_long", "&cA chat tag is at most &f{max}&c characters — it goes on every line.");
        def("msg.group.no_tag", "none");
        def("msg.group.home_set", "{term.prefix} &7Shared {term.home} &f{name}&7 set {term.dim}({place})&7.");
        def("msg.group.home_set_others", "{term.prefix} &f{player}&7 set the shared {term.home} &f{name}&7.");
        def("msg.group.home_deleted", "{term.prefix} &7Shared {term.home} &f{name}&7 removed.");
        def("msg.group.home_went", "{term.prefix} &7To &f{name}&7.");
        def("msg.group.home_limit", "&cYour {term.group} already has &f{limit}&c shared {term.homes} — remove one, or overwrite it with &f/group sethome <name>&c.");
        def("msg.group.home_unknown", "&cNo shared {term.home} called &f{name}&c. &7Try: &f{list}");
        def("msg.group.no_homes", "none");
        def("msg.group.no_homes_yet", "{term.prefix} &f{name}&7 has no shared {term.homes} yet. {term.dim}(/group sethome <name>)");
        def("msg.group.which_home", "{term.prefix} &7Which one? &f{list}");
        def("msg.group.homes", "{term.prefix} &7{term.homes} for &f{name}&7 {term.dim}({count})&7: &f{list}");
        // "groups (2)" reads as YOUR groups, and going from (1) to (2) after founding one looks
        // exactly like being in two at once — which is impossible, and was reported as a bug on
        // the strength of this line alone. Say whose list it is.
        def("msg.group.list", "{term.prefix} &7All {term.groups} on this server {term.dim}({count})&7: &f{list}");
        // No member count: "1 members" is the same plural trap as "creditss", and the list is
        // right there to be counted.
        def("msg.group.info", "{term.prefix} &f{name}&7{tag} — owner &f{owner}&7, with &f{members}");
        def("msg.group.list_yours", "{term.prefix} &7You are in &f{name}&7.");
        def("msg.group.list_none_yours", "{term.prefix} &7You are not in any of them. {term.dim}(/group create <name>)");
        def("msg.group.info_tag", " {term.dim}[{tag}]&7");
        def("msg.group.bad_name", "&cGive it a name with letters in it.");
        def("msg.group.bad_tag", "&cGive it a tag with letters in it.");
        def("msg.group.owner_must_disband", "&cYou cannot walk away from a {term.group} that still has people in it. {term.dim}(/group disband ends it for everyone)");
        def("msg.tp.set_unreachable", "{term.prefix} &7Saved — but there is nothing to stand on there, so anyone who cannot fly will be told it is unsafe.");
        def("msg.tp.top_ceiling", "{term.prefix} &7Nothing above you but the ceiling — that is as high as this place goes.");
        def("msg.tp.blocked", "{term.prefix} &7There is &f{block}&7 in the way, and blocks like that are usually there on purpose.");
        def("msg.tp.top_already", "&7Nothing above you — you are already on top.");
        def("msg.tp.bottom", "{term.prefix} &7Down you go — &f{y}&7 blocks below where you were.");
        def("msg.tp.bottom_already", "&7Nothing below you — you are already at the bottom.");
        def("msg.tp.never_seen", "&cNo record of where &f{player}&c was last seen.");
        def("msg.tp.to_offline", "{term.prefix} &7To where &f{player}&7 logged out {term.dim}({place}).");
        def("msg.tp.jump_nothing", "&cNothing in range to jump to.");
        def("msg.tp.jump_done", "{term.prefix} &7Jumped &f{blocks}&7 blocks.");
        def("msg.tp.back_death_disabled", "&7Returning to where you died is not enabled here, so that spot was not saved. {term.dim}(/back again for your previous location.)");
        def("msg.tp.back_none", "&7Nowhere to go back to.");
        // Says WHY. A refusal with no reason reads as a broken command, which is the exact
        // failure the /tpa narration exists to prevent, arriving through a different door.
        def("msg.tp.in_combat", "&cYou cannot teleport for &f{seconds}&c more seconds — you are in a fight.");
        def("msg.combat.no_pvp_here", "&7Not here.");
        def("msg.tp.back_list_header",
                "{term.prefix} &7Where you have been {term.dim}({count})&7 — &f/back <n>&7 to pick one:");
        def("msg.tp.back_list_row",
                " {term.dim}{n}.&r &f{world} {x} {y} {z}{distance}{death} {term.dim}{label}");
        def("msg.tp.back_list_distance", " &7({blocks} away)");
        def("msg.tp.back_list_death", " &c(died here)");
        def("msg.tp.back_list_unknown", "");
        def("msg.tp.back_done", "{term.prefix} &7Returned to where you were {term.dim}({place}).");
        def("msg.tp.back_death", "{term.prefix} &7Returned to where you died {term.dim}({place}).");
    }

    // --- msg.spawn.* ---
    static {
        def("msg.spawn.went", "{term.prefix} &7Back to {term.spawn}.");
        def("msg.spawn.set", "{term.prefix} &7{term.spawn} set {term.dim}({place}).");
        def("msg.spawn.went_bed", "{term.prefix} &7Home to where you last slept.");
        def("msg.spawn.no_bed", "&7You have no bed or respawn anchor set.");
    }

    // --- msg.care.* : heal, feed, rest ---
    static {
        def("msg.care.heal.self", "{term.prefix} &aPatched up.");
        def("msg.care.heal.other", "{term.prefix} &7Healed &f{player}&7.");
        def("msg.care.heal.many", "{term.prefix} &7Healed &f{count}&7 players.");
        def("msg.care.heal.notified", "{term.prefix} &aYou were healed by &f{by}&a.");
        def("msg.care.feed.self", "{term.prefix} &aFed.");
        def("msg.care.feed.other", "{term.prefix} &7Fed &f{player}&7.");
        def("msg.care.feed.many", "{term.prefix} &7Fed &f{count}&7 players.");
        def("msg.care.feed.notified", "{term.prefix} &aYou were fed by &f{by}&a.");
        def("msg.care.rest.self", "{term.prefix} &aRested — the phantoms have forgotten you.");
        def("msg.care.rest.other", "{term.prefix} &7Rested &f{player}&7.");
        def("msg.care.rest.many", "{term.prefix} &7Rested &f{count}&7 players.");
        def("msg.care.rest.notified", "{term.prefix} &aYou were rested by &f{by}&a.");
    }

    // --- msg.speed.* ---
    static {
        def("msg.speed.set", "{term.prefix} &7{what} speed set to &f{amount}x&7.");
        def("msg.speed.reset", "{term.prefix} &7Speeds back to normal.");
        def("msg.speed.walking", "Walking");
        def("msg.speed.flying", "Flying");
        def("msg.speed.too_fast", "&cThe most this server allows is &f{max}x&c.");
    }

    // --- msg.gc.* : server health ---
    static {
        def("msg.gc.header", "{term.prefix} &7Server health:");
        def("msg.gc.tps", " &7Tick rate: {colour}{tps} TPS&7 {term.dim}({ms} ms/tick)");
        def("msg.gc.memory", " &7Memory: &f{used}MB&7 used of &f{allocated}MB&7 allocated, "
                + "&f{max}MB&7 max {term.dim}({percent}%)");
        def("msg.gc.uptime", " &7Uptime: &f{uptime}&7, &f{players}&7/&f{max}&7 players");
        def("msg.gc.dimension", " &7{dimension}: &f{entities}&7 entities, &f{chunks}&7 chunks");
        def("msg.gc.worst_header", " &7Most numerous entities:");
        def("msg.gc.worst_line", "  {term.dim}-&r &f{count}x&7 {type}");
    }

    // --- msg.kit.* ---
    static {
        def("msg.kit.none", "&7No kits are available to you.");
        def("msg.kit.list", "{term.prefix} &7Kits: &f{list}");
        def("msg.kit.unknown", "&cNo kit called &f{name}&c. &7Try: {list}");
        def("msg.kit.not_yours", "&cThe &f{name}&c kit is not for you.");
        def("msg.kit.cooldown", "&cYou can take &f{name}&c again in &f{duration}&c.");
        def("msg.kit.given", "{term.prefix} &7Here is your &f{name}&7 kit.");
        def("msg.kit.given_dropped", "{term.prefix} &7Here is your &f{name}&7 kit — "
                + "&e{count}&7 items would not fit and are at your feet.");
        def("msg.kit.defined", "{term.prefix} &7Kit &f{name}&7 saved: &f{count}&7 items ({scope}).");
        def("msg.kit.redefined", "{term.prefix} &7Kit &f{name}&7 replaced: &f{count}&7 items ({scope}).");
        def("msg.kit.deleted", "{term.prefix} &7Kit &f{name}&7 deleted.");
        def("msg.kit.empty_capture", "&cYou are not carrying anything to save.");
        def("msg.kit.name_rules", "&cKit names: 1-32 letters, numbers, _ or -.");
        def("msg.kit.contents_header", "{term.prefix} &7Kit &f{name}&7 {term.dim}({cooldown})&7:");
        def("msg.kit.no_cooldown", "no cooldown");
        def("msg.kit.access_set", "{term.prefix} &7Kit &f{name}&7 is now &f{access}&7.");
        def("msg.kit.access_everyone", "open to everyone");
        def("msg.kit.access_ops", "operators only");
        def("msg.kit.access_permission", "granted only — standards.kit.<name>");
        def("msg.kit.access_line", "{term.dim}  who:&r {access}");
        def("msg.kit.contents_line", " {term.dim}-&r &f{count}x&7 {item}");
    }

    // --- msg.mail.* ---
    static {
        def("msg.mail.sent", "{term.prefix} &7Posted to &f{player}&7.");
        def("msg.mail.arrived", "{term.prefix} &e✉ &f{player}&7 sent you mail — &f/mail read");
        def("msg.mail.waiting", "{term.prefix} &e✉ You have &f{count}&e unread mail — &f/mail read");
        def("msg.mail.empty", "&7No mail.");
        def("msg.mail.full", "&c{player}'s mailbox is full.");
        def("msg.mail.header", "{term.prefix} &7Mail {term.dim}({count})&7:");
        def("msg.mail.line", " {term.dim}-&r &7{player} {term.dim}({ago} ago)&7: {message}");
        def("msg.mail.line_new", " &e-&r &f{player} {term.dim}({ago} ago)&f: {message}");
        def("msg.mail.cleared", "{term.prefix} &7Threw away &f{count}&7 letters.");
    }

    // --- msg.afk.* ---
    static {
        def("msg.afk.now_away", "&7* &f{player}&7 is now away.");
        def("msg.afk.now_away_reason", "&7* &f{player}&7 is now away {term.dim}({reason})");
        def("msg.afk.back", "&7* &f{player}&7 is back {term.dim}(away {duration})");
        def("msg.afk.kicked", "&cDisconnected after &f{duration}&c idle.");
    }

    // --- msg.pm.* : private messages ---
    static {
        def("msg.pm.sent", "{term.dim}[&7me {term.dim}-> &f{player}{term.dim}]&7 {message}");
        def("msg.pm.received", "{term.dim}[&f{player} {term.dim}-> &7me{term.dim}]&7 {message}");
        // Dark grey is for parenthetical asides, not for words somebody has to read: the whole
        // line used to be &8, which on a transparent black chat background is close to invisible.
        // The [spy] marker stays dim because it IS an aside; the names and the message do not.
        def("msg.pm.spy", "{term.dim}[spy] &7[&f{from}&7 → &f{to}&7] &7{message}");
        def("msg.pm.self", "&7Talking to yourself is a sign you need a break.");
        def("msg.pm.refusing", "&c{player} is not accepting messages right now.");
        def("msg.pm.nobody_to_reply", "&7Nobody has messaged you yet.");
        def("msg.pm.reply_gone", "&cThey are no longer online.");
        def("msg.pm.ignored", "{term.prefix} &7Ignoring &f{player}&7 — their messages will not reach you.");
        def("msg.pm.unignored", "{term.prefix} &7No longer ignoring &f{player}&7.");
        def("msg.pm.ignore_self", "&7You cannot ignore yourself, however tempting.");
        def("msg.pm.ignore_none", "&7You are not ignoring anyone.");
        def("msg.pm.ignore_list", "{term.prefix} &7Ignoring: &f{list}");
        def("msg.pm.toggle_name", "Accepting messages");
        def("msg.pm.spy_toggle_name", "Social spy");
    }

    // --- msg.mod.* : moderation ---
    static {
        def("msg.mod.default_reason", "No reason given");
        def("msg.mod.bad_duration", "&cNot a duration I understand: &f{input}&c. "
                + "&7Try 30m, 2h30m, 7d.");
        def("msg.mod.banned", "{term.prefix} &7Banned &f{player}&7 for &f{duration}&7. "
                + "{term.dim}({reason})");
        def("msg.mod.ban_screen", "&cYou are banned for &f{duration}&c.\n&7{reason}");
        def("msg.mod.muted", "{term.prefix} &7Muted &f{player}&7 for &f{duration}&7. "
                + "{term.dim}({reason})");
        def("msg.mod.muted_you", "&cYou have been muted for &f{duration}&c. &7{reason}");
        def("msg.mod.mute_blocked", "&cYou are muted for another &f{duration}&c. &7{reason}");
        def("msg.mod.mute_blocked_perm", "&cYou are muted. &7{reason}");
        def("msg.mod.not_muted", "&c{player} is not muted.");
        def("msg.mod.unmuted", "{term.prefix} &7Unmuted &f{player}&7.");
        def("msg.mod.unmuted_you", "&aYou can speak again.");
        def("msg.mod.invsee_self", "&7You can see your own inventory by pressing E.");
        def("msg.mod.invsee_title", "{player}'s inventory");
    }

    // --- msg.smite.* ---
    static {
        def("msg.smite.done", "{term.prefix} &e⚡ Smote &f{player}&e.");
        def("msg.smite.many", "{term.prefix} &e⚡ Smote &f{count}&e players.");
        def("msg.smite.here", "{term.prefix} &e⚡");
        def("msg.smite.nothing", "&cNothing in range to smite.");
    }

    // --- msg.tpa.* : teleport requests ---
    static {
        def("term.group", "group");
        def("term.groups", "groups");
        def("term.tpa", "teleport request");
        def("term.tpas", "teleport requests");
        // Phrased to read after "You are ..." so they can be listed in one sentence.
        def("term.state.vanished", "vanished");
        def("term.state.god", "in god mode");
        def("term.state.fly", "flying");
        def("term.list.and", "and");

        def("msg.tpa.sent", "{term.prefix} &7Asked &f{player}&7 if you may teleport to them. "
                + "{term.dim}(expires in {sec}s)");
        def("msg.tpa.sent_here", "{term.prefix} &7Asked &f{player}&7 to teleport to you. "
                + "{term.dim}(expires in {sec}s)");
        def("msg.tpa.received", "{term.prefix} &f{player}&7 would like to teleport to you.");
        def("msg.tpa.received_here", "{term.prefix} &f{player}&7 would like you to teleport to them.");
        def("msg.tpa.button_accept", "&a&l[Accept]");
        def("msg.tpa.button_deny", "&c&l[Deny]");
        def("msg.tpa.button_accept_tip", "Accept {player}'s {term.tpa}");
        def("msg.tpa.button_deny_tip", "Turn down {player}'s {term.tpa}");
        def("msg.tpa.self", "&7You are already where you are.");
        def("msg.tpa.duplicate", "&7You have already asked &f{player}&7 — wait for an answer.");
        def("msg.tpa.refusing", "&c{player} is not accepting {term.tpas} right now.");
        def("msg.tpa.none_incoming", "&7No open {term.tpas}.");
        def("msg.tpa.none_from", "&cNo open {term.tpa} from &f{name}&c.");
        def("msg.tpa.none_outgoing", "&7You have no {term.tpas} waiting for an answer.");
        // Dead ends turned into signposts. /tpa tab-completes to tpacancel before tpaccept, and
        // on /tpahere the person who asked is not the person who accepts — both land someone in
        // the wrong command with nothing useful to do next.
        def("msg.tpa.none_outgoing_but_incoming", "&7Nothing to cancel — but &f{count}&7 "
                + "{term.tpa}(s) are waiting for YOUR answer, from &f{player}&7.");
        def("msg.tpa.none_incoming_but_outgoing", "&7Nothing to accept — you asked &f{player}&7, "
                + "so it is their answer you are waiting on.");
        def("msg.tpa.button_accept_generic", "Accept it");
        def("msg.tpa.gone", "&c{player} is no longer online.");

        // The gap this whole feature was built around: with a warmup, an accepted request used to
        // sit silent for five seconds at BOTH ends.
        def("msg.tpa.accepted_by_you_wait", "{term.prefix} &aAccepted&7 — &f{player}&7 arrives in &f{sec}s&7.");
        def("msg.tpa.accepted_you_go", "{term.prefix} &f{player}&7 &aaccepted&7! Teleporting now.");
        def("msg.tpa.accepted_you_wait", "{term.prefix} &f{player}&7 &aaccepted&7! Teleporting in "
                + "&f{sec}s&7 — hold still.");
        // The /tpahere side: the person who ACCEPTED is the one who travels, so "they accepted"
        // would be nonsense addressed to them.
        def("msg.tpa.accepted_here_go", "{term.prefix} &7Off you go to &f{player}&7.");
        def("msg.tpa.accepted_here_wait", "{term.prefix} &7Teleporting to &f{player}&7 in "
                + "&f{sec}s&7 — hold still.");
        def("msg.tpa.arrived_host", "{term.prefix} &f{player}&7 has arrived.");
        def("msg.tpa.failed_host", "{term.prefix} &f{player}&7 did not make it {term.dim}({reason}).");
        def("msg.tpa.reason_moved", "they moved");
        def("msg.tpa.reason_damaged", "they were attacked");
        def("msg.tpa.reason_unsafe", "nowhere safe to land");
        def("msg.tpa.reason_left", "cancelled");

        def("msg.tpa.denied_by_you", "{term.prefix} &7Turned down &f{player}&7's {term.tpa}.");
        def("msg.tpa.denied_you", "{term.prefix} &f{player}&7 turned down your {term.tpa}.");
        def("msg.tpa.cancelled_by_you", "{term.prefix} &7Withdrew your {term.tpa} to &f{player}&7.");
        def("msg.tpa.cancelled_you", "{term.prefix} &f{player}&7 withdrew their {term.tpa}.");
        def("msg.tpa.expired_sender", "&e\u231b Your {term.tpa} to &f{player}&e lapsed {term.dim}(no answer in time).");
        def("msg.tpa.expired_target", "&e\u231b &f{player}&e's {term.tpa} lapsed {term.dim}(you did not answer in time).");

        def("msg.tpa.toggle_name", "Accepting {term.tpas}");
        def("msg.tpa.list_header", "{term.prefix} &7Open {term.tpas}:");
        def("msg.tpa.list_row", " &7-&r &f{player} {term.dim}({dir}, {sec}s left)");
        def("msg.tpa.dir_to_you", "to you");
        def("msg.tpa.dir_to_them", "you to them");
        def("msg.tpa.auto_name", "Auto-accepting {term.tpas}");
        def("msg.tpa.auto_note", "{term.dim}(Answered for you by /tpauto. &f/tpauto off{term.dim} to answer them yourself.)");
        def("msg.tpa.all_sent", "{term.prefix} &7Asked &f{count}&7 player(s) to teleport to you. {term.dim}({sec}s to answer)");
        def("msg.tpa.all_refusing", " {term.dim}{count} not accepting {term.tpas}, and left alone.");
        def("msg.tpa.all_none_asked", "{term.prefix} &7Nobody was asked.");
        def("msg.tpa.all_nobody", "&7Nobody else is online. The event is just you.");
    }

    // --- msg.home.* ---
    static {
        def("msg.home.set", "{term.prefix} &7{term.home} &f{name}&7 set {term.dim}({place}).");
        def("msg.home.moved", "{term.prefix} &7{term.home} &f{name}&7 moved here {term.dim}({place}).");
        def("msg.home.deleted", "{term.prefix} &7{term.home} &f{name}&7 deleted.");
        def("msg.home.unknown", "&cYou have no {term.home} called &f{name}&c. &7Try: {list}");
        def("msg.home.pick", "&7No home called &f{name}&7. {term.dim}(click one)");
        def("msg.home.go_to", "&7Go to &f{name}");
        def("msg.home.none", "&7You have no {term.homes} yet — &f/sethome&7 sets one.");
        def("msg.home.list", "{term.prefix} &7Your {term.homes} {term.dim}({count}/{limit})&7: {list}");
        def("msg.home.limit", "&cYou may only have &f{limit}&c {term.homes}. Delete one first, "
                + "or overwrite it with &f/sethome {name}&c.");
        def("msg.home.name_rules", "&c{term.home} names: 1-32 letters, numbers, _ or -.");
        def("msg.home.went", "{term.prefix} &7Home to &f{name}&7.");
        def("msg.home.unlimited", "unlimited");
        def("msg.home.renamed", "{term.prefix} &7{term.home} &f{from}&7 is now &f{to}&7.");
        def("msg.home.rename_taken", "&cYou already have a {term.home} called &f{to}&c. &7Rename or delete that one first.");
        def("msg.home.no_player", "&cNobody called &f{name}&c has ever played here.");
        def("msg.home.others_none", "&f{player}&7 has no {term.homes}.");
        def("msg.home.others_pick", "&f{player}&7's {term.homes} {term.dim}({count}, click one)");
        def("msg.home.others_unknown", "&f{player}&7 has no {term.home} called &f{name}&7. {term.dim}(click one)");
        def("msg.home.go_to_other", "&7Go to &f{player}&7's &f{name}");
        def("msg.home.went_other", "{term.prefix} &7To &f{player}&7's {term.home} &f{name}&7.");
    }

    // --- msg.warp.* ---
    static {
        def("msg.warp.set", "{term.prefix} &7{term.warp} &f{name}&7 set {term.dim}({place}).");
        def("msg.warp.moved", "{term.prefix} &7{term.warp} &f{name}&7 moved here {term.dim}({place}).");
        def("msg.warp.deleted", "{term.prefix} &7{term.warp} &f{name}&7 deleted.");
        def("msg.warp.unknown", "&cNo {term.warp} called &f{name}&c. &7Try: {list}");
        // "Try:" followed by nothing is worse than no hint at all.
        def("msg.warp.unknown_none", "&cNo {term.warp} called &f{name}&c. &7This server has no {term.warps} yet.");
        def("msg.warp.none", "&7This server has no {term.warps} yet.");
        def("msg.warp.list", "{term.prefix} &7{term.warps} {term.dim}({count})&7: &f{list}");
        def("msg.warp.went", "{term.prefix} &7Warped to &f{name}&7.");
        def("msg.warp.name_rules", "&c{term.warp} names: 1-32 letters, numbers, _ or -.");
        def("msg.warp.info", "{term.prefix} &7{term.warp} &f{name}&7 is at &f{place}{distance}");
        def("msg.warp.info_distance", " {term.dim}({blocks} blocks away)");
        def("msg.warp.button_go", "&a&l[Go]");
        def("msg.warp.button_go_tip", "Warp to {name}");
    }

    // --- msg.eco.* ---
    static {
        // --- reputation ---
        def("msg.rep.unavailable", "&cNobody holds an opinion on this server. {term.dim}(no reputation provider)");
        def("msg.rep.none", "&7Nobody has an opinion of &f{player}&7 yet.");
        def("msg.rep.header", "{term.prefix} &7How people see &f{player}&7:");
        def("msg.rep.row", "  &8• &f{standing}&7: &a{value} &8{band}");
        def("msg.rep.list", "{term.prefix} &7Standings in play: &f{standings}");
        def("msg.rep.no_standings", "&7No standings exist yet. {term.dim}(they are created the first time something writes one)");
        def("msg.rep.name_needed", "&cName a standing. {term.dim}(try /rep list)");
        def("msg.rep.top_header", "{term.prefix} &7Best regarded by &f{standing}&7:");
        def("msg.rep.top_row", "  &7{place}. &f{player}&7 — &a{value} &8{band}");
        def("msg.rep.top_none", "&7Nobody has a standing with &f{standing}&7.");
        def("msg.rep.changed", "{term.prefix} &f{player}&7's standing with &f{standing}&7 is now &a{value} &8{band}");
        def("msg.eco.disabled", "&cThere is no economy on this server.");
        def("msg.eco.balance_self", "{term.prefix} &7Your {term.balance}: &a{amount}");
        def("msg.eco.balance_other", "{term.prefix} &f{player}&7's {term.balance}: &a{amount}");
        def("msg.eco.no_account", "&c{player} has no account.");
        def("msg.eco.paid_offline", "{term.prefix} &7Paid &a{amount}&7 to &f{player}&7{note}&7, who is offline — they will be told when they next log in. New {term.balance}: &a{balance}");
        def("msg.eco.paid_you_offline", "paid you &a{amount}&7 while you were away{note}&7.");
        def("msg.eco.unknown_player", "&cNo player called &f{player}&c has been seen on this server.");
        def("msg.eco.paid", "{term.prefix} &7Paid &a{amount}&7 to &f{player}&7{note}&7. "
                + "New {term.balance}: &a{balance}");
        def("msg.eco.received", "{term.prefix} &f{player}&7 paid you &a{amount}&7{note}&7. "
                + "New {term.balance}: &a{balance}");
        // A fragment rather than a second template, so a server that wants the note somewhere
        // else moves one key instead of four. Empty when nobody gave a reason, which is most
        // payments — the line has to read cleanly without it.
        def("msg.eco.pay_note", " {term.dim}— {reason}");
        def("msg.eco.insufficient", "&cYou only have &f{balance}&c — that costs &f{amount}&c.");
        def("msg.eco.invalid_amount", "&cThat is not an amount I can pay: &f{input}");
        def("msg.eco.not_positive", "&cPay a positive amount.");
        def("msg.eco.pay_self", "&7Moving money from one of your pockets to the other achieves little.");
        def("msg.eco.refused", "&cThe economy refused that transaction.");
        def("msg.eco.admin_gave", "{term.prefix} &7Gave &a{amount}&7 to &f{player}&7 "
                + "(now &a{balance}&7).");
        def("msg.eco.admin_took", "{term.prefix} &7Took &c{amount}&7 from &f{player}&7 "
                + "(now &a{balance}&7).");
        // One per verb, mirroring the single-target wording above. NEVER pluralise a {term.*}
        // value by appending an s: the term is vocabulary the owner chose, so it may be "credits",
        // "gil" or "brass", and "creditss" is what naive inflection actually produced.
        def("msg.eco.admin_gave_many", "{term.prefix} &7Gave &a{amount}&7 to &f{count}&7 players.");
        def("msg.eco.admin_took_many", "{term.prefix} &7Took &c{amount}&7 from &f{count}&7 players.");
        def("msg.eco.admin_set_many", "{term.prefix} &7Set the {term.balance} of &f{count}&7 players to &a{amount}&7.");
        def("msg.eco.admin_none", "&7Nobody matched — no {term.balance} changed.");
        def("msg.eco.admin_set", "{term.prefix} &7Set &f{player}&7's {term.balance} to &a{amount}&7.");
        def("msg.eco.baltop_header", "{term.prefix} &7Richest accounts:");
        def("msg.eco.baltop_row", " {term.dim}{rank}.&r &f{player} &7— &a{amount}");
        def("msg.eco.baltop_unsupported", "&7The active economy cannot list accounts.");
        def("msg.eco.provider", "{term.prefix} &7Economy provider: &f{name}&7 (priority {priority}).");
        def("msg.eco.provider_none", "{term.prefix} &7No economy provider is registered.");
    }

    // --- msg.motd.* / msg.rules.* / msg.info.* : owner-written text ---
    // Numbered runs, printed until a number is missing. Add lines by adding keys; shorten by
    // deleting from the end. There is no second file format for this on purpose — messages.yml
    // already handles colours, terms and upgrades, and a motd.txt would need all of it again.
    static {
        // Placeholders these three may use: {player} {name} {rank} {playtime} {world}
        // {online} {max}. Anything else is reported in the log rather than shown to a player.
        def("msg.motd.1", "{term.prefix} &7Welcome back, &f{player}&7. You are &f{rank}&7.");
        def("msg.motd.2", "{term.dim}  Type &f/rules&r{term.dim} for the rules, and &f/help&r{term.dim} for commands.");
        def("msg.rules.1", "{term.prefix} &7House rules:");
        def("msg.rules.2", " &71. &fBe civil.");
        def("msg.rules.3", " &72. &fDo not take what is not yours.");
        def("msg.rules.4", " &73. &fAsk before building next to somebody.");
        def("msg.info.1", "{term.prefix} &7This server runs &fSableCraft Standards&7. &f{online}&7 of &f{max}&7 online.");
        def("msg.info.unknown", "unknown");
        def("msg.info.empty", "{term.prefix} &7Nothing has been written here yet. {term.dim}(edit messages.yml)");
    }

    // --- msg.item.* ---
    static {
        def("msg.item.given", "{term.prefix} &7Given &f{count}&7 x &f{item}&7.");
    }

    // --- msg.item.* : the held-item tools ---
    static {
        def("msg.item.empty_hand", "&cYou are not holding anything.");
        def("msg.item.not_repairable", "&f{item}&c cannot be damaged, so there is nothing to mend.");
        def("msg.item.already_whole", "{term.prefix} &7Your &f{item}&7 is already as good as new.");
        def("msg.item.repaired", "{term.prefix} &7Mended your &f{item}&7.");
        def("msg.item.repaired_all", "{term.prefix} &7Mended &f{count}&7 item(s).");
        def("msg.item.nothing_to_repair", "{term.prefix} &7Nothing you are carrying is damaged.");
        def("msg.item.already_full", "{term.prefix} &7That is already a full stack of &f{count}&7.");
        def("msg.item.more", "{term.prefix} &7Added &f{count}&7 more &f{item}&7.");
        def("msg.item.condensed", "{term.prefix} &7Tidied up — &f{slots}&7 slot(s) free. {term.dim}({count} items moved)");
        def("msg.item.condensed_no_slots", "{term.prefix} &7Merged &f{count}&7 item(s) into fuller stacks, but nothing emptied a slot.");
        def("msg.item.nothing_to_condense", "{term.prefix} &7Nothing to tidy — no half-empty stacks.");
        def("msg.item.named", "{term.prefix} &7That is now called &f{name}&7.");
        def("msg.item.name_cleared", "{term.prefix} &7Name removed.");
        def("msg.item.lore_added", "{term.prefix} &7Lore line &f{count}&7 added.");
        def("msg.item.lore_cleared", "{term.prefix} &7Lore removed.");
        def("msg.item.lore_full", "&cThat item already has the most lore an item may have ({max}).");
    }

    // --- msg.pt.* : power tools ---
    static {
        def("msg.pt.bound", "{term.prefix} &7Right-clicking &f{item}&7 now runs &f/{command}&7. {term.dim}(/pt clear to undo)");
        def("msg.pt.cleared", "{term.prefix} &7&f{item}&7 does nothing special again.");
        def("msg.pt.cleared_all", "{term.prefix} &7Cleared &f{count}&7 binding(s).");
        def("msg.pt.current", "{term.prefix} &f{item}&7 runs &f/{command}&7.");
        def("msg.pt.nothing_bound", "{term.prefix} &7Nothing is bound to &f{item}&7.");
        def("msg.pt.none", "{term.prefix} &7You have nothing bound.");
        def("msg.pt.list_header", "{term.prefix} &7{count} binding(s):");
        def("msg.pt.list_row", " &f{item} {term.dim}-&r runs &f/{command}");
        def("msg.pt.empty", "&cBind it to what, exactly?");
        def("msg.pt.recursive", "&cBinding /powertool to an item is a loop you right-click your way into.");
    }

    // --- msg.where.* : depth and bearing ---
    static {
        def("msg.where.depth_above", "{term.prefix} &7You are at &fy {y}&7 — &f{n}&7 above sea level.");
        def("msg.where.depth_below", "{term.prefix} &7You are at &fy {y}&7 — &f{n}&7 below sea level.");
        def("msg.where.depth_level", "{term.prefix} &7You are at &fy {y}&7, exactly sea level.");
        def("msg.where.compass", "{term.prefix} &7Facing &f{direction}&7 {term.dim}({bearing} degrees)");
        def("msg.where.n", "north");
        def("msg.where.ne", "north-east");
        def("msg.where.e", "east");
        def("msg.where.se", "south-east");
        def("msg.where.s", "south");
        def("msg.where.sw", "south-west");
        def("msg.where.w", "west");
        def("msg.where.nw", "north-west");
    }

    // --- msg.world.* / msg.sudo.* / msg.playtime.* ---
    static {
        def("msg.world.went", "{term.prefix} &7Off to &f{world}&7, same coordinates.");
        def("msg.world.already", "{term.prefix} &7You are already in &f{world}&7.");
        def("msg.world.list", "{term.prefix} &7{count} world(s): &f{list}");
        def("msg.sudo.running", "{term.prefix} &7Running &f/{command}&7 as &f{player}&7...");
        def("msg.sudo.ok", "{term.prefix} &a{player}&7 ran &f/{command}&7.");
        // The line the command exists to print. Brigadier would report this as "Unknown or
        // incomplete command", which is true from their side and useless from yours.
        def("msg.sudo.refused", "&c&f{player}&c may not run &f/{command}&c — they do not have the permission.");
        def("msg.sudo.failed", "&c&f/{command}&c failed for &f{player}&c: {reason}");
        def("msg.sudo.unknown", "&cThere is no command &f/{command}&c.");
        def("msg.sudo.empty", "&cRun what, exactly?");
        def("msg.sudo.recursive", "&cNo. That way lies a loop.");
        def("msg.playtime.self", "{term.prefix} &7You have played for &f{time}&7.");
        def("msg.playtime.other", "{term.prefix} &f{player}&7 has played for &f{time}&7.");
        def("msg.playtime.none", "no time at all yet");
        def("msg.playtime.board_header", "{term.prefix} &7Longest played:");
        def("msg.playtime.board_row", " {term.dim}{rank}.&r &f{player} &7— &f{time}");
        def("msg.playtime.board_empty", "{term.prefix} &7Nobody has played long enough to count yet.");
    }

    // --- msg.nick.* : nicknames ---
    static {
        def("msg.nick.set", "{term.prefix} &7You are now &f{name}&7 in chat. {term.dim}(/nick - to undo)");
        def("msg.nick.cleared", "{term.prefix} &7Back to &f{name}&7.");
        def("msg.nick.set_other", "{term.prefix} &f{player}&7 is now &f{name}&7 in chat.");
        def("msg.nick.cleared_other", "{term.prefix} &f{player}&7 goes by their own name again.");
        def("msg.nick.set_by", "{term.prefix} &7You are now &f{name}&7 in chat, set by &f{by}&7.");
        def("msg.nick.current", "{term.prefix} &7Chat calls you &f{name}&7.");
        def("msg.nick.none", "{term.prefix} &7You have no nickname — chat calls you &f{name}&7. {term.dim}(/nick <name>)");
        def("msg.nick.clear_button", "&7[&cClear&7]");
        def("msg.nick.clear_tooltip", "Go back to your real name");
        def("msg.nick.empty", "&cThat leaves nothing to read.");
        def("msg.nick.one_word", "&cOne word — a name with a space in it reads as two people, and nothing can look it up.");
        def("msg.nick.too_long", "&cAt most &f{max}&c characters — that one is &f{length}&c. It goes on every line you say.");
        // The refusal that makes the feature safe to have. Worded so it does not confirm whether
        // the name belongs to a real player or to somebody else's nickname — either way the
        // answer is no, and saying which is a way of finding out who is registered.
        def("msg.nick.taken", "&cSomebody already goes by &f{name}&c.");
        def("msg.nick.realname", "{term.prefix} &f{nick}&7 is &f{name}&7.");
        def("msg.nick.is_real", "{term.prefix} &f{name}&7 is their real name — no nickname.");
        def("msg.nick.unknown", "&cNobody goes by &f{name}&c.");
    }

    // --- msg.perm.* : the built-in permission handler ---
    static {
        def("msg.perm.overview", "{term.prefix} &7{groups} {term.ranks}, &f{players}&7 with their own grants, &f{nodes}&7 nodes registered.");
        def("msg.perm.handler", "{term.prefix} &7Permissions are answered by &f{name}&7.");
        def("msg.perm.handler_ours", "{term.prefix} &7Permissions: &fStandards&7 — {groups} {term.ranks}. &8(/rank)");
        def("msg.perm.handler_other", "{term.prefix} &7Permissions: &f{name}&7. &8(/rank is the one we own)");
        def("msg.perm.none", "none");
        def("msg.perm.yes", "&ayes");
        def("msg.perm.no", "&cno");
        def("msg.perm.scope_self", "their own grant");
        def("msg.perm.no_groups", "{term.prefix} &7No {term.ranks} yet. &8(/rank group <name> create)");
        def("msg.perm.groups_header", "{term.prefix} &7Every {term.rank} on this server:");
        def("msg.perm.groups_row", " &f{name} {term.dim}— {nodes} node(s), {members} member(s), inherits {parents}");
        def("msg.perm.group_header", "{term.prefix} &7{term.rank} &f{name}&7:");
        def("msg.perm.group_parents", "{term.dim}  inherits:&r {list}");
        def("msg.perm.group_members", "{term.dim}  members:&r {count}");
        def("msg.perm.group_tag", "{term.dim}  chat tag:&r [{tag}]");
        def("msg.perm.no_nodes", "{term.dim}  no nodes set");
        def("msg.perm.node_row", " &f{node} {term.dim}=&r {state}");
        // ⚠ Says what to do, not only what is wrong. "No rank called default" was the answer to
        // the first thing an admin tries on a fresh server, and it reads as a typo rather than as
        // a missing step.
        def("msg.perm.group_unknown",
                "&cNo {term.rank} called &f{name}&c. {term.dim}(/rank group {name} create)");
        def("msg.perm.group_unknown_default",
                "&cThe default {term.rank} &f{name}&c does not exist yet. "
                        + "{term.dim}(/rank group {name} create — it is the one your config names)");
        def("msg.perm.group_created_default",
                "{term.prefix} &7Created the default {term.rank} &f{name}&7. "
                        + "{term.dim}(your config already names it)");
        def("msg.perm.group_exists", "&cThere is already a {term.rank} called &f{name}&c.");
        def("msg.perm.group_created", "{term.prefix} &7Created {term.rank} &f{name}&7.");
        def("msg.perm.group_deleted", "{term.prefix} &7Deleted {term.rank} &f{name}&7, and took it off everyone who had it.");
        def("msg.perm.group_node_set", "{term.prefix} &f{name}&7: &f{node}&7 is now {state}&7.");
        def("msg.perm.group_node_unset", "{term.prefix} &f{name}&7 no longer says anything about &f{node}&7.");
        def("msg.perm.parent_added", "{term.prefix} &f{name}&7 now inherits &f{parent}&7.");
        def("msg.perm.parent_removed", "{term.prefix} &f{name}&7 no longer inherits &f{parent}&7.");
        // Named rather than a bare refusal: a cycle would hang every permission check, so the
        // one thing an admin needs to know is which edit was the loop.
        def("msg.perm.parent_refused", "&c&f{name}&c cannot inherit &f{parent}&c — it already has it, or that would make a loop.");
        def("msg.perm.parent_absent", "&c&f{name}&c does not inherit &f{parent}&c.");
        def("msg.perm.tag_set", "{term.prefix} &f{name}&7 wears &f[{tag}]&7 in chat.");
        def("msg.perm.tag_cleared", "{term.prefix} &f{name}&7 has no chat tag.");
        def("msg.perm.user_header", "{term.prefix} &7&f{player}&7:");
        def("msg.perm.user_groups", "{term.dim}  {term.ranks}:&r {list}");
        def("msg.perm.user_own", "{term.dim}  their own grants:");
        def("msg.perm.user_effective", "{term.dim}  what that adds up to:");
        def("msg.perm.user_wildcards", "{term.dim}  wildcards in play:&r {list}");
        def("msg.perm.user_nothing", "{term.dim}  nothing here says anything — every node falls back to its own default");
        // The line the whole feature earns its keep with. Every hour lost to a permissions
        // system is spent asking why a player has something, and yes/no cannot answer that.
        def("msg.perm.row_answered", " &f{node} {term.dim}=&r {state} {term.dim}(from {scope}, via {rule})");
        def("msg.perm.row_default", " &f{node} {term.dim}=&r {state} {term.dim}(nothing set — the node's own default)");
        def("msg.perm.bad_spec", "&cWrite a node, optionally followed by true or false — not &f{input}&c.");
        def("msg.perm.check_header", "{term.prefix} &f{player}&7 and &f{node}&7:");
        def("msg.perm.user_node_set", "{term.prefix} &f{player}&7: &f{node}&7 is now {state}&7.");
        def("msg.perm.user_node_unset", "{term.prefix} &f{player}&7 no longer has &f{node}&7 set either way.");
        def("msg.perm.user_node_absent", "&c&f{player}&c had nothing set for &f{node}&c.");
        def("msg.perm.already_member", "&c&f{player}&c is already in &f{name}&c.");
        def("msg.perm.not_member", "&c&f{player}&c is not in &f{name}&c.");
        def("msg.perm.joined", "{term.prefix} &f{player}&7 is now in &f{name}&7.");
        // Said to the player being promoted, so it wants to feel earned rather than administrative.
        def("msg.perm.promoted", "{term.prefix} &aYou have been promoted to &f{name}&a.");
        def("msg.perm.mine", "{term.prefix} &7You are &f{list}&7.");
        def("msg.perm.mine_none", "{term.prefix} &7You have no {term.rank} yet.");
        def("msg.perm.next", "{term.dim}  next:&r &f{name}&7 — needs {needs}");
        def("msg.perm.next_and", " and ");
        def("msg.perm.next_real", "&f{time}&7 more");
        def("msg.perm.next_played", "&f{time}&7 more played");
        def("msg.perm.next_ready", "{term.dim}  next:&r &f{name}&7 — &aearned, any moment now");
        def("msg.perm.left", "{term.prefix} &f{player}&7 is no longer in &f{name}&7.");
    }

    // --- msg.admin.* ---
    static {
        def("msg.admin.reloaded", "{term.prefix} &7messages.yml reloaded.");
        def("msg.admin.nodes_header", "{term.prefix} &7{count} permission node(s) registered:");
        def("msg.admin.nodes_row", " &f{node} {term.dim}({default})");
    }

    /**
     * Whether this key exists at all, in the owner's file or in the baked defaults.
     *
     * <p>Quiet, unlike {@link #get} — the point of asking is that the answer may well be no.
     * {@code /motd} and {@code /rules} walk a numbered run until it stops, and using {@code get}
     * for that would log a "missing message key" warning on every single invocation.</p>
     */
    public static boolean has(String key) {
        return active.containsKey(key) || DEFAULTS.containsKey(key);
    }

    /** Resolve a key to its (term-substituted) template. An unknown key returns itself, loudly. */
    public static String get(String key) {
        String template = active.getOrDefault(key, DEFAULTS.get(key));
        if (template == null) {
            Standards.LOGGER.warn("Missing message key '{}'", key);
            return key;
        }
        return substituteTerms(key, template);
    }

    /** {@code fmt("msg.home.set", "name", home, "place", where)} — key/value pairs. */
    public static String fmt(String key, Object... kv) {
        String out = get(key);
        for (int n = 0; n + 1 < kv.length; n += 2) {
            out = out.replace("{" + kv[n] + "}", String.valueOf(kv[n + 1]));
        }
        warnUnfilled(key, out);
        return out;
    }

    /** Placeholders already substituted by the time {@link #fmt} is done with a line. */
    private static final java.util.regex.Pattern LEFTOVER =
            java.util.regex.Pattern.compile("\\{[a-z][a-z_]*\\}");

    /** Keys already complained about, so a message in a loop does not fill the log. */
    private static final Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * Say so when a message goes out with a placeholder still in it.
     *
     * <p><b>Written after one shipped.</b> {@code /kitaccess} raised {@code msg.kit.unknown}
     * without its {@code {list}} argument, so an admin was told <em>"No kit called x. Try:
     * {list}"</em> — braces and all. Four other call sites passed it and one did not, which is
     * exactly the kind of thing that survives review and is never reported, because it looks like
     * a cosmetic oddity rather than a bug.</p>
     *
     * <p>A warning rather than a throw: a slightly wrong message must never take down the command
     * that was trying to send it. Once per key, because the offender is usually on a hot path.</p>
     */
    private static void warnUnfilled(String key, String rendered) {
        if (LEFTOVER.matcher(rendered).find() && WARNED.add(key)) {
            Standards.LOGGER.warn("Message '{}' still has an unfilled placeholder: {}",
                    key, rendered);
        }
    }

    /** A term by short name: {@code term("home")} → "home", or whatever the owner renamed it to. */
    public static String term(String name) {
        return get("term." + name);
    }

    private static String substituteTerms(String forKey, String template) {
        if (!template.contains("{term.")) return template;
        String out = template;
        // ⚠ The owning mod's prefix, not always Standards' — see ownPrefix. Done FIRST, so the
        // generic pass below finds no {term.prefix} left to replace on a contributed message.
        String own = ownPrefix(forKey);
        if (own != null) {
            out = out.replace("{term.prefix}", own);
        }
        for (String key : DEFAULTS.keySet()) {
            if (!key.startsWith("term.")) continue;
            String marker = "{" + key + "}";
            if (out.contains(marker)) {
                out = out.replace(marker, active.getOrDefault(key, DEFAULTS.get(key)));
            }
        }
        return out;
    }

    /**
     * The prefix belonging to whichever mod owns this message, or null to use Standards' own.
     *
     * <h2>⚠ {@code {term.prefix}} means "the prefix of whoever owns this line"</h2>
     *
     * <p>Not "Standards' prefix". Factions contributes eighty-odd messages through
     * {@link #contribute}, every one of them opening with {@code {term.prefix}} — so a faction
     * claiming a chunk announced itself as <b>[Standards]</b>, and so did every other Factions
     * command. Factions is a separate mod and a separate release; signing its messages with
     * another mod's name is simply wrong, and it took an owner reading his own chat log to notice.</p>
     *
     * <p>Keys are already required to carry their mod id — {@code msg.factions.claimed}; see
     * {@link #contribute} — so the owner is right there in the key. A mod gets its own identity by
     * defining <b>{@code term.<modid>.prefix}</b> and nothing else: no API change, no second
     * template syntax, and the owner can re-skin it in the same file as everything else.</p>
     *
     * <p><b>Why it is resolved here rather than by rewriting Factions' templates.</b> Because
     * substitution happens on the <em>stored</em> template, and `messages.yml` is merged rather
     * than overwritten — a server that has already run keeps the text it has. Editing the eighty
     * defaults would have fixed a fresh install and left every existing one still saying
     * [Standards], which is the half of the change nobody would have tested.</p>
     *
     * <p>Standards' own keys ({@code msg.home.set}) have no mod-id segment, so they never match and
     * keep {@code term.prefix} exactly as before.</p>
     */
    private static String ownPrefix(String forKey) {
        if (forKey == null || !forKey.startsWith("msg.")) {
            return null;
        }
        int dot = forKey.indexOf('.', 4);
        if (dot < 0) {
            return null;
        }
        String candidate = "term." + forKey.substring(4, dot) + ".prefix";
        String value = active.get(candidate);
        if (value == null) {
            value = DEFAULTS.get(candidate);
        }
        return value;
    }

    // --- file lifecycle ---

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("standards").resolve("messages.yml");
    }

    /**
     * Add a message another mod owns, so it lands in the same {@code messages.yml}.
     *
     * <p>One catalogue for the whole server. A server owner re-skinning their vocabulary should
     * not have to find three files, and a mod built on Standards should not ship a second string
     * system that behaves almost-but-not-quite the same — different colour codes, different
     * placeholder syntax, different merge rules on upgrade.</p>
     *
     * <p>Contributed keys get everything the built-in ones do: the {@code {term.*}} substitutions
     * — including terms Standards itself defines, so a mod can say {@code {term.home}} and follow
     * a rename it never knew about — the colour handling, the merge-on-upgrade, and
     * {@code /standards reload}.</p>
     *
     * <p><b>Call during {@code FMLCommonSetupEvent}.</b> The catalogue is written and merged at
     * {@code ServerAboutToStartEvent}, so anything contributed before then appears in the file on
     * the same start; anything later is usable but will not show up for an owner to edit until the
     * next one.</p>
     *
     * <p>Prefix keys with your mod id — {@code msg.factions.claimed} — or two mods will collide
     * over {@code msg.home.set} and the loser will not find out.</p>
     *
     * @return false if that key is already taken, in which case the original stands
     */
    public static synchronized boolean contribute(String key, String template) {
        if (DEFAULTS.containsKey(key)) {
            Standards.LOGGER.error("Message key '{}' is already defined; ignoring the second", key);
            return false;
        }
        DEFAULTS.put(key, template);
        return true;
    }

    /** The built-in catalogue, for checks that must look at every message. */
    public static Map<String, String> catalogue() {
        return Map.copyOf(DEFAULTS);
    }

    /** Load overrides; write the full catalogue out if the file is absent. */
    public static synchronized void load() {
        Path path = file();
        try {
            if (!Files.exists(path)) {
                writeDefaults(path);
            }
            Map<String, String> loaded = new LinkedHashMap<>();
            Object parsed = new org.yaml.snakeyaml.Yaml().load(Files.readString(path));
            if (parsed instanceof Map<?, ?> map) {
                map.forEach((k, v) -> {
                    if (k != null && v != null) loaded.put(String.valueOf(k), String.valueOf(v));
                });
            }
            // Merge in keys the catalogue has gained since this file was last seen, so an owner
            // can actually customise them — get() falls back to DEFAULTS either way, but
            // "invisible unless you read the source" is not a config file. Appended, never
            // rewritten, so hand edits, comments and ordering survive.
            //
            // The seen-set is what makes this safe. messages.yml invites you to trim it to just
            // your changes, so "absent from the file" cannot mean "new" — without a record of
            // what we have already offered, every restart would helpfully undo that trimming.
            // New means new to this installation, not merely missing.
            Map<String, String> seen = readSeen();
            List<String> added = DEFAULTS.keySet().stream()
                    .filter(key -> !loaded.containsKey(key) && !seen.containsKey(key))
                    .toList();
            // No guard on an empty seen-set. A server upgrading from a version without this
            // bookkeeping has no record, and the choice is between re-offering keys someone may
            // have trimmed (a longer file, once) and never offering them at all — because the
            // very next line marks everything seen. Silent and permanent loses to noisy and once.
            if (!added.isEmpty()) {
                appendMissing(path, added);
                added.forEach(key -> loaded.put(key, DEFAULTS.get(key)));
                Standards.LOGGER.info("Added {} new message key(s) to messages.yml", added.size());
            }


            // An unedited line follows the mod; an edited one is the owner's and stays. Both
            // halves matter: without this, a wording fix reaches only servers that have never
            // started the old version, and a key whose default changed renders the old text
            // forever with nothing to suggest why. Rewriting everything instead would throw
            // away translations on the first upgrade, which is the worse mistake by far.
            List<String> refreshed = DEFAULTS.keySet().stream()
                    .filter(key -> {
                        String shipped = seen.get(key);
                        return shipped != null                       // known format, we wrote it
                                && loaded.containsKey(key)           // still in the file
                                && shipped.equals(loaded.get(key))   // untouched since we wrote it
                                && !shipped.equals(DEFAULTS.get(key)); // and we have changed it
                    })
                    .toList();
            if (!refreshed.isEmpty()) {
                int done = refreshUnedited(path, refreshed);
                refreshed.forEach(key -> loaded.put(key, DEFAULTS.get(key)));
                Standards.LOGGER.info("Updated {} unedited message(s) in messages.yml to this "
                        + "version's wording", done);
            }
            writeSeen();

            active = loaded;
            Standards.LOGGER.info("Loaded {} message overrides from messages.yml ({} keys in the catalogue)",
                    loaded.size(), DEFAULTS.size());
        } catch (Exception e) {
            Standards.LOGGER.error("Could not load messages.yml — using defaults", e);
            active = new LinkedHashMap<>();
        }
    }

    /**
     * What this installation was last <em>shipped</em>, key by key.
     *
     * <p>Not just which keys have been offered. Storing the default we wrote is what lets an
     * upgrade tell an owner's edit apart from a line nobody has touched — see
     * {@link #refreshUnedited}. Older files hold bare key names with no value; those are read as
     * "offered, default unknown", which simply means they are never refreshed.</p>
     */
    private static Map<String, String> readSeen() {
        Path path = file().resolveSibling("messages.known");
        Map<String, String> out = new LinkedHashMap<>();
        try {
            if (!Files.exists(path)) {
                return out;
            }
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int split = trimmed.indexOf('\u0000');
                if (split < 0) {
                    out.put(trimmed, null); // old format: key only
                } else {
                    out.put(trimmed.substring(0, split), trimmed.substring(split + 1));
                }
            }
            return out;
        } catch (IOException e) {
            // Unreadable means "assume we have offered everything" — the safe direction is to
            // add nothing, never to re-add what somebody deleted on purpose.
            Standards.LOGGER.warn("Could not read messages.known — not merging this run", e);
            DEFAULTS.forEach((k, v) -> out.put(k, v));
            return out;
        }
    }

    private static void writeSeen() {
        Path path = file().resolveSibling("messages.known");
        StringBuilder sb = new StringBuilder();
        sb.append("# What Standards last wrote into messages.yml, key and value.\n");
        sb.append("# Bookkeeping, not config. Deleting it makes the next start re-add every key\n");
        sb.append("# you have trimmed out, and stops unedited messages being refreshed on\n");
        sb.append("# upgrade — the values here are how an edit is told from an untouched line.\n");
        DEFAULTS.forEach((k, v) -> sb.append(k).append('\u0000').append(v).append('\n'));
        try {
            Files.writeString(path, sb.toString());
        } catch (IOException e) {
            Standards.LOGGER.warn("Could not write messages.known", e);
        }
    }

    /**
     * Add keys the file has never seen, at the end, under a heading.
     *
     * <p>Appending rather than rewriting is the whole point: the file is meant to be edited, and
     * regenerating it would silently discard an owner's translation the first time they upgraded.
     * The heading exists so "what is new in this version" is answerable by scrolling to the
     * bottom, rather than by diffing against a source file they do not have.</p>
     */
    private static void appendMissing(Path path, List<String> keys) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("\n# --- new keys, added automatically on upgrade — edit or delete freely ---\n");
        for (String key : keys) {
            sb.append(render(key, DEFAULTS.get(key)));
        }
        Files.writeString(path, sb.toString(), java.nio.file.StandardOpenOption.APPEND);
    }

    /**
     * Replace the value of keys the owner has not touched, in place.
     *
     * <p>Line-oriented rather than a YAML round-trip, because a round-trip would reformat the
     * whole file — losing the comments, the section headings and the ordering that make it worth
     * editing by hand. Anything not found as a plain {@code key: value} line is left alone: it
     * means somebody has reformatted that entry, and an entry somebody has reformatted is one
     * they have taken ownership of.</p>
     *
     * @return how many were actually rewritten
     */
    private static int refreshUnedited(Path path, List<String> keys) throws IOException {
        List<String> lines = new java.util.ArrayList<>(Files.readAllLines(path));
        Set<String> wanted = new LinkedHashSet<>(keys);
        int changed = 0;
        for (int i = 0; i < lines.size() && !wanted.isEmpty(); i++) {
            String line = lines.get(i);
            int colon = line.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String key = line.substring(0, colon).trim();
            if (!wanted.remove(key)) {
                continue;
            }
            lines.set(i, render(key, DEFAULTS.get(key)).stripTrailing());
            changed++;
        }
        if (changed > 0) {
            Files.writeString(path, String.join("\n", lines) + "\n");
        }
        return changed;
    }

    /** One {@code key: "value"} line, escaped for YAML. Shared so both writers agree. */
    private static String render(String key, String value) {
        return key + ": \"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"\n";
    }

    private static void writeDefaults(Path path) throws IOException {
        Files.createDirectories(path.getParent());
        StringBuilder sb = new StringBuilder();
        sb.append("# Standards messages & vocabulary — every player-facing string.\n");
        sb.append("# Edit freely: translation, tone, or wholesale terminology.\n");
        sb.append("# A space server might set:  term.warp: \"jump point\"\n");
        sb.append("# A hard-currency server:    term.balance: \"credits\"\n");
        sb.append("# {curly} placeholders are filled at runtime; {term.x} pulls a term from this\n");
        sb.append("# file; '&' colour codes work everywhere. Deleted keys fall back to these\n");
        sb.append("# defaults, so trimming the file to just your changes is fine — an upgrade\n");
        sb.append("# appends genuinely new keys at the end and will not undo your trimming.\n");
        sb.append("# Applied on restart and on /standards reload.\n");
        sb.append("#\n");
        sb.append("# The motd, rules and info messages take these placeholders as well:\n");
        sb.append("#   {player}   their nickname if they have one, otherwise their name\n");
        sb.append("#   {name}     always their real name\n");
        sb.append("#   {rank}     their permission rank(s), if this server's handler is active\n");
        sb.append("#   {playtime} how long they have played, not counting time away\n");
        sb.append("#   {world}    the dimension they are in\n");
        sb.append("#   {online}   {max}   player counts\n");
        sb.append("# A placeholder that does not exist is reported in the server log rather than\n");
        sb.append("# shown to a player, so a typo is findable instead of embarrassing.\n");
        sb.append("#\n");
        sb.append("# motd/rules/info are NUMBERED RUNS: msg.rules.1, .2, .3 ... printed until a\n");
        sb.append("# number is missing. Add lines by adding keys; shorten by deleting from the end.\n\n");
        String section = "";
        for (Map.Entry<String, String> entry : DEFAULTS.entrySet()) {
            String key = entry.getKey();
            String prefix = key.contains(".") ? key.substring(0, key.indexOf('.')) : "";
            if (!prefix.equals(section)) {
                section = prefix;
                sb.append("\n# --- ").append(section).append(" ---\n");
            }
            sb.append(render(key, entry.getValue()));
        }
        Files.writeString(path, sb.toString());
        Standards.LOGGER.info("Wrote default messages.yml with {} keys", DEFAULTS.size());
    }

    private Lang() {}
}
