# CLAUDE.md

Guidance for Claude Code (claude.ai/code) when working in this repository.

## What this is

**Standards** — a server-utility mod for NeoForge, Forge and Fabric: the commands every server ends up needing
(`/fly`, `/god`, `/top`, `/back`, `/home`, `/warp`, `/tpa`, …) plus a built-in economy with a
provider API other mods drive.

Yes, another essentials package. That is the joke in the name — see
[xkcd 927](https://xkcd.com/927/), and the tagline: *do you have Standards?*

It exists because the incumbents have specific, fixable flaws: FTB Essentials has no `/top`, and
both it and EssentialsX make `/fly` and `/god` pure toggles with no explicit `on`/`off`, which
makes them unusable from a command block, a datapack, or a LegendQuest skill. **Everything in this
mod follows from taking those two complaints seriously.**

**The generic mod id is a settled decision, not an oversight.** It was raised with the owner and
kept: the id is what admins type all day (`standards.home.limit.5` beats
`sablecraft_standards.home.limit.5`), and the ambiguity is the joke. `mod_name` carries the full
*SableCraft Standards* because the mods list is the one place a bare "Standards" genuinely
confuses. Don't re-litigate it.

Inspired by [Essentials](https://dev.bukkit.org/projects/essentials) / EssentialsX and FTB
Essentials, but **no code is copied from either** — read them for intent, then build it better.
That is a standing instruction from the owner, not a licensing constraint.

| | |
|---|---|
| Minecraft | 1.20.1, 1.21.1, 1.21.11, 26.1, 26.2, 26.3 — see *Twelve lines* below |
| Loader | NeoForge (Forge on 1.20.1), and Fabric on every version |
| Java | 17 on 1.20.1, 21 on 1.21.x, 25 on 26.x |
| Build | Gradle + ModDevGradle on NeoForge/Forge, Loom on Fabric; exact versions in each branch's `gradle.properties` |
| Licence | MIT (all original work) |
| Mod id | `standards`, package `com.sablednah.standards` |
| Display name | **SableCraft Standards** (`mod_name`); everyone says *Standards* |

**Standards drives a sibling build.** `../Factions-ReForged` is a separate mod, a separate repo and
a separate release, but `settings.gradle` includes it as `:factions` and the dev server loads both —
testing a faction mod without the mod it hard-depends on proves nothing. It is the first real
consumer of the groups, claims, chat-router and economy seams, and it found bugs in all of them.
`./deploy.sh` ships both, because a new Standards beside an old Factions starts and *then*
misbehaves somewhere unrelated.

This is the **fifth** mod in the series. `../MobHealth-Forge` is the canonical template,
`../LegendQuest-ReForged` is the closest architectural relative (commands, permissions, messages,
optional client), `../CityWorld-ReForged/PORTING.md` is the richest source of verified 1.21.11 API
notes, and `../ZombieMod/ZombieMod/CLAUDE.md` has the hardest-won networking lessons. **Read those
before inventing anything.**

## Twelve lines, one branch each

| Minecraft | NeoForge / Forge | Fabric |
|---|---|---|
| 1.21.11 | `main` | `mc1.21.11-fabric` |
| 26.1 / 26.2 / 26.3 | `mc26.1` / `mc26.2` / `mc26.3` | `mc26.1-fabric` / `mc26.2-fabric` / `mc26.3-fabric` |
| 1.21.1 | `mc1.21.1` | `mc1.21.1-fabric` |
| 1.20.1 | `mc1.20.1` (**Forge** 47) | `mc1.20.1-fabric` |

The main checkout sits on `mc26.2`; every other branch has a worktree at
`../SableCraft-Standards-worktrees/<branch>`. `CROSS-VERSION.md` holds what differs between them.
**This file and every other `.md` are identical on all twelve**, so write them for all of them: where
a fact belongs to one line, name the line.

- **Write it once, cherry-pick it to the rest, self-test every one.** The Minecraft differences that
  bite are small and silent; a green line says nothing about the next.
- **Factions is on all twelve too, under the same branch names** (ported 2026-12-16). Its worktrees
  are at `../Factions-ReForged-worktrees/<branch>` and `settings.gradle` picks the one named after
  the Standards worktree it is in; the main checkout uses `../Factions-ReForged`. With neither there,
  Standards builds alone. Keep the two main checkouts on the same branch.
- ⚠ **A green self-test on a new line has never drawn anything.** Factions' solid border passed 273
  checks on 1.21.1 and 1.20.1 while being drawn twelve blocks underground. Run
  `_tools/fac-look-all.sh` on Vivo and look at the pictures.
- **The notes below were written on NeoForge and mostly hold everywhere.** On Fabric the loader layer
  is `platform/` (permissions, and `FabricHooks`, where the Fabric-only mixins hand off) instead of
  NeoForge's events. On 1.20.1 and 1.21.1 some of the API named here does not exist yet.

## Build & run

No system Java. Borrow the portable JDK from the first mod in the series:

```bash
export JAVA_HOME=/mnt/d/Repos/sable/MobHealth-Forge/tools/jdk21   # 1.21.x, and 1.20.1 Fabric
#                /mnt/d/Repos/sable/MobHealth-Forge/tools/jdk25      26.x
#                /mnt/d/Repos/sable/CityWorld-ReForged/tools/jdk17   1.20.1 Forge
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew compileJava             # fast inner loop
./gradlew build                   # -> build/libs/standards-<version>+mc<mcver>.jar
./gradlew runServer               # headless dedicated server; the port differs per line
./gradlew runServer -Pselftest    # the same, running SelfTest on ServerStartedEvent
./gradlew runSelfTest             # FABRIC: the self-test against the shipped, remapped jar
./scripts/selftest.sh             # either, with a verdict and an exit code; stops only its own server
./gradlew runClient               # dev client (needs a display)
./gradlew runClientBuddy          # a second client, 'TestBuddy', auto-connecting to the dev server
./deploy.sh                       # build + copy into the CurseForge test instance
```

- ⚠ **`dev_server_port=25569` in `gradle.properties` is the CLIENT's target, not the server's
  port.** It is baked into `runClientBuddy`/`runClientThird` as
  `--quickPlayMultiplayer 127.0.0.1:25569`. The server's actual port comes from
  `run/server.properties`, which is **gitignored** — so it is set by hand per checkout and drifts.
  On this desktop the two disagree today: `server-port=25565` while the clients quick-play to
  25569, which means auto-join has silently never worked here. The symptom is a client that starts,
  joins nothing, and looks like broken quick-play rather than a wrong number. **Set them to match
  when you create a `run/`.** (Found by LegendQuest while checking a port table across every repo;
  only Standards, Cast and Chronicler declare a `dev_server_port` at all.)
- **25569 was chosen** so it cannot collide with a CityWorld `runServer` (25565) or a ZombieMod one
  (25567). **Kill the previous `runServer` before
  starting another** — a lingering one holds the port and the clash surfaces as
  `bind(..) failed: Address already in use` → `Failed to initialize server` → a crash report, which
  reads like a code fault and is not one.
  - ⚠ `pkill -f "gradlew runServer"` **kills the shell you type it in**, because the pattern
    matches your own command line. Match on something narrower, or use the harness's background
    task controls.
  - ⚠ **And narrower means the repo path, not `fml.modFolders`.** That pattern matches *every*
    NeoForge dev server on the machine, and the sibling mods are routinely running their own —
    a CityWorld `runServer` was live during this session and sat one PID away from being killed
    by a `| head -1`. Match the classes directory:

    ```bash
    ps -eo pid,etime,args | grep "[f]ml.modFolders" | grep "SableCraft-Standards/build/classes"
    ```

    Killing somebody else's dev server is quiet — it looks like their session crashed, in a
    terminal you are not watching.
- `-D` on the `gradlew` command line sets the property on **Gradle's** JVM, not the forked server.
  That is why `-Pselftest` exists — it is translated into a `systemProperty` on the run in
  `build.gradle`. A `-Dstandards.selftest=true` looks like the test silently not running.
- Versions and metadata live in `gradle.properties` and expand into
  `src/main/templates/META-INF/neoforge.mods.toml` at build time. **Never edit a generated
  mods.toml.**
- The jar carries its Minecraft version (`standards-1.0.0+mc1.21.11.jar`); the version *inside*
  `neoforge.mods.toml` stays a plain `1.0.0`. See `CROSS-VERSION.md`.

## Verifying changes: `SelfTest`

`./gradlew runServer -Pselftest` runs `neoforge/SelfTest` on `ServerStartedEvent` and logs a
pass/fail block. Gradle cannot pipe stdin to a dev server console, so this is the *only* headless
route to "does the command actually work", and it earned its keep on the very first run by catching
a static-initialisation-order crash.

**On Fabric, `SELFTEST_TASK=runSelfTest ./scripts/selftest.sh` is the one that counts.** It runs the
remapped jar on Fabric's real loader; `runServer` runs development names from the classes directory
and cannot see a remap or nesting fault. (The reverse also happened: a dependency that had dragged in
the wrong Fabric API broke only the dev server.)

Rules it keeps, all learned next door:

- **Parse *and* execute.** `dispatcher.parse(...)` alone proves nothing — check
  `getExceptions()`, `getReader().canRead()` *and* that the parse reached an executable node.
- **Test both directions.** A tree that matches anything passes every positive assertion. There is
  a deliberate `fly sideways backwards` check that must *fail* to parse.
- **Force-load the chunk before reading blocks.** An unloaded chunk answers with defaults, and a
  probe that skips this proves nothing about the world it thinks it is reading.
- **Call the real code.** A probe that re-derives the logic it is testing is testing the duplicate.

Add checks here rather than writing throwaway probes.

## The decisions everything else follows from

### 1. `Toggle` — the tri-state

`core/Toggle` is three enum constants and it is the reason the mod exists. Every switch command
(`/fly`, `/god`, and everything added later) is built by `commands/SwitchCommand.build(...)` and
therefore accepts `on` / `off` / `toggle`, with and without a target:

```
/fly            /fly on            /fly @a on
/god Steve      /god Steve off
```

**Never add a switch command that is toggle-only.** A human typing `/fly` wants a toggle; a skill
that wants flight *on* for twenty seconds and *off* afterwards needs the explicit form, and a
toggle in that position is a coin flip that grounds the player mid-air half the time.

The target is `EntityArgument.players()`, not `player()`, so selectors work. Brigadier tries
literals before arguments, so a player literally named `on` cannot be targeted as `/fly on` — a
trade worth making, documented in `SwitchCommand`.

### 2. Server-authoritative — vanilla clients get everything

Every command works for an unmodified client. `network/StandardsNetwork` exists and is
deliberately **empty**; nothing in it may ever become load-bearing.

When payloads *are* added: **every clientbound send goes through `neoforge/Net.sendIfAble`.**
`PayloadRegistrar.optional()` makes the *handshake* tolerant; it does **not** make sends
droppable. `PacketDistributor.sendToPlayer` throws synchronously on the server thread for a payload
the receiver never negotiated, and from a login handler that takes vanilla's login flow with it and
kicks the player with "Invalid player data". Channels are agreed during the configuration phase, so
there is no later event that helps — guard permanently. (LegendQuest found this the hard way;
ZombieMod re-found it.)

### 3. Flight is an attribute, mirrored to the ability flag

`StandardsEvents.applySwitches` grants flight with a modifier on NeoForge's
`NeoForgeMod.CREATIVE_FLIGHT` attribute, **not** by writing `abilities.mayfly` — which NeoForge has
deprecated precisely because it is one boolean many mods want to own, so whoever writes `false`
last takes flight from everyone else's feature.

**But the attribute alone is not enough for us**, and this trap is specific to server-side mods:
`ClientboundPlayerAbilitiesPacket` is constructed from `abilities.mayfly` directly, so a vanilla
client is never told about the attribute. The server accepts it flying while its own client refuses
to leave the ground. So the attribute is the source of truth and `mayfly` is written as a derived
cache of it, purely so the packet carries the right answer.

Related: **Minecraft rebuilds ability flags on respawn, dimension change and game-mode change.**
`applySwitches` is called from all three. `PlayerChangeGameModeEvent` fires *before* the change, so
the re-apply is deferred with `server.execute(...)`.

### 4. Exactly one ledger holds the money

`api/economy/` is the stable surface other mods compile against. `Economy` is the facade; providers
register with a priority and **the highest one wins outright**.

Do not make this additive. A bounty *payer* can sensibly be additive (ZombieMod pays an economy
*and* tallies a scoreboard — two different rewards), but a provider answers "what is my balance",
and two ledgers disagreeing about that is worse than either alone.

Standards registers itself at `BUILTIN_PRIORITY` (**negative**), so a dedicated economy mod
displaces it without either side knowing the other exists. `economy.preferOwnLedger` flips that.

Registration happens on `FMLCommonSetupEvent`, not in the mod constructor — the priority is a
config value and config is not loaded while mods are still being constructed.

### 5. Where state lives

| Where | What | Why |
|---|---|---|
| `StandardsData` (SavedData, overworld) | homes, warps, spawn, balances, name cache | **Offline access.** `/eco give` a sleeping player, `/baltop`, admin home cleanup — all questions about someone not online, and player attachments are not loaded then. |
| `Playtime` (SavedData, overworld; `standards/playtime.dat` on 26.x, `data/standards_playtime.dat` before) | active minutes per player | **Its write rate.** Promotions add a minute per player per minute, which kept `StandardsData` permanently dirty and re-encoded every home and balance each autosave. Reached only through `StandardsData`'s playtime methods; a pre-split save's `playedMinutes` is adopted on first open (larger wins). |
| `PlayerState` (attachment, `copyOnDeath`) | fly/god flags, the `/back` trail | Belongs to the player and must survive death — `copyOnDeath` is the entire point of `/back`. |
| static maps in the owning service | teleport warmups, cooldowns, (later) tpa requests | A pending teleport or a cooldown that survives a restart is worse than losing it. |

### 6. Text is resolved server-side

`neoforge/Lang` holds every player-facing string, written to `config/standards/messages.yml` on
first run and merged thereafter. **Not vanilla translatable components** — a vanilla client does
not carry our lang file and would see raw keys.

**The merge is the load-bearing half, and it did not exist until it was measured.** `load()` used
to write the file only when it was *absent*, so every key added after a server's first run was
missing from that server's file forever — 146 of the catalogue's 222 on this dev world. `get()`
falls back to `DEFAULTS`, so nothing looked broken; the strings just could not be customised, with
nothing to say they existed. Found by asking whether `/me` could be italic.

Merging safely needs `messages.known` beside it, because the file's own header invites you to trim
it to just your changes — so "absent from the file" cannot mean "new", or every restart would
undo the trimming. New means *never offered to this installation*. There is no guard for an empty
seen-set: a server upgrading from before the bookkeeping has no record, and re-offering keys once
beats never offering them, because the same run marks everything seen.

`{term.*}` keys let an owner re-skin vocabulary wholesale (a server whose currency is credits sets
one key and every message follows). `&` colour codes are converted to `§` in exactly one place,
`Feedback.colored`. Add a key to the catalogue for anything a player can see; a hardcoded string
is a bug.

### 7. Config switches unregister, they do not refuse

A command that is off in config is **not registered with the dispatcher**. A greyed-out
tab-complete entry for something the server will never run is a lie the player discovers by trying
it, and a modpack that already ships a homes mod wants ours absent, not arguing. Consequence:
`/standards reload` reloads **messages only**, and says so.

### 8. A teleport narrates itself to everyone waiting on it

Watched-on-streams failure, and the reason `Teleports.Watcher` exists: with a warmup configured,
the classic `/tpa` is accepted and then **nothing observable happens for five seconds**. The
requester does not know they were accepted. The acceptor does not know anyone is coming. Both
re-run the command.

So every warmed teleport now:

- shows the traveller a **ticking action-bar countdown** (the action bar, not chat — it is already
  the transient-status line and it does not bury chat under five identical messages);
- tells any **watcher** the moment it is accepted, when it lands, and when it is cancelled *with
  the reason* — a bare "they did not make it" invites an identical second attempt.

`Watcher` is a callback rather than a UUID field so `Teleports` stays ignorant of `/tpa`. Any
future command with a second interested party (`/tpahere`, a shop delivery, a GM summon) gets the
same narration for free.

The other classic bug in this feature is direction: **`/tpahere` accepted moves the acceptor**, not
the requester. `Request.traveller()`/`host()` own that, and `SelfTest` asserts both directions —
it is invisible until two real people try it, at which point one of them is somewhere they never
asked to be.

### 9. Eight mixins: six hide a player, two stop fire crossing a claim line

`ServerPlayerVanishMixin` injects into `ServerPlayer.broadcastToPlayer`, which is the question
vanilla's own entity tracker asks every pass:

```java
boolean flag = inRange && this.entity.broadcastToPlayer(viewer) && chunkTracked;
if (flag) { addPairing(viewer); } else { removePlayer(viewer); }
```

Answering `false` there gets unpair-on-vanish, re-pair-on-unvanish, chunk loads, dimension changes
and view-distance handling for free. It is the same lever spectator mode pulls two lines below.

The rejected alternative was packets — `ClientboundRemoveEntitiesPacket` to everyone, re-fired on
`PlayerEvent.StartTracking`. That leaves the tracker believing the pairing exists (so it keeps
streaming movement packets), flickers on re-track, and requires reimplementing every correctness
case by hand. `StartTracking` is not cancellable, so it can only undo, never prevent.

**Mixins are the mod's most version-fragile surface — treat them as such.** `defaultRequire: 1` makes a
non-applying mixin fail loudly; without it, vanish would silently stop hiding anyone and look like
a permissions bug.

**There are eight now, and the bar did not move — each one had to clear it.** Six for `/vanish`
(`ServerPlayer.broadcastToPlayer`, `LivingEntity.isPushable`, and since 1.13.4
`LivingEntity.makeWaypointConnectionWith` for the locator bar, the join and leave broadcasts in
`PlayerList.placeNewPlayer` and `ServerGamePacketListenerImpl.removePlayerFromWorld`, and
`AbstractArrow.playerTouch`) and two for fire in claimed land
(`ServerLevel.canSpreadFireAround`, and `FireBlock`'s `checkBurnOut` plus `getIgniteOdds`). The fire
pair earned it the same way vanish did: **there is no event**. Fire consuming a block is not a
player break, so `BreakBlockEvent` — which is player-only — never fires; `FireBlock.checkBurnOut` is
private with no NeoForge hook patched into it; and `EntityMobGriefingEvent` needs an entity that
spreading fire does not have. Every alternative was a worse mixin or a guess.

That is the count on 1.21.11 and 26.x NeoForge. 1.21.1 and 1.20.1 have neither the locator bar nor
`canSpreadFireAround`, so two fewer; the Fabric lines add their own under `mixin/fabric/`, standing in
for NeoForge events Fabric does not fire.

The rule that replaces "don't add a second" is the one all of them actually share: **a mixin needs a
question vanilla already asks and no event exposes.** Anything else is a mixin because reaching for
one was easier than looking.

**The mixin touches `core/VanishGate` and nothing else, and that is load-bearing.** A mixin runs
during class transformation, so everything it references loads right then — along with everything
*that* references. The first version called into `Vanish`, which pulls in `StandardsPermissions`,
NeoForge's `PermissionAPI` and the mod config, all while `ServerPlayer` was mid-transform. It
worked, and it was luck; the failure mode is a `MixinTransformerError` that kills the server before
any mod initialises, with a stack trace pointing at whatever vanilla class happened to trigger the
transform. `VanishGate` imports nothing but `java.util`, holds the vanished set, and takes a
predicate that `Vanish.install()` registers at setup. **Keep it dependency-free.**

`VanishGate.hidden` is called from inside the tracker for every player pair every pass, so it opens
with an `isEmpty()` check — the feature costs nothing on a server where nobody uses it.

**Where the line sits, decided by testing rather than by rule.** A vanished player is hidden; the
*world's* reactions to them are not. A chest they open still animates, and that is deliberate —
suppressing it would mean suppressing the sound, the particles and every other second-order effect,
and there is no end to that list.

⚠ **Every Minecraft release can add a new way to be noticed, and vanish is never told.** The entity
tracker, the tab list and the locator bar are three separate systems; 1.21.6 added the third, and in
every release until 1.13.4 a dot above everyone's hotbar followed vanished staff across the map. It
was found in the background of a screenshot taken to check something else. On each new version, ask
what now shows one player to another.

But **item pickup is on the other side of the line**, because it is not an act they chose: you walk
past an arrow and it is gone from everyone's screen with nobody standing there. That gives you away
as surely as being seen, and it also means hidden staff quietly collect the loot from a fight they
were only watching. `vanish.vanishPickup` defaults to `false`.

Note the config is named for the behaviour rather than its negation — `vanishPickup = false` rather
than `vanishNoPickup = true` — so "off" means the same thing whichever end you approach it from. A
negated boolean is a coin flip every time somebody reads it.

### 10. Taking a command back off vanilla

`/msg` is vanilla's, and `/tell` and `/w` are **redirects** to its node. That defeats the obvious
approach twice: a redirect node ignores children merged into it, and an extra argument beside
vanilla's loses the race because brigadier tries children in insertion order. The first version of
`MessageCommands` did both — and `/msg` still "passed" the self-test, because *vanilla's* node was
executing. Mutes and ignores would have leaked straight through.

The way in is brigadier's merge rule: `CommandNode.addChild` **replaces the command** when merging a
node of the same name. So re-register vanilla's exact tree — same literal, same argument names,
same argument types (`targets` as `players()`, `message` as `MessageArgument`) — with our
`executes`. Ours wins, and `/tell` and `/w` inherit it because they point at that same node.

Two consequences worth remembering:

- **Do not register `/tell` or `/w` yourself.** Merging children into a redirect node silently does
  nothing.
- **When testing a redirected command, `getContext().getCommand()` is always null.** The command
  lives in the child context; use `getContext().getLastChild().getCommand()`. `SelfTest.boundCommand`
  exists for exactly this, and the test asserts the bound command is *ours*, not merely that
  something is executable.

### 11. Chat decoration is additive; the economy is not

`api/chat/` is the third seam, after the economy and the player switches, and the mod is clearly
converging on that shape: Standards owns a meeting point, other mods contribute.

But note the difference in kind, because the two look alike and behave oppositely. **Exactly one**
economy provider holds the money — a balance is a single fact, and two ledgers disagreeing is worse
than either. **Every** chat decorator gets a turn — a name can carry a faction tag and a party tag
and a rank without contradiction.

The ordering rule is one sentence: **priority is closeness to the name.** Prefixes render
lowest-priority-leftmost; suffixes mirror it, highest priority nearest the name. That is what lets
`[FACTION][PARTY] Lord Sablednah the noble` come out right with nobody coordinating. `SelfTest`
asserts both sides, because getting it backwards on one side only looks fine until a second mod
registers.

### 12. Every command lives at its plain name

`/home`, never `/standards home`. Muscle memory is the product. `/standards` is for administering
the mod itself and nothing else lives under it.

### 13. The permission handler is a registrant, not an arbitrator

`neoforge/permissions/` ships `StandardsPermissionHandler`, and the thing to keep straight is that
**NeoForge's `PermissionAPI` is already the Vault here.** Handlers register at
`PermissionGatherEvent.Handler`; the owner names the active one in `neoforge-server.toml`. It is an
explicit setting, not a priority contest, and it is not contested. So Standards offers one more
handler and never arbitrates. Do not add a config switch of our own beside NeoForge's — that would
be the arbitration layer this deliberately refuses to build.

Three consequences that are easy to get wrong:

- **The resolver is pure.** `core/PermissionRules` imports `java.util` and nothing else, so the
  self-test exercises the real decision logic against fixtures rather than a duplicate. Scopes
  arrive as *tiers*, nearest the player first, and the first tier that says anything wins — which
  makes "a deny on the player beats everything" and "a deny in a group beats its parent" one rule.
- **`/perm` and `/rank` are registered always and visible almost never.** Their `requires()` checks
  `StandardsPermissionHandler.isActive()`, evaluated **per source, not at registration**: commands
  are built while the level loads and the handler is not chosen until `handleServerStarting`, so a
  registration-time check sees "not us" on every server and hides the tree forever.
- **The store is `SavedData`, not an attachment**, for the same reason as homes and balances —
  `getOfflinePermission` is most of what an admin actually does.

The payoff is `PermissionRoles`: a permission group is published through the groups seam as
`standards:role`, so one edit grants nodes *and* a chat tag *and* cross-mod visibility. LuckPerms
cannot do that half, and it is the reason to build this rather than a smaller copy of LuckPerms.

**Two traps, both found by driving it over RCON and neither reachable by the self-test as written:**

- ⚠ **Brigadier's `word()` accepts letters, digits and `_.+-` and nothing else.** It has now cost
  two features, so treat it as a rule rather than an anecdote: **any argument that can contain
  punctuation must not be `word()`.**

  - `standards.home.*` was *unparseable*, so the permission wildcards were proved correct by the
    self-test and could not be typed by a human.
  - `/nick &cBob` was *unparseable*, so `standards.nick.color` gated colour codes nobody could
    enter.

  Both errors read "Expected whitespace to end one argument", which names nothing and looks like
  the typist's mistake. Both are fixed the same way: a `greedyString`, split in code, with the
  extra rule (`one word`, `optional true/false`) enforced there so the message can say what is
  actually wrong. `string()` needs the value quoted and nobody quotes a permission node or a
  nickname; a custom `ArgumentType` needs registering with `ArgumentTypeInfos` to survive being
  sent to a client.

  **Neither was reachable by the self-test as written**, because both tested the *logic* while
  nothing had ever managed to enter the input. Ask of any new argument: what characters can a real
  value contain, and does `word()` accept them?
- ⚠ **LuckPerms owns `/perm`**, as an alias of `/luckperms`, along with `perms`, `permission`,
  `permissions` and `lp`. With LuckPerms installed but ours selected, the literals merge: our
  subcommands work and a bare `/perm` runs LuckPerms' help — invisibly, since LuckPerms' output
  never reaches RCON. Hence `/rank`, registered as its own tree.

And one thing that is *not* true, despite what the bytecode suggests: **LuckPerms does not force
itself.** It claims the slot only when the config still names `neoforge:default_handler`. Set
`standards:permissions` explicitly and ours wins with LuckPerms sitting there registered and
unused — verified both ways on the dev server.

**A third trap, and it needed two clients** — it belongs to the *other* bug family, the one where
the server is right and the client was never told:

- ⚠ **A newly granted command renders red.** The server re-evaluates `requires()` on every command
  it parses, so a grant works immediately — a real non-op granted `standards.craft` got a crafting
  table with no reconnect. But the client holds a copy of the command tree, sent once on join, and
  uses it for tab-complete and for colouring the line as it is typed. So the player is told they
  have the command, types it, sees red *"unknown command"*, and reports it broken. Almost nobody
  presses enter through a red line.

  `PermissionCommands.refresh` resends the tree on every edit — `server.getCommands().sendCommands(player)`
  — to the one player for a user edit, to everyone for a group edit.

  **The residue that looks like the fix failing:** the client repaints a line when its *text*
  changes, not when a tree arrives. A line already sitting in the chat box keeps its red until
  touched. Watched directly: a granted `/anvil` stayed red, then went white on one
  backspace-and-retype. Nothing server-side prompts a repaint — do not "fix" it again.

**Incidental, and worth keeping:** the two-client run also exercised `SwitchCommand`'s off-ramp
rule with a genuine non-op for the first time. TestThird could turn god mode **off** without
holding `standards.god`, and could not turn it back on. That asymmetry is deliberate — switches
persist across a logout, so gating the off-ramp behind the same node leaves a player stuck
invulnerable forever the moment their permission changes — and it had only ever been reasoned
about, never watched.

## 1.21.11 API notes (verified against the decompiled sources, not guessed)

Extract them once with:

```bash
mkdir -p .apisrc && cd .apisrc
unzip -oq ../build/moddev/artifacts/neoforge-21.11.42-sources.jar 'net/neoforged/**'
```

- `ResourceLocation` → **`net.minecraft.resources.Identifier`**;
  `ResourceKey.location()` → `identifier()`.
- **`ServerPlayer.server` is private** and there is no `serverLevel()`. Use
  `player.level()` (which returns `ServerLevel` on `ServerPlayer`) and `player.level().getServer()`.
- **Permissions were reworked.** `Commands.LEVEL_GAMEMASTERS` is a `PermissionCheck`, not an int.
  `player.hasPermissions(n)` is gone; use `Commands.LEVEL_GAMEMASTERS.check(player.permissions())`
  for a player, or `Commands.hasPermission(LEVEL).test(source)` for a source.
- **World spawn moved.** No `getSharedSpawnPos()`; it is
  `level.getRespawnData().globalPos().pos()` (a `LevelData.RespawnData` record).
- `Abilities.mayfly` is **deprecated** — see decision 3 above.
- `ServerPlayer.teleportTo(ServerLevel, x, y, z, Set<Relative>, yaw, pitch, boolean setCamera)`.
- `SavedDataType<>(String id, Supplier<T>, Codec<T>, @Nullable DataFixTypes)`; fetch with
  `server.overworld().getDataStorage().computeIfAbsent(TYPE)`.
- `AttributeModifier` is a **record** `(Identifier id, double amount, Operation)`;
  `AttributeInstance.removeModifier(Identifier)` and `addTransientModifier(...)`.
- `CompoundTag` getters return `Optional`.

## The second machine, and the thing it can do that Windows cannot

`ssh -i ~/.ssh/vivo_ed25519 sable@192.168.4.105` — "Vivo", an 8-core/18GB Ubuntu laptop beside the
desktop, set up by the LegendQuest session. Its own write-up is `~/dev/README.md` **on that machine**
and is the authority; this is only what Standards needs.

> ⚠ **The address moves.** It is the router's DHCP lease, not a setting on the laptop, and "fixed" has
> been wrong before: `.7.102`, `.7.105`, `.7.246`, and `192.168.4.105` since 2026-12-14. If it stops
> answering, ask the owner or the router rather than editing the laptop; the host key does not change.

**The point is not spare capacity, it is that a client can be driven.** On Windows,
`SetForegroundWindow` is refused to a background process and `PostMessage` does not reach GLFW, so
synthetic keystrokes land in whatever window the owner is actually using — a client here cannot be
automated at all. On Vivo the client runs on a private `Xvfb` display where nothing competes for
focus and `xdotool` owns it completely.

That converts most of the "needs a person" list into something checkable. Verified there on
2026-09-10, unattended: the faction pane opening on the left with the inventory shifted, the members
tab with twenty seeded members, the ▲▼✕ row buttons landing on their rows, a sixteen-character name
not clipping, and **the scrollbar dragged with `mousedown`/`mousemove`/`mouseup`** — which had never
been exercised anywhere.

```bash
~/dev/std-leaks.sh <rig> …         # two clients, unattended: is a vanished player given away?
~/dev/xstart.sh :9                 # Xvfb, display 9 is Standards' claim
~/dev/std-server.sh [-Pselftest]   # gradlew runServer, port 25569
~/dev/std-client.sh                # gradlew runClientBuddy on :9, auto-joins
DISPLAY=:9 xdotool key t; xdotool type "/f panel"; xdotool key Return
import -window root /tmp/shot.png  # then scp it back
```

Three things it cost, each worth knowing once:

- ⚠ **`gradlew` was committed 100644 and a clone could not build.** `/mnt/d` is drvfs and cannot
  represent the mode, so git never noticed here. Fixed — but the class of bug is the lesson: this
  repo builds on one filesystem that cannot express some of its own defects.

  It recurred: `deploy.sh` was 100644 on every branch until 2026-09-13. **Ask `git ls-tree`, never
  `ls -l`** — drvfs reports every file as 777.
- ⚠ **Read chat from the client's log, not from RCON.** `Feedback.chat` sends to the *player*, so
  RCON returns an empty string even on success. `grep -o "\[CHAT\].*" runBuddy/logs/latest.log`.
- ⚠ **Do NOT mute the Vivo client, unlike the Windows ones.** `TestClient.cmd` zeroes every
  `soundCategory_*` because two clients and a server on one desktop play everything twice, slightly
  out of step. `std-client.sh` deliberately does not, and that is the owner's decision rather than
  an oversight: the client runs on a private `Xvfb` display where **no window ever appears on a
  screen**, so the music is the only thing that says one is still running. A session left one up for
  half an hour and the owner heard it from the study — which is the mechanism working, not failing.
  He turned the volume down rather than accept a mute.

  The corollary is the actual rule: **stop the client when you are finished with it**, every time,
  not only at the end of a session. Restarting it for one more check and forgetting is exactly how
  this happened.

- **Rendering is llvmpipe**: a few frames a second. Fine for keys, clicks and screenshots, useless
  for judging whether anything looks smooth. "The code ran" and "the pixels are right" are still
  different questions, and only the first is answerable there.

⚠ **A dead client leaves its window behind, and `xdotool search | head -1` will pick it.** Two
windows both answer to "Minecraft NeoForge"; the stale one renders a frozen, blurred last frame with
a black box in the middle, which reads exactly like a GUI failing to draw. Three rounds went into
"why is the tp not moving the camera" before the second window was noticed. **The live one names the
server in its title** — `xdotool search --name "Multiplayer"` — so match on that, or check
`xdotool search --name "Minecraft NeoForge" | wc -l` before trusting a screenshot.

⚠ **Stopping the client can stop the SERVER, because they share a Gradle daemon.** It exits
`BUILD SUCCESSFUL` after forty-five minutes, which reads as a clean finish rather than collateral
damage, and the first sign is the client showing *"Connection Lost — Server closed"*. Kill the
client by the one thing unique to it — its run directory: `pkill -f runBuddy` — never by
`runClientBuddy` or `net.minecraft.client.main.Main`.

⚠ **Never `pgrep -f`/`pkill -f` a pattern that appears in your own command line** — over SSH that
kills the shell asking the question and reads as a dropped connection. Ask the thing itself: a port
(`ss -lntp | grep :25569`), `xdpyinfo -display :9`, a window id.

## Two-player testing on Windows + WSL

`SelfTest` cannot prove the things that need two humans — `/tpa`'s narration, whether `/vanish`
actually hides, the `/invsee` slot mapping. Those need two clients against the dev server, and
getting there costs an hour of environment problems the first time. All five are solved in the
repo now; this is why.

**Launch clients from Windows, not WSL.** `./gradlew runClientBuddy` from WSL goes through WSLg and
the window frequently never appears. `TestClient.cmd` runs them natively on Windows, borrowing a
JDK from CurseForge:

```
.\TestClient.cmd            -> TestBuddy   (runClientBuddy, runBuddy/)
.\TestClient.cmd main       -> Sablednah   (runClientMain,  runMain/)
.\TestClient.cmd third      -> TestThird   (runClientThird, runThird/)
```

**`TestClient.cmd` runs Gradle on the JDK 21 on every branch, and syncs the mods list.** Two things
it has to get right that are invisible until they bite:

- ⚠ **CurseForge's two Java runtimes are not the same kind of thing.** `java-runtime-delta` (21) is
  a full **JDK**; `java-runtime-epsilon` (25) is a **JRE**. Pointing `JAVA_HOME` at epsilon for a
  26.x build is the obvious move — right major version, right vendor — and it fails deep inside
  NeoForm with `NullPointerException: ... because "compiler" is null`, which names no Java version
  and reads like a corrupt cache. It is `ToolProvider.getSystemJavaCompiler()` returning null: a
  JRE has no `javac`, and NFRT has to recompile decompiled Minecraft.

  So **Gradle always launches on the JDK 21**, whatever the branch. It is only the bootstrap — the
  Java 25 that 26.x compiles against is auto-provisioned by the foojay resolver already in
  `settings.gradle`. There is deliberately no version switch in the script; adding one is the wrong
  fix and reintroduces the bug.
- **It mirrors the dev server's `mods/` into the client's on every launch.** The dev server carries
  LuckPerms, CityWorld, LegendQuest, MobHealth and ZombieMod beside our two from source, and
  NeoForge refuses a client whose required-mod list disagrees — saying only *"bad network
  protocol"*, never which mod. Note the server's game directory is `run-mc<version>/` on 26.x and
  plain `run/` on 1.21.11, so the sync falls back rather than assuming: a sync that finds no source
  folder is silent, and leaves the *previous* line's jars in the client — exactly the mismatch it
  exists to prevent.

**Three clients, and the third is not optional for some things.** Any rule with *two* sides and a
bystander needs three people to observe: `/socialspy`, a request only some ranks are told about, and
"ask two factions, join one". With two accounts you can usually only prove the adjacent case and
guess at the real one.

⚠ **`if cond set A=1 & set B=2` in a `.cmd` file does not do what it reads like.** `cmd.exe` splits
on `&` before evaluating the `if`, so everything after it runs unconditionally. This silently broke
`TestClient.cmd` for months: `WHO` always ended up `TestThird` whatever was typed, so the default
launch ran TestBuddy's task in the third client's directory. Parenthesise, one command per line.

**Mute the clients.** `TestClient.cmd` zeroes every `soundCategory_*` in the client's run
directory before launching. Two clients and a server on one machine play the same sound two or
three times slightly out of step, for the whole session. It writes the file rather than trusting
one to exist, because a fresh client generates its own `options.txt` on first start — so a brand
new run directory is exactly the one that would come up at full volume.

**Each Windows client needs its own build directory**, via `-PwinClient=<name>` →
`build-win-<name>/`, **and every subproject needs it too.** `layout.buildDirectory` is
per-project, so the root redirection says nothing about `:factions` — which then tries to write
`Factions-ReForged/build/libs/` while the WSL server holds that jar open, and fails with
`Unable to delete file`. The `-P` property reaches every project in the build, so each one just
has to test for it. Without it the client's `:createMinecraftArtifacts` tries to replace
`build/moddev/artifacts/neoforge-*.jar` while the running dev server holds it open, and fails with
`Unable to delete file` / `AccessDeniedException`. A separate `--project-cache-dir` is *not*
enough — that separates lock files, not build outputs. Both are set in `TestClient.cmd`.

**⚠ Config hot-reload does not work on this dev server, and it is the environment, not the mod.**
NeoForge watches `config/*.toml` and reloads them live — the log even says
`Watching TOML config file ... for changes`. But inotify events do not propagate from the Windows
filesystem to Linux on `/mnt/d`, so the watcher never fires: verified by editing a value, waiting,
then `touch`-ing the file, with no reload logged either time. **Restart the dev server after any
config change.** On a real server the same edit applies live, so do not "fix" this by adding a
reload command. (`/standards reload` is messages-only for a different and deliberate reason — see
decision 7.)

**⚠ On `/mnt/d`, Linux does NOT get Linux file semantics.** The usual rule is that Linux can unlink
a file another process has open and Windows cannot — but drvfs goes through Windows file APIs, so
Windows locking applies **in both directions**. A file held open by a Windows process cannot be
replaced from WSL either. This is the single most confusing part of the whole setup.

**Windows gradle daemons outlive the build and keep holding the jar.** A failed Windows-side run
leaves daemons up for hours. `cmd.exe /c "cd /d <repo> && gradlew.bat --stop"` clears them, and is
safe — it only stops build daemons.

**Test the operation, not a proxy.** Probing with `open(path, 'r+b')` reports success while a
rename over the same file is still denied, because the holder's sharing mode permits writes but not
delete. Probe with an actual `mv there && mv back`.

**⚠ Compiling with the dev server running takes minutes; stopped, it takes seconds.** Measured on
2026-08-27: `:factions:compileJava` went from **6m22s** to **7s** purely by stopping `runServer`
first. The server holds jars open and drvfs makes every write contend with it. If a build seems to
have hung, stop the server before reaching for `wsl --shutdown`.

**Your real modpack instance cannot join the dev server**, unless you make the mod lists match. It carries LegendQuest, ZombieMod,
CityWorld and the FTB mods; NeoForge refuses when required-mod lists disagree ("bad network
protocol"). Either use a dev client, or copy the instance's extra jars into `run/mods/` so the two agree —
which is what was done on 2026-08-27, and the dev server now carries LuckPerms, CityWorld,
LegendQuest and ZombieMod alongside Standards and Factions from source. That makes it a real
integration environment, and worth knowing: **LuckPerms being present changes permission
resolution**, so if an op-gated feature stops biting, check it before suspecting the feature.

**Offline UUIDs are case-sensitive.** `online-mode=false` derives the UUID from
`OfflinePlayer:<name>` verbatim, so `Sablednah` and `sablednah` are different players and an
`ops.json` entry for one does not op the other. Put both spellings in. (Standards itself is immune
— it keys everything by UUID and uses names only for lookup and display.)

**`spawn-protection` makes a non-op look like broken permissions.** They cannot break blocks near
spawn, with no message explaining why. Set it to `0` on the dev server; on a live server, tell
players it exists.

**✔ LuckPerms honours our default resolvers, op-gated ones included — verified twice.** The worry was that
installing it would answer "undefined → false" and silently strip ordinary players of every
everyone-by-default node. It does not: a non-op with no grants ran `/homes` and got our own
"no homes yet" message. That is proof rather than inference — a failed `requires()` hides the
command entirely and yields "Unknown or incomplete command", so seeing *our* text means the
permission resolved true. Re-check this on a LuckPerms major version bump.

The second half took longer to prove, because only the everyone-by-default nodes had been tested.
**An op with no LuckPerms grants at all does get the op-gated commands** — `/fly`, `/god` and the
rest — so LuckPerms resolves our op-level defaults from op status rather than demanding an explicit
grant. Verified 2026-08-21 against an empty permission set (the `default` group holding no nodes
and the player holding none), which is what a fresh server looks like on day one.

⚠ **But an unhealthy LuckPerms denies everything, silently.** If its storage fails to initialise,
every node resolves false, every gated command vanishes from the tree, and the only symptom a
player sees is *"Unknown or incomplete command"* — indistinguishable from a broken mod. It cost an
hour before the LP error at the top of the boot log was spotted:

```
[ERROR] [luckperms]: Failed to init storage implementation
  Database may be already in use: .../luckperms-h2-v2.mv.db   The file is locked
```

The cause was **an orphaned dev-server JVM from a previous run still holding the H2 file** — a
`runServer` that outlived its `stop`. So when permissions look broken, check for a stale JVM before
suspecting the permission code: `ps -eo pid,etime,args | grep java | grep SableCraft-Standards`.
Match on the repo path, never on `java` alone — the sibling mods share the same portable JDK and a
broad kill takes out someone else's dev server.

**RCON is worth enabling on the dev server.** Gradle cannot pipe stdin to the server console, so
without it every `op`/`deop`/config change costs a two-minute restart. `enable-rcon=true`,
`rcon.port=25575` in `run/server.properties`, plus the small client in the session scratchpad.
Caveat: **LuckPerms' command output never reaches RCON** — it replies to the sender and swallows it
— so `lp` commands work but you cannot read their answers that way.

**⚠ `/execute as <player> run <cmd>` does NOT test that player's permissions.** `requires()` is
evaluated at *parse* time against whoever typed it, and `execute` only swaps the source at
execution. So running a Standards command as a non-op from the console succeeds regardless of
their nodes — verified: `execute as TestBuddy run fly on` set `mayfly: 1b` on a non-op.

That is a genuinely useful mechanism rather than a hole (vanilla `/execute` is op-gated anyway):
**it is how another mod can invoke a Standards command on a player's behalf without granting them
the node** — one live answer to the LegendQuest integration question. But it means permission
boundaries can only be tested by the player actually typing the command.

## The category of bug this mod keeps producing

**Code that has never met real user input.** Three separate bugs in one day, all the same shape,
none of them catchable by the self-test as written:

- The chat decorator path had **never executed**. `format()` returns empty with no decorator
  registered, so the `setMessage` line below it was dead code for weeks. LegendQuest registered the
  first real decorator and the name doubled within a minute.
- `Feedback.colored` had only ever seen **text we wrote ourselves**, where every `&` was
  deliberately a colour code. The first player to type an ampersand got "Tom § Jerry", and the
  first to type `&r` could dress their words as a server message.
- The `/top` barrier check had never met **real bedrock** — only the synthetic ids in its own test —
  so it blamed a player for the shape of the Nether.

The self-test is excellent at "does this function compute the right answer" and blind to "has
anything ever called it". So when adding a seam or a gate, ask the second question explicitly:
*what is the first real input this will see, and where does it come from?* If the answer is "another
mod, later" or "whatever a player types", that path deserves a test that supplies exactly that —
and, better, a real consumer on the other side of the seam before it is called done.

Both mods independently arrived at treating **"first time real user input reaches this code"** as
its own risk category. It has earned that status.

## The other category: the server is right and the client was never told

Three bugs in one afternoon, all the same shape, none of them reachable by `SelfTest` — because
the self-test has no client. Minecraft **predicts** an interaction locally before the server rules
on it, so a cancelled action has already happened on screen:

- a denied **lever** still threw its redstone spark, and a denied **door** could sit there looking
  open;
- a denied **placement** consumed the item from the hotbar, and only a relog brought it back. This
  is the alarming one: *"the mod ate my items"* is the worst thing a protection feature can appear
  to do, and nobody who believes it stops to check;
- a refusal aimed at `entity.blockPosition()` puffed its particles at **ankle height**, because for
  an entity that is the block under its feet.

So when cancelling anything a player did: **resend what they were told**. Block state (and its
neighbours — a door is two blocks), inventory, and put the feedback where the cursor was. Doors and
buttons will still visibly twitch; that twitch *is* the correction landing and cannot be prevented
from the server.

### A fourth: correctly withheld looks exactly like broken

The action bar evaluates every action's `available` predicate **server-side** and sends only the ids
that pass, which is deliberate and right — see decision 2, and the "granted command renders red" bug
it is the mirror of. The cost is that a button hidden *on purpose* is completely silent, and silence
is what a bug sounds like.

It was paid in full on 2026-09-09. The report was *"factions' actions button just draws the chat map
(as does `/f panel`)"* and *"still no storytellers"*. Both were the seam working perfectly:

- Four of Factions' five buttons are gated on `inFaction`, and the test world's `factions.dat` was
  30 bytes — no factions at all. Only `factions:map` (`p -> true`) was ever drawn, so every click on
  "the factions button" was a click on the map button, and `/f panel` was answering *"you are not in
  a faction"*.
- All five of StoryTeller's are gated on `STPermissions.isStoryteller`, and the player was not one.

Establishing that took disassembling two shipped jars to read their predicates out of the bootstrap
method table, and gunzipping a world save to prove the faction store was empty. **Nothing was
wrong**, and there was no cheaper way to find that out — which is the actual defect.

So `/actions all` now lists the whole registry with each entry marked offered or withheld. It
reports *whether*, not *why*: the predicate belongs to another mod and only that mod knows its
reason, but naming the mod is enough to ask the right person.

The general rule, and it generalises past this seam: **whenever a feature's correct behaviour is to
show nothing, ship the command that says so.** Any gate that filters silently — an action's
`available`, a chat decorator that declines, a claims provider that abstains — needs a way to ask it
what it decided and why, or the first person to hit it files a bug against working code.

### A third: the migration that copied the file somewhere nothing reads

The 26.1 save migration wrote a byte-perfect copy of `factions.dat` to `data/factions/data.dat` and
logged success. It was wrong: 26.1 changed the filename **and** moved per-dimension data out of the
world root, so the overworld's store lives in `world/dimensions/minecraft/overworld/data/`. The copy
landed in the world-global folder, beside the scoreboard and the weather — a plausible-looking place
that nothing consults.

Every check you would naturally run agreed with it. The file existed. The path matched what
`Identifier.resolveAgainst` produces. The NBT held all 2 factions and 18 claims. The server logged
no error — because a **missing** saved-data file is not an error, it is a new world. Even the player
UUIDs matched. It was found only by ignoring what the migration claimed and listing what the
*running server* had actually written, which showed a second `data` folder further down the tree.

The general rule, and it is the same one as the section above: **a write is not a success until
something reads it back.** Both mods now log their store contents on start — `Factions: loaded 2
faction(s) holding 18 claim(s).` — because an empty store is indistinguishable from a server nobody
has played on yet, and that ambiguity is what let this survive a whole day of testing.

### A fifth: the version number is a promise, and it goes stale between releases

**Bump when the API grows, not when you release.** It cost three separate incidents on 2026-09-09,
and the third was committed by somebody who had fixed the second nine hours earlier.

- Adding a component to `Action`'s canonical record constructor silently deleted the previously
  canonical eight-argument form, **under an unchanged version number**. StoryTeller's already-shipped
  jar called it and hit `NoSuchMethodError`, surviving only because it happened to wrap the call in
  a `LinkageError` guard.
- StoryTeller declared `legendquest [2.4.0,)` while calling API that existed only in 2.4.1. It
  loaded happily and threw the moment a GM awarded levels.
- LegendQuest then declared `standards [1.6.0,)` for a panel seam that does not exist in the
  published 1.6.0 — written by the session that had just fixed the previous one.

The shape is always the same: **a version range is written against a number, and between the API
growing and the release happening, that number is saying something untrue to everybody who reads
it.** A range that admits a version the code cannot run against is worse than no range, because it
converts a clear "missing dependency, install it" into a `NoSuchMethodError` somewhere unrelated,
long after start-up, in a mod that looks innocent.

So: the moment a seam gains a method another mod could call, bump. It costs nothing — the number is
free until CurseForge sees it — and it is the only thing a consumer's range can be honest about.

⚠ **And bumping is not enough on its own, because VERSION EQUALITY IS NOT BUILD EQUALITY.** Between
two bumps a version number names many different builds, and nothing on disk distinguishes them.
LegendQuest very nearly shipped the carried-item bug to a live instance for exactly this reason: the
deployed jar was the pre-1.8.0 *workaround* and the fixed one was the seam version, both named
`legendquest-2.5.0+mc1.21.11.jar`, both reporting 2.5.0, three kilobytes apart — and a redeploy had
been skipped because "the version already reads 2.5.0". The only thing that told them apart was the
build stamp inside.

That is what `BuildInfo` is for, and why the startup log line matters more than the stamp in the
jar: the jar says what is on disk, the log says what ran. A `-dirty` suffix earns its keep the same
way — a clean clone of this repo stamped itself dirty on the day the stamp shipped, and was right.

⚠ And **put the reason beside the number**, in `gradle.properties`. A version one minor ahead of the
published release looks like a mistake, and the next person will "fix" it. Same instinct as the
javadoc note telling people not to add a scissor to the panel host: the code cannot defend a
decision it does not explain.

### A sixth: a control that reports itself, and a container that reports nothing

Both halves of a pair can be individually correct and the feature still be broken, because the
defect is in the gap between them and neither side can see it. Three in one afternoon, all on
Factions' JourneyMap layer, and **all three invisible to every check short of watching a real
client**:

- **The layer button flipped its own label and nothing else.** It wrote a client-side
  `BooleanOption`; the overlays are pushed by the *server*, which was never told. The tooltip read
  "off" over a map still covered in territory. Nothing threw, nothing logged, and the code on each
  side read correctly in isolation. The fix is the rule this repo already had — **buttons run
  commands** — applied to a preference rather than an action: `/f map layer on|off`, which a vanilla
  client can type.
- **The waypoint folder was created empty.** The API's own `WaypointGroup.addWaypoint` is a *client*
  method: on a dedicated server it casts to `ClientWaypointImpl` and throws, and it returns `false`
  unconditionally so the return value cannot tell you either. Our `catch` logged one DEBUG line. The
  folder existed, the pin sat in Default, and the only way to know was to open the waypoint manager.
- **The pins multiplied.** Every push minted a new id and nothing took the old one down. One banner,
  one walk to the nether and back, and the manager read **2** — which also meant a standard that was
  captured or broken stayed pinned where it no longer stood.

The generalisation, and it is worth more than the three bugs: **a control must report the state of
the thing it controls, not its own.** A switch that shows what it was last set to is telling you
about itself, and it is right about that while being wrong about everything you care about. Same for
a container: a group, a folder, a list that can be created without anything ever going into it will
be created empty, and an empty container looks exactly like an empty *collection*.

Both are the "correctly withheld looks exactly like broken" family seen from the other end — there,
correct behaviour looked like a bug; here, a bug looked like correct behaviour. **The second is
worse, because nobody files it.** The layer button was reported as working by me, twice, before a
screenshot showed the label and the territory disagreeing.

Practical consequence for anything with a client half: **press it and look.** Not the log, not the
option value, not the code path — the screen. Two of these three produced no output at all.

### A seventh: the evidence was real, and it was about the other half

Four bugs from 2026-09-12/13, three in Factions' border grid and one next door in StoryTeller. Each
had a measurement or a working path that looked like it settled things, and each was about the
wrong half.

- **The grid drew no line between two factions that touched.** It traced the *union* of every claim
  in range, so a shared boundary was interior and nobody drew it — while the particles, which draw a
  side wherever ownership changes, had always been right. The modded surface showed **less** than
  the vanilla one, the single direction the client rule forbids. Traced once per relation now.
  **When a client surface and its vanilla fallback disagree, diff them against each other**, not
  each against the spec.
- **The grid never turned off.** Particles are transient, so stopping is simply the absence of the
  next pulse. The grid is state the *client keeps*, and `/f borders` said "hidden" over walls that
  stayed. **Anything a client keeps needs an explicit off sent to it**, not merely an absence of on.
- **A wider radius made an old bug reachable.** `ClaimOutline.simplify` merges straight runs, so at
  radius 1 an edge never exceeded a chunk and "sample the ground at both ends" held; at radius 8 one
  edge was 270 blocks and the wall ramped into the sky. **Raising a range tests every assumption
  that was only true at the old one.**
- **StoryTeller's driving "ice" was entity push — on the client.** It had been measured and ruled
  out on the *server*, where a push on a player does nothing; the push that moves a player comes from
  the body's own client tick, and the server's `noPhysics` is never synced. The first fix set it
  client-side and cured cows but not Cast NPCs, because `Player.tick` resets `noPhysics` before the
  push runs. **A test rules a cause out only on the side it ran on**, and **setting a vanilla field
  from outside is only as good as the last thing vanilla does to it** — when a fix works for some
  entity types and not others, read what the losing class's `tick` does first. Sable diagnosed it
  from four symptoms before the code was read; the full account is in StoryTeller's `CLAUDE.md`.

## Gotchas already paid for

- **Static initialisation order.** A `static final` collection declared *after* the fields that
  fill it is null when their initialisers run. It crashed the whole mod during command
  registration with an NPE nowhere near the mistake. `StandardsPermissions` declares `FIXED` first,
  and the comment there says why.
- **`./deploy.sh` deploys every CurseForge instance that already carries our jars**, matching each
  instance's own `minecraftinstance.json` to the `+mc<version>` jar — so build every line you mean
  to ship first, because it copies whatever is in `build/libs`. `./deploy.sh "<instance>"` targets
  one. It probes each jar with a **rename** before touching it: a running game's jar can be *written*
  but not deleted, so a plain copy "succeeds" and corrupts a zip the JVM has mapped, which crashed a
  world on 2026-09-12. It then verifies with `cmp` and `unzip -t`, and prints the build stamp **read
  back from the jar in the instance**, not the one it built. Every branch carries the same script.
- ⚠ **A verdict grep can match the previous run.** `until grep -q "self-test" latest.log` matched a
  log from two days earlier, instantly, while the new server was dying at boot because an orphaned
  one still held `world/session.lock`. Move `latest.log` aside before starting, and check the
  verdict's timestamp as well as its presence.
- If Gradle hangs on `:compileJava` with no CPU and no class files, that is the known WSL2 `/mnt/d`
  degradation: `wsl --shutdown` from Windows PowerShell, reopen, rebuild.
- The first build after changing `accesstransformer.cfg` re-runs the neoform runtime and takes
  10+ minutes. It is working, not hung. **Standards has exactly one AT** —
  `AbstractContainerScreen.leftPos`, so a panel can slide the inventory across the way the recipe
  book does — and it should stay at one: an AT names a vanilla member, so a release that renames it
  breaks the build, which puts it in the same version-fragile family as the mixins. The file
  itself argues the case, for whoever wants to add a second.

  ⚠ **Two traps, both of which look like the AT being wrong when it has not been read at all.**
  First, ModDevGradle is documented as auto-detecting
  `src/main/resources/META-INF/accesstransformer.cfg` and on this build it did not — nothing
  changed, every task reported up-to-date, and the only symptom was
  `leftPos has protected access`. It is now named explicitly in `build.gradle`. Second, that
  directory did not previously exist (metadata lives in `src/main/templates/`), so a heredoc
  written to it from the wrong working directory fails silently and leaves you debugging an AT
  that is not there. `./gradlew :createMinecraftArtifacts --rerun-tasks --info` prints the real
  error — `NoSuchFileException` on the cfg — where the ordinary build prints only exit code 1.

## Announce every release, straight after publishing it

The owner's standing instruction (2026-11-27), for **Standards, Factions and Diorama**: once the
GitHub release is published and the CurseForge upload log has been read, announce it. Do not ask
each time.

```bash
gh workflow run announce.yml -R Sablednah/release-announcer \
   -f repo=Sablednah/<SableCraft-Standards|Factions-ReForged|Diorama> -f tag=<the tag just released> -f dry_run=false
gh run list -R Sablednah/release-announcer --limit 1     # then read the run's log, not just its colour
```

`../Release-Announcer` posts each release to Bluesky, Mastodon, Tumblr, the SableCraft Facebook
Page, Instagram, Threads and Discord, and opens a Ko-fi paste issue. Every key is a GitHub Actions secret
there, so it only ever runs as a workflow, never from this machine.

- **Why by hand, when it has a schedule:** the schedule says every half hour and GitHub ran it every
  5 to 12 hours (measured 2026-11-22 to 25). Left alone, a release is announced the next morning.
- ⚠ **Pass only the tag you just released.** A network already posted is skipped, so repeating the
  same tag is harmless. A wrong or old tag is not: it announces that release, publicly, on seven
  networks.
- **One run per repo.** Standards and Factions released together are two runs.
- **`<!-- announce: custom headline -->` in the release notes replaces the headline**, on a hand run
  and a scheduled one alike.
- ⚠ **A hand run overrides every "stay quiet" signal** (read in `announce.py`'s `cmd_post`, not
  assumed). `<!-- announce: skip -->` and the pre-release flag only stop the *schedule*; naming the
  tag by hand announces it anyway, with the default headline. So a release meant to be quiet gets
  the marker **and no command**. This is the one case where the step is skipped, and it is the
  owner's call, not ours.
- ⚠ **A network that failed leaves the run green.** One network failing must not stop the others,
  so the run finishes and exits 0. Read the log for `FAILED`; each network prints `posted: <url>`,
  `done earlier` or `FAILED (n/3)`. Rerun the same command and only the missing ones are tried.

## Status lines rot, and they rot quietly

`README.md` claimed the groups and claims seams were "designed, not built" two days after they
shipped and were being driven by two mods. `GROUPS-API.md` was worse — *"no provider is registered,
and `Factions-ReForged` does not exist"*, all three untrue.

Nobody notices, because a doc that undersells is never contradicted by a failure. **Sweep the
status lines whenever something ships**: `grep -n "^\*\*Status:" *.md`, plus "not built", "does not
exist", "nothing consumes", "yet". Worth doing before any release.

⚠ **Two CurseForge documents per mod, and a feature belongs in both.** `CURSEFORGE-COMMANDS.md` is
the reference for somebody already running it; **`CURSEFORGE.md` is the page somebody reads before
deciding to install**. Factions 1.2.0 shipped with `/f bypass` in the first and absent from the
second, so its headline feature was missing from the only page a prospective user sees. Caught by
fetching the live page after publishing rather than trusting the paste. Neither is pushed
automatically — the owner pastes them by hand.

⚠ **The project description is not the design doc, and must not read like one.** `PERMISSIONS.md`
names LuckPerms thirty-odd times, correctly: it records the gap that was filled and the ground
deliberately not re-tread. The same reasoning copied onto the CurseForge page read as an attack —
seven mentions in one section, mostly distancing. The page says what the mod does, names an
alternative once as reassurance, and states scope limits as positives ("no SQL backend, no web
editor; enough to run a server, and honest about the line"). Same information, nobody named.

⚠ **`NODES.md` is generated — regenerate it whenever a permission node is added, removed or
re-defaulted**: `python3 scripts/nodes.py`. A hand-kept list of seventy-odd nodes is the document
this repo would certainly ship stale, and unlike a status line nobody could ever notice: a missing
node reads exactly like a node that does not exist. The website reads this file.

⚠ **That grep has a hole, and it hid two docs for weeks.** `ECONOMY-API.md` and `CHAT-API.md` had
**no status line at all**, so a sweep for stale ones could never report them — a doc with nothing
to rot is indistinguishable from a doc that is fine. Both now carry one. **Every `*-API.md` gets a
status line on the day it is created**, even if it only says "specified, nothing built".

The other half is the consumer claim, which rots faster than the status. `VANISH-API.md` said "no
consumer yet: LegendQuest is the intended first one" for two days after LegendQuest shipped
`VanishSupport`. Sweep for it too — `grep -rniE "no consumer|not yet called|intended first"` — and
check by grepping the sibling repos for the import, not by remembering.

## Where to look next

- `COMMANDS.md` — the full EssentialsX/FTB catalogue with keep/skip recommendations. **This is the
  open decision list**; the owner is working through it.
- `ECONOMY-API.md` — how LegendQuest and ZombieMod hook the economy.
- `PLACES-API.md` — **built 2026-10-26 (1.12.0), consumed by SableCraft Diorama** (`../Diorama`, the
  isometric web map). Read-only warps and `/spawn`. Homes are absent on purpose — a public map of
  where people sleep — so do not "complete" it by adding them.
- `REPUTATION-API.md` — **built 2026-09-06 and consumed the same day by Chronicler.** What named groups think of a
  player, shaped like the economy: one provider wins outright, because a standing is a single fact.
  Built because *two* mods wanted to grant it — Chronicler's quest rewards and StoryTeller's
  `/st reward … rep`. The three distinctions it turns on: not membership (that is groups), not a
  moral axis (the hospital and the raiders can disagree about you), not permission. Bands are
  display only and deliberately absent from the API.
- `CHAT-API.md` — the decorator seam, and the stated cost that a decorated line is not signed.
- `GROUPS-API.md` — **built and in use**, by Standards' own `/group` and by Factions. Group
  membership by kind and chunk claim queries; also the decisions on FTB (Teams out, compatibility
  kept) and why there will be no minimap. Note the two halves behave oppositely on purpose: a group
  kind takes exactly one provider, claims take the highest priority and **fail open**.
- `../Factions-ReForged/POWER.md` — **built and shipped in 1.1.0, bar `/f raid`.** Power, the
  faction bank's other half and the standard, with the real 2012 numbers rather than the remembered
  ones. Also two findings
  that belong *here* rather than there: the original blocked `/home`, `/spawn` and `/tpa` outright
  inside enemy territory (combat logging solved in 2012, by gating other plugins' commands), and
  `/f stuck` is the answer to being trapped in a claim without holing the protection.
- `COMBAT-API.md` — **built 2026-08-27.** Combat tagging, and it now opens with a "using it from
  another mod" section written for LegendQuest. `Combat.playerBehind` is public because Factions'
  power modes need the same attacker resolution and two implementations would disagree.
- `VANISH-API.md` — **built 2026-08-29, and called by LegendQuest since 2026-08-30.** Whether a player is
  hidden, so a mod that draws *on* a player can take its decoration down. Written because a
  `/vanish`ed player kept their LegendQuest nameplate — a floating name over nobody. The point to
  keep: Standards cannot fix this itself, because "hide entities near a vanished player" catches
  other people's holograms and misses a plate that tracks from a distance. It also needs **both**
  halves — ask on spawn *and* listen for `VanishEvent` — since check-on-spawn alone is exactly what
  leaves the plate hanging when somebody vanishes mid-session. LegendQuest's `VanishSupport` wired
  both without being asked twice, which is the only real evidence a seam's contract was legible to
  somebody who did not write it.
- `PERMISSIONS.md` — **built and shipped in 1.3.0**, 2026-08-31. The built-in permission handler for servers with no
  permissions mod: `/rank`, groups with inheritance, wildcards, and a default group. Note the
  framing correction it opens with: NeoForge's `PermissionAPI` is already the Vault-equivalent and
  the owner picks the active handler in `neoforge-server.toml`, so this is one more handler rather
  than an arbitration layer. Also records what LuckPerms does when both are installed, and the two
  bugs the first real use found.
- `CLIENT.md` — **built and driven by hand, 2026-09-07 to 2026-09-09**, and consumed by StoryTeller
  and Factions. The optional client half for both mods: quick toggles beside the inventory and real
  faction panels. The rule it turns on is that a GUI may only present what the server would have
  given a vanilla player anyway — *same answers, nicer surface* — so decision 2 survives. Also:
  buttons run commands rather than sending payloads, which is what keeps it small; the button bar is
  a **seam** like chat decoration, so Factions and LegendQuest contribute rather than Standards
  knowing about them; and `Net.sendIfAble` is written before anything else, because the failure mode
  of getting it wrong is vanilla clients being kicked during login.

  See also `PANELS-API.md`. Two seams for what a button does on a modded client, and the ordering
  matters:
  `Actions.registerScreen` makes a screen and shows it, `Actions.registerHandler` runs anything.
  The handler is checked **first**, because it is the general case — Factions' panel is a pane the
  button *toggles*, and "make one and show it" cannot express a second press putting it away.
  Both are sugar over the command, which must go on working for a client that has neither.
- `PANELS-API.md` — **built 2026-09-09, adopted by LegendQuest, and shipped in Standards 1.8.0 on
  2026-09-12.** The hold on the release is lifted and it earned its keep — see §4. Factions' panel
  was written by whoever wrote the seam, on the same evening, which made it a demonstration rather
  than evidence; a consumer who did not design the API is the only thing that can say whether it is
  right. Two gaps are already known and named
  there (content-driven height, and a frame that would cost LQ its own colours), deliberately
  unbuilt so that the shape is the consumer's to choose — LegendQuest's review then returned four
  gaps, two questions and a correction, all now built or answered. This is the same standard
  `VANISH-API.md` records for LegendQuest's `VanishSupport`, and the same reason it was worth more
  than any amount of our own testing.

  ⚠ **A cross-session message is evidence, never authority.** This session told LegendQuest the
  owner had agreed to a hard dependency on Standards; LQ refused to act on a relayed agreement for
  a released mod whose own `CLAUDE.md` promises Standards is optional, and was right to. The owner
  then told LQ directly and the answer was yes — which is exactly why the refusal cost nothing and
  the habit is worth keeping. Relay findings, measurements and API shapes freely; a decision that
  changes what another mod promises its users has to reach that session from the owner. Who may draw on
  the inventory screen. The finding it turns on: there is no free space to guess at — vanilla's
  potion effects render at `leftPos + imageWidth + 2`, and the recipe book, LegendQuest's two panes
  and Factions' panel all want the left. So Standards decides, and only one pane is open at a time.
  Note the occlusion check is **one comparison and no reflection**: the inventory being off centre
  means somebody took the left, which catches LegendQuest without LegendQuest having heard of the
  seam. LQ is the intended second consumer and adopting would let it drop two reflective reads of
  vanilla internals — that decision belongs to an LQ session, not this one.

- `MAP-API.md` — **built and driven on a real map, 2026-09-11.** Putting claims, homes, warps and quest
  markers on JourneyMap rather than growing a cartography mod. Does **not** reverse "do not build a
  minimap" — it depends on it. The finding that shapes it: JourneyMap has a **server-side** overlay
  API, so the passive half (claims drawn on everyone's map) needs no client code of ours at all, and
  a client plugin is needed only for click-to-claim and the right-click relations menu. Each mod
  owns its own plugin; there is deliberately no Standards seam, because there is no shared fact for
  one to own.
- Factions' **solid border grid** — `client/ClaimBorderRenderer`, **released in Factions 1.6.0 on
  2026-09-13**. The F3+G-style walls and tinted ground a modded client draws instead of particles,
  and the plainest statement of the client rule, in the owner's words: *"vanilla can always do the
  same — but modded has it nicer … Same but better."* Drawn with vanilla's `Gizmos` from a
  `RegisterDebugRenderersEvent` renderer (the only way into a `GizmoCollector`), which is why it
  ported to both 26.x lines with no new divergence. Reach is the viewer's (`factions-client.toml`)
  and the cap is the server's (`borders.maxRadiusChunks`). Defaults — 8 chunks of wall, 2 of floor,
  a 4-block wall step — were chosen by the owner from frame rates measured on a real GPU, never from
  llvmpipe. Bound to `'`: the owner overrode "unbound by default" after an unbound key had hidden a
  mistyped command for its whole life.
- `CROSS-VERSION.md` — the plan for living on several Minecraft lines at once.
