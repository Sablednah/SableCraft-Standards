package com.sablednah.standards;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server-owner tuning.
 *
 * <p>Two principles, both learned from what other essentials packages get wrong:</p>
 *
 * <ul>
 * <li><b>Every command can be switched off.</b> A modpack that already ships a homes mod should
 *     be able to keep ours out of the way without uninstalling anything, and a command that is
 *     off must not register at all — a greyed-out suggestion in the client's tab-complete is
 *     worse than an absent one.</li>
 * <li><b>Limits are permission-aware, not config-aware.</b> The numbers here are the fallback
 *     for a server with no permissions manager; where a per-group answer makes sense
 *     ({@code standards.home.limit.<n>}) LuckPerms wins. See {@link
 *     com.sablednah.standards.neoforge.StandardsPermissions}.</li>
 * </ul>
 *
 * <p>Values are read live via {@code .get()} so edits apply without a restart — except the
 * {@code enable*} switches, which decide what gets registered and therefore need one.</p>
 */
public final class StandardsConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // --- command switches ---
    public static final ForgeConfigSpec.BooleanValue ENABLE_FLY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GOD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TOP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_JUMP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BACK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HOMES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WARPS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TPA;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VANISH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SMITE;
    public static final ForgeConfigSpec.BooleanValue VANISH_INVULNERABLE;
    public static final ForgeConfigSpec.BooleanValue VANISH_PICKUP;
    public static final ForgeConfigSpec.BooleanValue VANISH_TARGETED;
    public static final ForgeConfigSpec.ConfigValue<String> STATION_ACCESS;
    public static final ForgeConfigSpec.ConfigValue<String> BACK_ON_DEATH_ACCESS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GROUPS;
    public static final ForgeConfigSpec.BooleanValue PROTECT_CLAIMS_FROM_FIRE;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> CHAT_GROUP_KINDS;
    public static final ForgeConfigSpec.IntValue GROUP_INVITE_TIMEOUT;
    public static final ForgeConfigSpec.IntValue GROUP_HOME_LIMIT;
    public static final ForgeConfigSpec.BooleanValue GROUP_TP_SKIP_COOLDOWN;
    public static final ForgeConfigSpec.BooleanValue GROUP_TP_SKIP_WARMUP;
    public static final ForgeConfigSpec.ConfigValue<String> SERVER_GROUP;
    public static final ForgeConfigSpec.BooleanValue SERVER_GROUP_REJOIN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SPAWN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SELFCARE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SPEED;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BOTTOM;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SERVER_HEALTH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_KITS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MAIL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TP_OFFLINE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AFK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MESSAGING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MODERATION;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STATIONS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ECONOMY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_NICK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ITEM;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ADMIN_TP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MOTD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BUTCHER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ITEM_TOOLS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_POWERTOOL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WHERE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WORLD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SUDO;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PLAYTIME;
    public static final ForgeConfigSpec.IntValue NICK_MAX_LENGTH;
    public static final ForgeConfigSpec.ConfigValue<String> NICK_PREFIX;

    // --- teleporting ---
    public static final ForgeConfigSpec.IntValue TELEPORT_WARMUP;
    public static final ForgeConfigSpec.BooleanValue WARMUP_CANCEL_ON_MOVE;
    public static final ForgeConfigSpec.BooleanValue WARMUP_CANCEL_ON_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue WARMUP_CANCEL_ON_WORLD_DAMAGE;
    public static final ForgeConfigSpec.IntValue COMBAT_PVP_SECONDS;
    public static final ForgeConfigSpec.IntValue COMBAT_PVE_SECONDS;
    public static final ForgeConfigSpec.IntValue COMBAT_SKILL_SECONDS;
    public static final ForgeConfigSpec.BooleanValue COMBAT_PVP_BLOCKS_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue COMBAT_PVE_BLOCKS_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue COMBAT_SKILL_BLOCKS_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue COMBAT_CLEAR_ON_DEATH;
    public static final ForgeConfigSpec.BooleanValue COMBAT_LOG;
    public static final ForgeConfigSpec.IntValue TELEPORT_COOLDOWN;
    public static final ForgeConfigSpec.IntValue TPA_TIMEOUT;
    public static final ForgeConfigSpec.BooleanValue TPA_FOLLOW_TARGET;
    public static final ForgeConfigSpec.IntValue BACK_HISTORY;
    public static final ForgeConfigSpec.BooleanValue BACK_ON_DEATH;
    public static final ForgeConfigSpec.IntValue SAFE_LOC_SEARCH;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> TOP_BARRIERS;

    // --- homes ---
    public static final ForgeConfigSpec.IntValue DEFAULT_HOME_LIMIT;
    public static final ForgeConfigSpec.IntValue MAX_HOME_LIMIT_NODE;

    // --- economy ---
    public static final ForgeConfigSpec.DoubleValue STARTING_BALANCE;
    public static final ForgeConfigSpec.ConfigValue<String> CURRENCY_SINGULAR;
    public static final ForgeConfigSpec.ConfigValue<String> CURRENCY_PLURAL;
    public static final ForgeConfigSpec.ConfigValue<String> CURRENCY_SYMBOL;
    public static final ForgeConfigSpec.BooleanValue CURRENCY_SYMBOL_BEFORE;
    public static final ForgeConfigSpec.IntValue CURRENCY_DECIMALS;
    public static final ForgeConfigSpec.BooleanValue ALLOW_NEGATIVE_BALANCE;
    public static final ForgeConfigSpec.BooleanValue PREFER_OWN_LEDGER;
    public static final ForgeConfigSpec.BooleanValue ENABLE_REPUTATION;
    public static final ForgeConfigSpec.BooleanValue PREFER_OWN_REPUTATION;
    public static final ForgeConfigSpec.IntValue REPUTATION_MIN;
    public static final ForgeConfigSpec.IntValue REPUTATION_MAX;
    public static final ForgeConfigSpec.BooleanValue REPUTATION_LOG;
    public static final ForgeConfigSpec.IntValue REPTOP_SIZE;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> REPUTATION_BANDS;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> REPUTATION_STANDING_BANDS;
    public static final ForgeConfigSpec.IntValue BALTOP_SIZE;
    public static final ForgeConfigSpec.DoubleValue MAX_SPEED;
    public static final ForgeConfigSpec.IntValue AFK_AFTER_SECONDS;
    public static final ForgeConfigSpec.IntValue AFK_KICK_SECONDS;
    public static final ForgeConfigSpec.BooleanValue AFK_ANNOUNCE;
    public static final ForgeConfigSpec.IntValue MAIL_LIMIT;
    // --- built-in permissions ---
    /** FABRIC LINE ONLY: whether the built-in permission handler answers (see the spec). */
    public static final ForgeConfigSpec.BooleanValue PERMISSION_HANDLER_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<String> DEFAULT_PERMISSION_GROUP;
    public static final ForgeConfigSpec.BooleanValue PUBLISH_PERMISSION_ROLES;
    public static final ForgeConfigSpec.ConfigValue<String> STARTING_GROUP;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PROMOTIONS;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> PROMOTIONS;

    public static final ForgeConfigSpec.ConfigValue<String> CHAT_FORMAT;
    public static final ForgeConfigSpec.ConfigValue<String> CHAT_AFFIX_SEPARATOR;
    public static final ForgeConfigSpec.BooleanValue CHAT_ALWAYS_FORMAT;

    static {
        BUILDER.comment("Which command families exist at all. Turning one off unregisters its",
                        "commands entirely rather than refusing them, so tab-complete stays honest.",
                        "Changing these needs a server restart.")
                .push("commands");
        ENABLE_FLY = BUILDER.define("fly", true);
        ENABLE_GOD = BUILDER.define("god", true);
        ENABLE_TOP = BUILDER.define("top", true);
        ENABLE_JUMP = BUILDER.define("jump", true);
        ENABLE_BACK = BUILDER.define("back", true);
        ENABLE_HOMES = BUILDER.define("homes", true);
        ENABLE_WARPS = BUILDER.define("warps", true);
        ENABLE_TPA = BUILDER
                .comment("/tpa, /tpahere, /tpaall, /tpaccept, /tpdeny, /tpacancel, /tptoggle and /tpauto.")
                .define("tpa", true);
        ENABLE_VANISH = BUILDER
                .comment("/vanish and /v. Also exposed to other mods via the PlayerSwitches API.")
                .define("vanish", true);
        VANISH_INVULNERABLE = BUILDER
                .comment("A vanished player takes no damage.",
                        "On by default because 'not there' is the whole idea: hidden staff should",
                        "not be shot by someone spraying arrows at a rough guess, and should not",
                        "drown in a wall they walked into while watching a griefer. Turn it off",
                        "if you want vanish to hide you without also protecting you.")
                .define("vanishInvulnerable", true);
        VANISH_PICKUP = BUILDER
                .comment("Whether a vanished player picks items up. Off.",
                        "Named for the behaviour rather than its negation, so 'false' reads the",
                        "same way whichever end you approach it from.",
                        "Two reasons, and the first is the one that matters: an item vanishing off",
                        "the floor with nobody standing there gives you away as surely as being",
                        "seen. Unlike opening a chest, which stays deliberately visible, picking up",
                        "is not something you chose to do — you walked past it.",
                        "The second is that hidden staff watching a fight should not quietly",
                        "collect the loot. Turn it on if vanish is meant to be a free camera that",
                        "can still tidy up.")
                .define("vanishPickup", false);
        VANISH_TARGETED = BUILDER
                .comment("Let mobs go on targeting a vanished player. Off means they lose interest,",
                        "which is almost certainly what you want: a hidden staff member being",
                        "chased across a build by a zombie gives them away as completely as being",
                        "seen, and a storyteller running a scene from inside a vanished body cannot",
                        "narrate it while something is eating them.",
                        "Named for the behaviour rather than its negation, so 'off' means the same",
                        "thing whichever end you read it from.")
                .define("vanishTargeted", false);
        STATION_ACCESS = BUILDER
                .comment("Who may use the portable workstations — /craft, /anvil, /grindstone,",
                        "/enderchest, /trashcan — when no permissions mod is installed.",
                        "  nobody   (default) only a permissions mod can grant them. This is what",
                        "           lets a LegendQuest skill hand a builder a workbench for twenty",
                        "           seconds and take it back.",
                        "  ops      operators may use them.",
                        "  everyone anyone may.",
                        "A permissions mod still overrides this either way — it only decides the",
                        "answer for servers that have no way to grant anything, where 'nobody'",
                        "means the commands can never be used by anybody at all.")
                .define("stationAccess", "nobody");
        BACK_ON_DEATH_ACCESS = BUILDER
                .comment("Who may use /back to return to where they died, with no permissions mod.",
                        "Same three values as stationAccess, and the same reasoning: returning to",
                        "your corpse is a real gameplay decision, so it defaults to nobody — but on",
                        "a server that cannot grant permissions, nobody means nobody, ever.")
                .define("backOnDeathAccess", "nobody");
        ENABLE_GROUPS = BUILDER
                .comment("The built-in lightweight groups: /group and its subcommands, plus the",
                        "standards:group kind offered through the groups API.",
                        "Turn it off on a pack running a faction mod — that mod registers its own",
                        "kind, and two group systems side by side is exactly the confusion the API",
                        "exists to prevent.")
                .define("groups", true);
        GROUP_INVITE_TIMEOUT = BUILDER
                .comment("Seconds a group invite stays open. 0 means it never expires.",
                        "Off by default: on a small server an invite that quietly evaporates is",
                        "more annoying than one that lingers, and the person who sent it is not",
                        "told either way. Set it if invites are piling up.")
                .defineInRange("groupInviteTimeoutSeconds", 0, 0, 2_592_000);
        GROUP_HOME_LIMIT = BUILDER
                .comment("Shared homes a group may have. -1 for no limit.",
                        "Set by the owner, reachable by every member, and separate from personal",
                        "homes on purpose: 'my bedroom' and 'our base' are different things, and",
                        "merging them would mean nobody can have a private home any more.")
                .defineInRange("groupHomeLimit", 3, -1, 10_000);
        GROUP_TP_SKIP_COOLDOWN = BUILDER
                .comment("Teleporting to somebody in your own group ignores the teleport cooldown.",
                        "On by default. The cooldown is a rate limit against strangers; inside a",
                        "group it is friction with nothing to protect.")
                .define("groupTeleportSkipsCooldown", true);
        GROUP_TP_SKIP_WARMUP = BUILDER
                .comment("...and ignores the warmup countdown too.",
                        "OFF by default, and the two are separate on purpose. The warmup is the",
                        "anti-combat-log half — it is what stops somebody escaping a fight — and",
                        "your own group is exactly who you would arrange that with. Turn it on for",
                        "a co-operative server where nobody is fighting anybody.")
                .define("groupTeleportSkipsWarmup", false);
        SERVER_GROUP = BUILDER
                .comment("A group everyone is put in: one world, one party. Blank for none, the default.",
                        "The first player to log in founds it and owns it; everybody after them who is",
                        "in no group is put in on login. Remembered by id once made, so the owner",
                        "renaming it changes nothing. If a group of this name already exists, that one",
                        "is used, so an admin can found it first.",
                        "",
                        "NOT the same as permissions.defaultGroup or permissions.startingGroup: those",
                        "are permission groups (/rank); this is a /group.")
                .define("serverGroup", "");
        SERVER_GROUP_REJOIN = BUILDER
                .comment("Whether someone who left the server group (or was kicked from it) is put",
                        "back in on their next login. Off by default: /group leave should mean it.",
                        "Turn it on where everyone must always be in the one party.")
                .define("serverGroupRejoin", false);
        ENABLE_SMITE = BUILDER
                .comment("/smite — lightning on a target or wherever you are looking. Op-gated.")
                .define("smite", true);
        ENABLE_SPAWN = BUILDER
                .comment("/spawn, /setspawn and /playerspawn.")
                .define("spawn", true);
        ENABLE_SELFCARE = BUILDER
                .comment("/heal, /feed and /rest.")
                .define("selfCare", true);
        ENABLE_SPEED = BUILDER
                .comment("/speed — a multiplier of vanilla's own walking and flying speeds.")
                .define("speed", true);
        ENABLE_BOTTOM = BUILDER
                .comment("/bottom — down to the lowest place it is safe to stand. Op-only by",
                        "default, since near bedrock it doubles as a crude ore finder.")
                .define("bottom", true);
        ENABLE_SERVER_HEALTH = BUILDER
                .comment("/gc, /tps, /lag, /mem — tick rate, memory, uptime and entity counts.")
                .define("serverHealth", true);
        ENABLE_KITS = BUILDER
                .comment("/kit, /kits, /setkit, /delkit and /showkit. Kits are defined in game by",
                        "equipping yourself and saving, not by writing item ids into a file.")
                .define("kits", true);
        ENABLE_MAIL = BUILDER
                .comment("/mail — the counterpart to /msg, for when they are not online.")
                .define("mail", true);
        ENABLE_TP_OFFLINE = BUILDER
                .comment("/tpoffline — to where a player logged out. Op-only.")
                .define("tpOffline", true);
        ENABLE_AFK = BUILDER
                .comment("/afk and /lurk, plus the automatic idle detection that makes them",
                        "worth having.")
                .define("afk", true);
        ENABLE_MESSAGING = BUILDER
                .comment("/msg and its aliases, /r, /ignore, /msgtoggle and /socialspy.",
                        "Vanilla has /msg but no /r, which is the half people actually use.")
                .define("messaging", true);
        ENABLE_MODERATION = BUILDER
                .comment("/tempban, /mute, /unmute and /invsee — the three gaps vanilla and",
                        "LuckPerms leave. Standards deliberately goes no further than this.")
                .define("moderation", true);
        ENABLE_STATIONS = BUILDER
                .comment("Portable workstations: /craft, /anvil, /grindstone, /enderchest,",
                        "/trashcan. Registered but denied to everyone by default — grant the",
                        "standards.<name> node to a rank, or drive them from another mod through",
                        "the Stations API.")
                .define("stations", true);
        ENABLE_ECONOMY = BUILDER
                .comment("The built-in economy: /balance, /pay, /eco and the economy API.",
                        "Off also stops Standards registering itself as an economy provider,",
                        "which is what you want if a dedicated economy mod is installed.")
                .define("economy", true);
        ENABLE_ADMIN_TP = BUILDER
                .comment("/tpx, /tphere and /tppos, with /tpo and /tpohere as aliases. Vanilla has /tp; these exist because they are",
                        "gated on a permission node instead of an op level, so a builder can be",
                        "given them without also being given /stop — and because /tppos takes a",
                        "dimension without needing '/execute in' first.",
                        "Vanilla's own /tp and /teleport are left completely alone.")
                .define("adminTeleport", true);
        ENABLE_MOTD = BUILDER
                .comment("/motd, /rules and /info — owner-written text, edited in messages.yml",
                        "like everything else players read. Off if your server greets people",
                        "some other way.")
                .define("motd", true);
        ENABLE_BUTCHER = BUILDER
                .comment("/butcher and /killall — clear mobs in a radius. A real lag tool on a",
                        "modpack server. Never touches players, tamed animals or named mobs",
                        "unless you ask it to.")
                .define("butcher", true);
        ENABLE_ITEM_TOOLS = BUILDER
                .comment("/repair, /more, /condense, /itemname, /itemlore. Only /condense is open",
                        "to everyone — it merges partial stacks you already have, creating",
                        "nothing. The rest are op-gated because they make items or value out of",
                        "thin air.")
                .define("itemTools", true);
        ENABLE_POWERTOOL = BUILDER
                .comment("/powertool and /pt — bind a command to the item you are holding, and",
                        "run it by right-clicking. A staff shortcut: a stick that runs /jump.",
                        "The command runs as the HOLDER with the holder's permissions, so a",
                        "bound tool cannot hand anybody an ability they do not have.",
                        "Distinct from LegendQuest's /bind, which is a game ability on an item.")
                .define("powertool", true);
        ENABLE_WHERE = BUILDER
                .comment("/depth and /compass. Mostly redundant with F3 — but a server running",
                        "the reduced_debug_info gamerule leaves players with no coordinates and no",
                        "bearing at all, and these become the only way to give some of it back.",
                        "Separate nodes, so you can hand out a compass and not a Y coordinate.")
                .define("where", true);
        ENABLE_WORLD = BUILDER
                .comment("/world <dimension> and /worlds. Keeps your X and Z and changes only the",
                        "world, which is what /tppos cannot do without you typing coordinates.",
                        "It does NOT scale coordinates the way a portal does: x=800 stays x=800.")
                .define("world", true);
        ENABLE_SUDO = BUILDER
                .comment("/sudo <player> <command> — run a command as somebody, WITH THEIR",
                        "PERMISSIONS. Vanilla's /execute as does not do this: brigadier checks",
                        "permissions when it parses, against whoever typed the line, so",
                        "'/execute as Steve run fly on' runs with yours.",
                        "This parses against the target, so it can fail — and that refusal is",
                        "the answer. It is how you test what a rank can really do without asking",
                        "somebody to log in. Every use is logged.")
                .define("sudo", true);
        ENABLE_PLAYTIME = BUILDER
                .comment("/playtime and /leaderboard. Counts time online and NOT away, unlike",
                        "Minecraft's own play-time statistic, so an AFK farm does not climb the",
                        "board. Same counter the promotion ladder waits on.")
                .define("playtime", true);
        ENABLE_ITEM = BUILDER
                .comment("/i and /item — give yourself a stack. Vanilla's /give is untouched;",
                        "this is the short form for the commonest case, which is giving",
                        "something to yourself. Op-gated. Turn it off on a server where even",
                        "staff should not be spawning items.")
                .define("item", true);
        ENABLE_NICK = BUILDER
                .comment("/nick and /realname. A nickname replaces the name in chat only —",
                        "the tab list and the nameplate keep the real one, which is what stops",
                        "a nickname being a disguise. /realname is open to everyone for the",
                        "same reason.")
                .define("nick", true);
        BUILDER.pop();

        BUILDER.comment("Teleporting: every command that moves a player goes through these.")
                .push("teleport");
        TELEPORT_WARMUP = BUILDER
                .comment("Seconds a player must stand still before a queued teleport fires.",
                        "0 teleports immediately. Bypassed by standards.teleport.instant.")
                .defineInRange("warmupSeconds", 0, 0, 300);
        WARMUP_CANCEL_ON_MOVE = BUILDER
                .comment("Moving during the warmup cancels the teleport.")
                .define("cancelOnMove", true);
        WARMUP_CANCEL_ON_DAMAGE = BUILDER
                .comment("Taking damage during the warmup cancels the teleport — the anti-combat-log",
                        "half of a warmup, and the reason a warmup is worth having at all.")
                .define("cancelOnDamage", true);
        WARMUP_CANCEL_ON_WORLD_DAMAGE = BUILDER
                .comment("Whether damage NOBODY caused cancels the warmup too: falling, fire, drowning,",
                        "freezing, cactus, poison, starvation, and a thirst mod's dehydration. Off by",
                        "default, the same rule as the combat tag: a fight needs somebody to fight.",
                        "With it on, a starving or dehydrated player takes damage every few seconds",
                        "and can never finish a warmup — so can never get home to fix it.")
                .define("cancelOnWorldDamage", false);
        TELEPORT_COOLDOWN = BUILDER
                .comment("Seconds between teleports. Bypassed by standards.teleport.nocooldown.")
                .defineInRange("cooldownSeconds", 0, 0, 86_400);
        TPA_TIMEOUT = BUILDER
                .comment("Seconds a /tpa request stays open before it lapses. Both ends are told",
                        "when it does — a request that vanishes silently reads as a bug.")
                .defineInRange("tpaTimeoutSeconds", 120, 5, 3600);
        TPA_FOLLOW_TARGET = BUILDER
                .comment("Where an accepted /tpa actually lands you, when a warmup is configured.",
                        "true  - wherever they are when the countdown ends. 'Teleport to the",
                        "        player' taken literally; you end up next to them even if they",
                        "        kept walking, in whichever dimension they are in by then.",
                        "false - where they were standing when they accepted. Predictable, and",
                        "        immune to being walked somewhere unpleasant during the count.",
                        "Either way the safe-landing search still applies, so neither setting",
                        "can drop you into lava.")
                .define("tpaFollowTarget", true);
        BACK_HISTORY = BUILDER
                .comment("How many previous locations /back remembers. 1 is the classic behaviour;",
                        "more lets '/back 2' walk further up the trail.")
                .defineInRange("backHistory", 5, 1, 50);
        BACK_ON_DEATH = BUILDER
                .comment("Record the death site so /back returns to it. Needs",
                        "standards.back.ondeath, which is NOT granted by default — returning to",
                        "your corpse is a real gameplay decision, not a convenience.")
                .define("backOnDeath", true);
        SAFE_LOC_SEARCH = BUILDER
                .comment("How many blocks up/down to search for a safe landing spot before giving",
                        "up. 0 disables the safety check entirely (arrive exactly where asked).")
                .defineInRange("safeSearchRange", 16, 0, 64);
        BUILDER.pop();

        BUILDER.comment("Combat, and what it stops you doing.",
                        "A teleport is an escape hatch: /home mid-fight is not a clever play, it",
                        "is the fight not happening, and whoever was winning has no recourse.",
                        "",
                        "AN ATTACKER STARTS A TAG, NOT DAMAGE. Fall, drowning, cactus, fire and",
                        "freezing never tag anybody — a player trapped in powder snow inside a",
                        "protected claim has a teleport as their only way out, and tagging them",
                        "for the freezing shuts that too.",
                        "",
                        "Tags EXTEND, they never overwrite: tagged for 12 seconds of PvP and then",
                        "clipped by a zombie for 8, the answer is 12. Otherwise a shorter tag",
                        "would rescue the person fleeing, who is exactly who this stops.")
                .push("combat");
        COMBAT_PVP_SECONDS = BUILDER
                .comment("Seconds in combat after a player hits you, or you hit them.",
                        "Includes arrows and pets — the owner is resolved, not the projectile.",
                        "0 turns the whole PvP branch off, for a co-operative server.",
                        "Modern practice is SHORT tags. Ten to fifteen seconds, against the",
                        "thirty to sixty of the Factions era: long tags punish ordinary play, and",
                        "being unable to /home for a minute because a skeleton shot you erodes",
                        "trust in the mechanic faster than the occasional escape does.")
                .defineInRange("pvpSeconds", 12, 0, 600);
        COMBAT_PVE_SECONDS = BUILDER
                .comment("Seconds in combat after a mob hits you, or you hit one.",
                        "0 for a server where the world is not meant to trap you anywhere.")
                .defineInRange("pveSeconds", 8, 0, 600);
        COMBAT_SKILL_SECONDS = BUILDER
                .comment("Default seconds for a tag another mod applies — a curse, a summon, a",
                        "channelled ritual. Acts of war with no damage event to notice.",
                        "The caller may override it: Standards knows what a punch is worth, and",
                        "only LegendQuest knows whether a skill was a blast or a ten-second",
                        "ritual.")
                .defineInRange("skillSeconds", 10, 0, 600);
        COMBAT_PVP_BLOCKS_TELEPORT = BUILDER
                .comment("Being in PvP combat stops you teleporting.")
                .define("pvpBlocksTeleport", true);
        COMBAT_PVE_BLOCKS_TELEPORT = BUILDER
                .comment("Being in PvE combat stops you teleporting.",
                        "OFF by default, and the asymmetry is the point: on a peaceful server a",
                        "skeleton plinking you must not block /home, while a player hitting you",
                        "absolutely must. Turn it on for a survival server where running from the",
                        "world is meant to cost something.")
                .define("pveBlocksTeleport", false);
        COMBAT_SKILL_BLOCKS_TELEPORT = BUILDER
                .comment("A tag applied by another mod stops you teleporting.")
                .define("skillBlocksTeleport", true);
        COMBAT_CLEAR_ON_DEATH = BUILDER
                .comment("Dying ends the fight.",
                        "On, and it should stay on: a corpse is not in combat, and a respawning",
                        "player who cannot get home is being punished for having lost already.")
                .define("clearOnDeath", true);
        COMBAT_LOG = BUILDER
                .comment("Log every tag: who, what kind, what caused it, how long.",
                        "Off by default because it is chatty on a busy server. Turn it on the",
                        "moment you wonder why something does or does not tag — 'pvp via arrow,",
                        "owner Sablednah' is the difference between tuning and guessing.")
                .define("log", false);
        BUILDER.pop();

        BUILDER.comment("Movement.").push("movement");
        TOP_BARRIERS = BUILDER
                .comment("Blocks /top refuses to scan past. A bedrock or barrier box around a",
                        "build is deliberate protection, and a /top that steps through the roof",
                        "of one is a way into somebody's base — so the scan stops at these and",
                        "says so, rather than landing you on top of the box.",
                        "Block ids. Unknown ids are ignored, so this may safely name blocks from",
                        "a mod that is not installed. Empty the list to scan through anything.")
                .defineListAllowEmpty(java.util.List.of("topBarriers"),
                        () -> java.util.List.of("minecraft:bedrock", "minecraft:barrier"),
                        o -> o instanceof String);
        MAX_SPEED = BUILDER
                .comment("Ceiling for /speed, as a multiple of normal. Above roughly 10 the",
                        "client's movement prediction stops agreeing with the server and players",
                        "rubber-band, so the default is deliberately below where it gets silly.")
                .defineInRange("maxSpeedMultiplier", 10.0D, 1.0D, 100.0D);
        BUILDER.pop();

        BUILDER.comment("Away from keyboard.").push("afk");
        AFK_AFTER_SECONDS = BUILDER
                .comment("Idle seconds before a player is marked away automatically. 0 leaves",
                        "/afk as a purely manual marker — which in practice means one nobody sets.")
                .defineInRange("awayAfterSeconds", 300, 0, 86_400);
        AFK_KICK_SECONDS = BUILDER
                .comment("Idle seconds before a player is disconnected. 0 never kicks, which is",
                        "the default: kicking idle players is a decision about your server's",
                        "player slots, not something a utility mod should assume.",
                        "standards.afk.exempt bypasses it.")
                .defineInRange("kickAfterSeconds", 0, 0, 86_400);
        AFK_ANNOUNCE = BUILDER
                .comment("Announce going away and coming back to everyone.")
                .define("announce", true);
        BUILDER.pop();

        BUILDER.comment("Mail.").push("mail");
        MAIL_LIMIT = BUILDER
                .comment("Letters one mailbox can hold. A cap is not optional: an uncapped",
                        "mailbox is a griefing tool and a save file that grows forever.")
                .defineInRange("mailboxLimit", 50, 1, 1000);
        BUILDER.pop();

        BUILDER.comment("Chat name decoration. Other mods contribute prefixes and suffixes",
                        "through the NameDecorator API — a faction tag, a party tag, a rank from",
                        "LegendQuest — and this decides how they are assembled.")
                .push("chat");
        CHAT_FORMAT = BUILDER
                .comment("The whole line. {prefixes} {name} {suffixes} {message} are filled in;",
                        "'&' colour codes work. The default reproduces vanilla's shape, so a",
                        "server with no decorators installed sees no change at all.",
                        "Example result: [FACTION][PARTY] Lord Sablednah the noble: hello")
                .define("format", "{prefixes}{name}{suffixes}&f: {message}");
        CHAT_AFFIX_SEPARATOR = BUILDER
                .comment("Between two prefixes or two suffixes. Blank butts them together,",
                        "which is usually what you want for bracketed tags.")
                .define("affixSeparator", "");
        CHAT_ALWAYS_FORMAT = BUILDER
                .comment("Apply the format even when no decorator has anything to add. Off means",
                        "an undecorated line is left entirely alone, keeping vanilla's hover cards",
                        "and team colours — which is why off is the default.")
                .define("alwaysFormat", false);
        CHAT_GROUP_KINDS = BUILDER
                .comment("Which group kinds put a tag in chat, outermost first.",
                        "Kind ids, from whichever mods provide them — standards:group,",
                        "legendquest:party, factions:faction. Empty means no group tags at all.",
                        "Order is yours: the first listed renders furthest from the name.",
                        "A group with no short tag set is skipped rather than rendered by its",
                        "full name — [The Crimson Brotherhood] on every line is what makes people",
                        "turn this off.",
                        "Kind ids, never group names: players rename their groups, and a rename",
                        "that silently drops the styling is a bug found on somebody else's server.")
                .defineListAllowEmpty(java.util.List.of("groupTagKinds"),
                        () -> java.util.List.of("standards:group"),
                        o -> o instanceof String);
        BUILDER.pop();

        BUILDER.comment("Homes.").push("homes");
        DEFAULT_HOME_LIMIT = BUILDER
                .comment("Homes a player may set with no permissions manager installed, or with no",
                        "standards.home.limit.<n> node granted. -1 is unlimited.")
                .defineInRange("defaultLimit", 3, -1, 10_000);
        MAX_HOME_LIMIT_NODE = BUILDER
                .comment("The highest standards.home.limit.<n> node registered, since permission",
                        "nodes must be enumerated up front rather than parsed from what is granted.",
                        "Raise it if you want to grant a bigger number than this.")
                .defineInRange("maxLimitNode", 32, 1, 1_000);
        BUILDER.pop();

        BUILDER.comment("Claimed land, wherever the claims come from.").push("claims");
        PROTECT_CLAIMS_FROM_FIRE = BUILDER
                .comment("Stop fire spreading into, and destroying blocks in, claimed land.",
                        "Needs a claims provider (Factions, or any mod that registers one) to do",
                        "anything at all: with none installed nothing is claimed and fire is",
                        "entirely vanilla.",
                        "Named for the behaviour rather than its negation, so 'false' reads the",
                        "same way whichever end you approach it from.",
                        "Two things worth knowing before turning it off. Fire is the one grief that",
                        "needs no player and no mob, so a claim that stops both still burns down;",
                        "there is no event for it, which is why this is one of the mod's very few",
                        "mixins. And a side effect the owner chose deliberately: fire inside a",
                        "claim never burns out either, so a lit fireplace stays lit.",
                        "Setup-time only, like the command switches: /standards reload is messages",
                        "only, so a change here needs a restart.")
                .define("protectClaimsFromFire", true);
        BUILDER.pop();

        BUILDER.comment("The built-in economy. Standards is a fallback, not a land grab: if another",
                        "mod registers an economy provider it wins, and these settings then only",
                        "describe how money is printed.")
                .push("economy");
        STARTING_BALANCE = BUILDER
                .comment("What a brand-new account holds.")
                .defineInRange("startingBalance", 100.0D, 0.0D, 1.0E12D);
        CURRENCY_SINGULAR = BUILDER
                .comment("Used when no symbol is set: '1 credit', '25 credits'.")
                .define("currencyNameSingular", "credit");
        CURRENCY_PLURAL = BUILDER.define("currencyNamePlural", "credits");
        CURRENCY_SYMBOL = BUILDER
                .comment("Shown instead of the currency name. Blank falls back to the name, so",
                        "clearing this gives '25 credits' rather than '\u20A125'.")
                .define("currencySymbol", "\u20A1");
        CURRENCY_SYMBOL_BEFORE = BUILDER
                .comment("true gives '\u20A125', false gives '25\u20A1'. Ignored when the symbol is blank.")
                .define("currencySymbolBefore", true);
        CURRENCY_DECIMALS = BUILDER
                .comment("Decimal places shown, and the precision balances are rounded to.",
                        "0 makes the currency whole-number only, which is the default because it",
                        "is what nearly every server actually wants — fractional pennies only ever",
                        "show up in rounding complaints.")
                .defineInRange("decimals", 0, 0, 6);
        ALLOW_NEGATIVE_BALANCE = BUILDER
                .comment("Let balances go below zero (debt). Off refuses the withdrawal instead.")
                .define("allowNegative", false);
        PREFER_OWN_LEDGER = BUILDER
                .comment("Exactly one ledger holds the money — two that disagree about your balance",
                        "is worse than either alone — and by default Standards yields to any",
                        "dedicated economy mod that registers itself. Turn this on to insist on",
                        "Standards' own ledger instead, which is what you want when a modpack",
                        "drags in an economy mod you did not ask for. Needs a restart: the choice",
                        "is settled during mod construction, before any command can run.")
                .define("preferOwnLedger", false);
        BALTOP_SIZE = BUILDER
                .comment("How many accounts /baltop lists.")
                .defineInRange("baltopSize", 10, 1, 100);
        BUILDER.pop();

        BUILDER.comment("Reputation — what named groups think of a player.",
                        "Standings are created the first time something writes one; there is no",
                        "list to maintain. A quest naming 'the_hospital' makes it exist.",
                        "This is not membership (that is groups) and not one moral score (that is",
                        "a mod's own karma): the point is that the hospital and the raiders can",
                        "hold different opinions of the same player at the same time.")
                .push("reputation");
        ENABLE_REPUTATION = BUILDER
                .comment("Offer Standards' own reputation store. Off means no provider at all,",
                        "unless another mod registers one — every call then answers zero rather",
                        "than failing, so a quest mod asking about a standing still works.")
                .define("enable", true);
        PREFER_OWN_REPUTATION = BUILDER
                .comment("Exactly one store holds a standing, the same rule as the economy: two",
                        "that disagree about whether the survivors trust you is worse than either",
                        "alone. By default Standards yields to any dedicated reputation mod.",
                        "Turn this on to insist on Standards' own store instead. Needs a restart.")
                .define("preferOwn", false);
        REPUTATION_MIN = BUILDER
                .comment("Floor for a standing. The clamp is a property of this store, so a",
                        "different provider may choose a different range.")
                .defineInRange("min", -100, -1000000, 0);
        REPUTATION_MAX = BUILDER
                .comment("Ceiling for a standing.")
                .defineInRange("max", 100, 0, 1000000);
        REPUTATION_LOG = BUILDER
                .comment("Log every change that actually moved a standing, with its reason.",
                        "Worth having on while a quest pack is being written: a reward that fires",
                        "twice and a reward that fires never look identical from in game.")
                .define("log", false);
        REPTOP_SIZE = BUILDER
                .comment("How many players /rep top lists.")
                .defineInRange("repTopSize", 10, 1, 100);
        REPUTATION_BANDS = BUILDER
                .comment("Names for ranges, so a message can say a word rather than a number.",
                        "Each entry is 'threshold:name' and applies from that value upwards.",
                        "Display only: the number is the fact, and nothing branches on the name.",
                        "That is deliberate — a quest that keyed off 'friendly' would break the",
                        "day an owner renamed it, so a quest needing a threshold states the",
                        "threshold. Set this to an empty list to show bare numbers everywhere.")
                .defineList("bands",
                        java.util.List.of("-100:hostile", "-40:wary", "-10:uneasy",
                                "10:neutral", "40:friendly", "80:trusted"),
                        o -> o instanceof String str && str.matches("-?\\d+:.+"));
        REPUTATION_STANDING_BANDS = BUILDER
                .comment("Per-standing overrides for the words above, as 'standing/threshold:name'.",
                        "A standing named here takes its bands ENTIRELY from these lines rather",
                        "than merging with the defaults — merging would mean an owner could not",
                        "remove a band, only add one, and half-overridden ladders read as bugs.",
                        "Empty by default, which means every standing uses the same words.",
                        "  Example: the_hospital/-100:blacklisted, the_hospital/50:on the rota")
                .defineList("standingBands", java.util.List.of(),
                        o -> o instanceof String str && str.matches("[^/]+/-?\\d+:.+"));
        BUILDER.pop();

        BUILDER.comment("Nicknames.").push("nick");
        NICK_MAX_LENGTH = BUILDER
                .comment("Longest a nickname may be, counted AFTER colour codes are removed",
                        "so '&c&lBob' costs three characters rather than seven. A name is read",
                        "on every line its owner speaks; long ones are what make people turn",
                        "chat prefixes off.")
                .defineInRange("maxLength", 16, 1, 64);
        NICK_PREFIX = BUILDER
                .comment("Marker put in front of a nickname in chat, so a reader can tell a",
                        "chosen name from a real one at a glance. EssentialsX uses '~' and",
                        "server populations already read it that way.",
                        "Blank removes it — which makes nicknames indistinguishable from real",
                        "names in chat, so /realname becomes the only way to tell. Fine on a",
                        "roleplay server, a poor idea on a public one.")
                .define("prefix", "~");
        BUILDER.pop();

        BUILDER.comment("The built-in permission handler: groups and grants for a server with no",
                        "permissions mod.",
                        "",
                        "IT IS OFF UNLESS YOU CHOOSE IT: set enabled = true below. (On Forge",
                        "this choice lives in forge-server.toml; Fabric has no such setting,",
                        "so on Fabric it is here.) Leave it off and LuckPerms, or whatever else",
                        "you run, is untouched, and /rank is not registered at all.",
                        "",
                        "Nothing below has any effect until then.")
                .push("permissions");
        // FABRIC LINE ONLY. The NeoForge lines have no such key, deliberately (decision 13): there
        // the owner picks the handler in neoforge-server.toml and a second switch here would be an
        // arbitration layer. Fabric's permission API has no selector at all, so without this the
        // choice would be ours, made silently, which is the thing decision 13 refuses.
        PERMISSION_HANDLER_ENABLED = BUILDER
                .comment("Answer permission checks from Standards' own groups and grants.",
                        "Off by default, as on NeoForge. Do not turn it on alongside LuckPerms:",
                        "two managers both answering is worse than either alone.")
                .define("enabled", false);
        DEFAULT_PERMISSION_GROUP = BUILDER
                .comment("The group everybody is in without being put there, checked last of all.",
                        "This is how you grant something to every player at once. It does not have",
                        "to exist; if there is no group by this name the step is simply skipped.",
                        "Blank turns the idea off entirely.")
                .define("defaultGroup", "default");
        PUBLISH_PERMISSION_ROLES = BUILDER
                .comment("Publish permission groups through the groups API as 'standards:role',",
                        "so other mods can see who is a moderator and so a group can carry a chat",
                        "tag. Add standards:role to chat.groupTagKinds to render the tag.",
                        "This is the half LuckPerms cannot do — its groups are a permissions",
                        "concept and nothing else on the server can ask about them.",
                        "Harmless when the handler is not active: the groups are simply empty.")
                .define("publishAsGroups", true);
        STARTING_GROUP = BUILDER
                .comment("Group a brand new player is put into on their first login. Blank for",
                        "none, which is the default.",
                        "",
                        "NOT the same as defaultGroup above. That one is consulted last for",
                        "everybody and nobody is a member of it; this one is real membership a",
                        "player can be promoted OUT of, which is what a guest ladder needs.",
                        "The group must exist — /rank group guest create — or nothing happens.")
                .define("startingGroup", "");
        ENABLE_PROMOTIONS = BUILDER
                .comment("Move players up the rules below automatically.")
                .define("promote", true);
        PROMOTIONS = BUILDER
                .comment("Automatic promotions, one rule per line:",
                        "",
                        "  guest -> regular after 24h            wall clock since first seen",
                        "  guest -> regular after 2h played      online and NOT away",
                        "  guest -> regular after 24h and 2h played    both must pass",
                        "",
                        "The two clocks answer different questions. Real time asks for patience —",
                        "a few minutes is enough to lose the fly-by griefer who is somewhere else",
                        "by now — and costs a new player nothing. Played time asks them to have",
                        "actually done something, and is counted only while they are not AFK,",
                        "unlike Minecraft's own play-time statistic which happily counts a player",
                        "idling in a corner all night.",
                        "",
                        "Durations use the same format as /tempban: 90m, 36h, 2w.",
                        "A player moves at most one rung per minute, so somebody returning after a",
                        "year climbs the ladder visibly rather than in one tick.",
                        "",
                        "REQUIRES Standards' own permission handler — these move players between",
                        "its groups. Under LuckPerms the server says so at startup and does",
                        "nothing; LuckPerms has 'tracks' for the same job.")
                .defineListAllowEmpty(java.util.List.of("promotions"),
                        () -> java.util.List.of(),
                        o -> o instanceof String);
        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private StandardsConfig() {}
}
