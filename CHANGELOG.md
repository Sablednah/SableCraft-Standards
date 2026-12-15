# Changelog

## 1.13.4 — 2026-12-15

### Added

- **Fabric on four more Minecraft versions: 26.3, 26.2, 26.1 and 1.20.1.** Every version Standards
  supports now has a Fabric jar. As before, Fabric needs Fabric API and Forge Config API Port
  installed beside it.

### Fixed

Four ways a vanished player could still be noticed:

- **The locator bar pointed at them.** Since Minecraft 1.21.6 there is a dot above your hotbar for
  every other player, and vanishing did not remove it, so anyone could follow a vanished player
  across the map. (1.21.11 and every 26.x version; 1.21.1 and 1.20.1 have no locator bar.)
- **"Joined the game" and "left the game" were announced** when a vanished player logged in or out.
  Now only people who can see them are told. The server log still records it.
- **AFK messages named them.** "Steve is back" went to everyone, and walking into somebody invisible
  could set it off. These too now reach only people who can see them.
- **They picked up arrows and tridents that had been shot**, though dropped ones were left alone.
  Both now stay where they landed, unless `vanishPickup` is on.

## 1.13.3 — 2026-12-15

### Added

- **Four more Minecraft versions.** Standards now runs on **1.21.1 NeoForge**, **1.20.1 Forge**,
  and on **Fabric** for **1.21.11** and **1.21.1** — the same commands, the same permission nodes,
  the same config. Take the jar that names your version and loader:
  `standards-1.13.3+mc1.21.1-fabric.jar` is the Fabric 1.21.1 one, `…+mc1.21.1.jar` the NeoForge.
  - **Fabric needs Fabric API and Forge Config API Port** installed beside it. Standards' config is
    the same file on every loader, and the port is what reads it.
  - **The built-in permission handler** is chosen in `forge-server.toml` on Forge (as in
    `neoforge-server.toml` on NeoForge). Fabric has no such setting, so there it is
    `permissions.enabled = true` in `config/standards-common.toml`. Standards asks each loader's
    own permission system, so a permissions mod that plugs into it — LuckPerms does on all three —
    answers for our nodes.

### Fixed

- **The Tab list gave vanished players away.** Somebody who logged in after you vanished still saw
  you in their Tab list, and losing — or gaining — the right to see vanished players never updated
  it: a moderator who was demoted kept seeing your name, and one who was promoted never got it back.
  The Tab list now follows the same rule as your body does, from the moment a player joins and
  within half a second of any permission change, whichever permissions mod made it.

## 1.13.2 — 2026-11-06

### Fixed

- **Thirst, hunger and falling no longer cancel a teleport warmup.** Any damage cancelled it, so a
  starving player — or a dehydrated one, with a thirst mod — took damage every few seconds and
  could never finish a `/spawn` to get home. Now only damage somebody caused cancels it: a mob or a
  player, arrows and pets counted as their owner's. The same rule the combat tag has always used.
  `teleport.cancelOnWorldDamage = true` brings back the old behaviour.
- **A hit another mod cancelled still cancelled your warmup and put you in combat.** Both now
  happen only for damage that actually lands, after every other mod has had its say.

## 1.13.1 — 2026-11-03

### Added

- **One group for the whole server.** Set `commands.serverGroup` to a name and everyone who logs in
  without a group is put in it — the first player founds it. Made for a server that plays as one
  crew, where party quests and shared homes should just work. Someone who leaves (or is kicked)
  stays out unless `commands.serverGroupRejoin` is on; the owner can't leave it. Renaming the group
  doesn't make the next login found a second one.

### Fixed

- **Teleporting into unloaded land could freeze the server for seconds.** `/home`, `/warp`, `/back`,
  `/spawn`, `/world`, `/tppos` and the rest checked the landing spot by reading blocks there, which
  loaded — or generated — the chunk while the whole server waited. The destination now loads in the
  background (during the warmup, when there is one) and you land as soon as it is ready.
- **`vanish.targeted` could not be turned on.** A second handler always stopped mobs targeting a
  vanished player, whatever the setting said.

### Performance

- **Permission checks are cached** when Standards is the permission handler, and the cache is
  thrown away on any `/rank` edit, so a grant still takes effect immediately.
- **Playtime has a save file of its own** (`standards/playtime.dat`). Counting a minute for every
  player every minute meant the main file — homes, warps, balances — was rewritten on every
  autosave. Existing playtime is moved across on the first start.
- **Group membership is one lookup** rather than a walk of every member of every group, which
  matters once one server-wide group holds everybody.
- **Vanilla players no longer cost the action-bar poll** they can never receive.
- **A broken claims provider is reported once a minute**, not dozens of times per burning block.

## 1.12.0 — 2026-10-29

### Added

- **`api/places/Places`**: read-only warps and `/spawn` for mods that show them somewhere else.
  SableCraft Diorama puts them on its web map. Homes are deliberately not included. See
  `PLACES-API.md`.

## 1.11.2 — 2026-10-20

### Fixed

- **Group tags doubled in a second world.** In singleplayer, quitting to the title screen and
  opening another world without restarting the game showed `[TAG] [TAG] Name`, and three tags in
  the world after that. The tag was registered again at every server start. Registering a chat
  decorator, chat router, message filter or harm provider whose id is already present now replaces
  it, so this can't happen to other mods' registrations either.
- **An open side pane stayed marked open in the next world.** It now closes when you disconnect.

## 1.11.1 — 2026-10-15

### Fixed

- **The action buttons vanished when Curios' slots were opened.** Curios swaps the inventory for a
  screen of its own, and the bar only knew the vanilla one. It now stays under the inventory on
  Curios' screen too. Side panes such as the Factions panel still open on the ordinary inventory,
  because Curios' slots already sit where a pane goes.

## 1.11.0 — 2026-10-09

### Added

- **A message-filter seam for other mods** — `Chat.registerFilter` / `MessageFilter` / `Screening`.
  A chat filter can now censor or stop what players say on every path Standards delivers itself:
  formatted chat, routed party and faction channels, `/msg`, `/r`, `/me` and `/mail`. Before this,
  a filter that worked on plain vanilla chat was quietly undone the moment Standards formatted a
  line. A censor can be per viewer — the sender, or staff, can still see the original — and the
  console log always keeps the original. Built for ChatFilter ReForged; see `CHAT-API.md`.

  A filter can also **shadow** a message: the sender sees it go out exactly as it would have
  looked, and nobody else receives it. Only Standards can render that copy identically, so a filter
  faking it would give itself away the moment chat is decorated.

## 1.10.2 — 2026-10-08

### Changed

- **Minecraft 26.3 now needs NeoForge 26.3.0.58-beta or later**, and no longer runs on .33–.36.
  NeoForge renamed the config types every mod registers, and the 26.3 jar is now built for the new
  names. Your existing `standards-common.toml` is still the file it reads — nothing to move or
  re-set. Update NeoForge before Standards.
- The 1.21.11, 26.1 and 26.2 files are unchanged apart from the version number.

## 1.10.1 — 2026-10-01

### Fixed

- **The inventory action bar drew over tooltips.** Its icons landed on top of every tooltip —
  an item's, and the bar's own when a lower row sat under the one you were hovering. The bar now
  draws before the tooltip layer, so tooltips cover it as they cover everything else. Found on 26.3
  and present on every line; fixed on all four.
- **Minecraft 26.3 only: NeoForge 26.3.0.37-beta and later are refused with a clear message** rather
  than a crash. That NeoForge renamed the config types every mod registers, so this jar cannot run
  there; it declares `[26.3, 26.3.0.37-beta)` until NeoForge 26.3 is stable and Standards is ported.

## 1.10.0 — 2026-09-18

### Added

- **Claimed land does not burn.** Fire no longer spreads into, or destroys blocks in, any claimed
  chunk — whoever provides the claims. Fire was the one grief needing neither a player nor a mob, so
  a claim that stopped both still burned down, and there is no event for it: fire consuming a block
  is not a player break, `FireBlock.checkBurnOut` is private with no hook, and mob-griefing needs a
  mob. Hence mixins, and the justification is in each class.

  A side effect chosen deliberately rather than tolerated: **fire inside a claim never burns out**,
  so a lit fireplace stays lit. Fire outside a claim behaves exactly as vanilla, including right up
  against the border — it simply cannot cross.

  `claims.protectClaimsFromFire`, on by default, needs a claims provider to do anything.

### Fixed

- **Minecraft 26.3 support.** Three API changes: the renamed screen accessors, `drop`'s new
  `Prediction` argument, and JourneyMap's per-line API.
- **Nothing on a modded client was clickable on 26.3.** 26.3 swapped GLFW for SDL, which numbers the
  mouse left=1 right=3 where GLFW said 0 and 1, so panes comparing against a literal refused every
  click while still drawing. Button codes are now normalised once, to a domain `InventoryPanel`
  documents — which also repairs panels compiled against earlier versions without their source
  changing.

## 1.9.0 — 2026-09-15

### Added

- **`/home <player> [home]` and `/homes <player>`.** Staff holding `standards.home.others` reach
  anybody's homes, online or not. A player can own several, so naming only the player lists theirs
  as buttons rather than guessing — even when there is exactly one, since a mistyped home name that
  matched a player would otherwise drop staff into somebody's bedroom unasked. Your own homes are
  asked first, so a home named after a friend still goes to the home.

  A second argument rather than EssentialsX's `player:home`, because a colon is exactly the
  punctuation `word()` refuses.

- **`/renamehome <name> <new>`**, gated on `sethome` — renaming is setting a home under another name.
  Changing only the case is allowed; taking another home's name is not.

- **`/warpinfo <name>`** — where a warp points, how far away it is, and a **[Go]** button.

- **`/tpauto [on|off|toggle]`** — requests to *visit* you are accepted without a click. A `/tpahere`
  still asks, because accepting those unasked would let anybody pull you anywhere. The host is told
  each time it answered for them, since visitors who simply appear look like a bug.

- **`/tpaall`** — a `/tpahere` to everyone online, for events. Op by default. It respects
  `/tptoggle` even for staff holding `tpa.override`: an invitation is not moderation.

- **`/tpo` and `/tpohere`** — EssentialsX's names for `/tpx` and `/tphere`. Aliases only:
  `/tptoggle` gates requests and never staff, so there was nothing to override.

### Fixed

- **An instant `/tpa` told the host "on their way" after they had already arrived.** `Teleports`
  announces a landing inside the teleport itself, so on the instant path — an op, or a server with no
  warmup — "X has arrived" printed first and "Accepted, X is on their way" beneath it. The host now
  hears only the arrival. Found by the first two-player run of `/tpauto`, where it was impossible to
  miss because the host had clicked nothing.

## 1.8.0 — 2026-09-12

### Added

- **`api/panels` — who draws on the inventory screen.** Four things wanted that left margin —
  vanilla's recipe book, LegendQuest's two panes and Factions' panel — and none of them could see
  each other. There is no free space to guess at: vanilla's potion effects render at
  `leftPos + imageWidth + 2`, and JEI's tooltips fire underneath anything drawn there. So a mod says
  *what* it wants to draw and Standards says *where*, **one pane at a time**, sliding the inventory
  across the way the recipe book already does.

  The occlusion check is one comparison and no reflection: an inventory that is off centre means
  somebody else took the left, which catches LegendQuest whether or not it has heard of the seam.

  **Held for LegendQuest to adopt before release**, because a pane written by whoever designed the
  API demonstrates it rather than proves it. That review returned four gaps, two questions and a
  correction — themeable frames, content-driven height, a release that a pane can claim, and a
  warning that a consumer's own click hook can silently disable the host's.

- **The build stamp.** Every jar records the commit, branch, time and Minecraft line it was built
  from, and the server logs it on start. Version equality is not build equality: between two bumps a
  version number names many different builds, and a stale jar reporting the right version is
  indistinguishable from a fresh one without this.

- **Right-click a button for a row of children**, and **categories** — a button that holds others
  and does nothing itself.

  `/home` left-clicks home and right-clicks to a button per home. Warps are a category: there is no
  sensible default warp, so the whole button is the list. An action declares its children as a
  server-side function, so the client draws what it is told rather than deriving commands — the same
  rule the action list itself follows.

  **Right rather than left for the expansion**, because left must keep running the command: a
  `/home` button that stopped going home the day it gained a list of homes would be a regression
  dressed as a feature. A button with children wears a corner mark and says so in its tooltip,
  since nobody guesses at right-click on a button that already does something.

  One expansion open at a time — several would be a tree drawn sideways, and the bar's value is
  being readable at a glance.

- **A bare `/home` with exactly one home goes there, whatever it is called**, and when it cannot
  guess it offers the list as **clickable buttons**. Found by a player who owned homes named one,
  two and three, watched `/home` refuse all of them, and set a fourth called "home" to work around
  it. Server-side, so it helps people typing rather than only people clicking.

- **The drawn bar, keybinds, and `ClientActions.run`.** A column of buttons down the left of the
  inventory — left because the right belongs to JEI in nearly every modpack — drawn from whatever
  the server said this player may do, lit when a switch is on, with a hint under the icon.

  Keybinds for the same actions, **unbound by default**, because a mod claiming keys on install is
  how conflicts start. Each mod registers its own the ordinary way — a `KeyMapping` must exist at
  client startup, before anything knows which server it is talking to, so the seam cannot conjure
  one — and calls `ClientActions.run(id)`, which is where the availability check lives so a key and
  a button cannot disagree about whether an action is on offer.

  All of it behind a `Dist.CLIENT` entrypoint, so a dedicated server never loads a rendering class.
  With the whole client half absent, every command still works.

- **`api/actions` — the seam other mods put buttons on**, and `/actions`, which is that bar for a
  client that has no bar.

  An **action**, not a button, because a button and a keybind are two triggers for one thing.
  Registered once in common setup: the server reads the availability predicate, the client reads the
  icon. Additive like the chat decorators — several mods contribute without contradicting — and
  ordered by the same rule, priority as closeness to the anchor.

  **An action runs a command.** There is deliberately no serverbound payload anywhere in the seam,
  so permissions, cooldowns, warmups, config switches and logging all already work with no second
  code path to drift. It follows that an action must be something a vanilla player could type.

  **`/actions` makes it work on a vanilla client.** Chat click events are plain vanilla components,
  so a row of `[Fly] [God] [Home]` in chat is a working set of buttons with no mod at all — lit when
  a switch is on, dim when off. Asked for by a gamemaster mod whose rule is that only the server and
  the operator need anything installed, and the honest answer turned out to be yes.

  Actions carry **state**, not just availability: the bar says what you *are*, not only what you may
  do. That is worth more than another button in a tool where half the bugs are the game and the
  operator disagreeing about whether you are hidden.

- **The optional client channel carries its first payload** — a clientbound *what may I do* set, so
  a modded client can draw buttons for the commands a player actually has. Server-side only so far;
  the buttons themselves come next. A vanilla client never receives it and loses nothing.

  Guarded twice, because this is the failure that kicks vanilla players at login and it has bitten
  two sibling mods already: every send goes through `Net.sendIfAble`, and the registration is a
  single chained expression because `optional()` returns a **clone** — assigning the registrar and
  calling `optional()` on it separately silently registers a *required* channel.

  It says what to draw, never what is allowed. The server re-checks on the command, so a stale set
  gets you a button that fails, which is what typing the command would have got you.

### Fixed

- **A pane could not claim a mouse release, so a drop target lost the item.** `mouseReleased`
  returned `void`; vanilla reads a release outside the inventory's own bounds with an item on the
  cursor as *throw it on the floor*, and a pane is outside those bounds by construction. Carrying an
  item to LegendQuest's spellbook slot dropped it on the ground. The signature is `boolean` now.

  ⚠ A consumer compiled against the old signature does not fail loudly — it silently stops
  overriding, and the default runs instead.

- **`/rank` reported the default group as granted when it was merely the default**, and a long name
  sprawled over its icon on the action bar.

- **A group provider handed a null player logged an ERROR on every self-test run.** Behaviour was
  always right — the seam treats a throwing provider as ungrouped — but a healthy run that shouts is
  a log people learn to ignore. Two providers needed the guard, and the second was only found by
  reading the log after fixing the first.

- **`gradlew` was committed non-executable**, so a fresh clone on Linux could not build. `/mnt/d` is
  drvfs and cannot represent the mode, which is why nothing noticed for months.

### Changed

- **`{term.prefix}` now means "the prefix of whichever mod owns this line".** Factions contributes
  eighty-odd messages through `Lang.contribute` and every one of them opened with it, so a faction
  claiming a chunk announced itself as **[Standards]**. A mod gets its own identity by declaring
  `term.<modid>.prefix` and nothing else. Resolved at render time rather than by rewriting the
  defaults, because `messages.yml` is merged rather than overwritten — editing the defaults would
  have fixed a fresh install and left every existing one unchanged.

- **`iconFile` and `bannerFile` for 26.2's reshaped mod list**, alongside `logoFile` for older
  loaders. Without them the row has no icon at all.

## 1.6.0 — 2026-09-07

### Added

- **`api/vanish` can now set the state, not just read it** — `Vanish.hold(player, key, held)`.
  Requested by LegendQuest's StoryTeller, whose possession feature was using spectator mode and
  finding it the wrong tool: a spectator flies, noclips and has input semantics of its own that
  fight the feature, where a vanished player has a real grounded body that a possessed creature can
  actually follow.

  **Named holds rather than a boolean.** More than one thing can want somebody hidden at once, and
  the loser of a plain boolean is whoever releases second — a storyteller who had already typed
  `/vanish` before a scene would be revealed when the scene ended, undoing their own choice. Each
  caller holds under its own key and releases only its own; the player is hidden while any hold
  stands. `/vanish` is a holder too, and `/vanish off` during somebody else's hold now says it did
  not reveal you rather than reporting "off" while you are still invisible.

- **Mobs no longer target a vanished player.** A gap found by StoryTeller asking what vanish
  guaranteed before claiming it, rather than by a test. Everything else was in place — hidden,
  unpushable, still solid, still falling — and a zombie chasing an invisible man gave the game away
  as completely as being seen. A `LivingChangeTargetEvent` listener rather than a third mixin.
  `vanishTargeted` restores the old behaviour.

  **Both halves, because neither is enough alone.** Every acquisition path runs through
  `Mob.setTarget`, so refusing the event stops anything *new* — but a mob that already had you never
  calls it again and keeps coming. So vanishing also clears the target of anything hunting you
  within 64 blocks, once, as you disappear. Clearing rather than un-angering: an angered mob simply
  tries to re-acquire, and re-acquisition is refused.

## 1.5.0 — 2026-09-06

### Added

- **`api/reputation` — what named groups think of a player.** The third seam after the economy and
  chat decoration, and it exists for the economy's reason: *two* mods wanted to grant the same fact.
  Chronicler wants a reputation reward and an availability condition on quests; StoryTeller wants
  `/st reward <player> rep <standing> <n>` beside xp, karma and money.

  A **standing** is one named group's opinion of one player — `survivors`, `the_hospital`. It is not
  membership (groups answers that), not a moral axis (the whole point is that the hospital and the
  raiders can disagree about you), and not permission.

  Exactly **one provider holds it**, highest priority winning outright, because a standing is a
  single fact and two stores disagreeing is worse than either. Standards registers at
  `BUILTIN_PRIORITY` so a dedicated mod displaces it. Standings are created on first use — a quest
  naming `the_hospital` makes it exist, with no registry to maintain — and names are normalised in
  the facade so `The_Hospital` cannot become a second group nobody notices.

  `ReputationEvent` fires after a change lands, carrying **both** values, because almost every
  useful reaction is about a threshold being crossed rather than the new number.

  `/rep`, `/rep list`, `/rep top`, `/rep set`, `/rep add`. Named **bands** in config give messages a
  word instead of a number, and are deliberately absent from the API: a consumer branching on
  "friendly" would break the day an owner renamed it.

  Stored in `SavedData`, like balances, because the useful questions are about somebody offline.

## 1.4.0

**Tested with two clients before release**, which found six bugs the self-test structurally could
not reach — a `/sudo` that told the caller nothing, `/condense` counting the wrong thing and
leaving ghost items, `/world` landing on the Nether roof, `/butcher` skipping exactly the modded
mobs it exists to clear, and `/nick` refusing your own name. Each is described under **Fixed**.

### Added

- **`/nick`, `/realname` and `/whois`.** A nickname replaces your name **in chat only** — the tab
  list and the nameplate keep the real one, and that is the design rather than a limitation. It is
  what keeps a nickname a flourish instead of a disguise, and it means "who is that" is answerable
  by anyone who glances at tab without knowing a command exists. Nicknames wear a `~` by default.

  **A nickname may not be another player's real name, nor another player's nickname**, checked
  against every name the server has seen rather than who is online — impersonating somebody who is
  asleep is the version that works, since they are not there to object. The rule lives in the store,
  not the command, so an admin setting one for somebody else goes through the same door.

  `/realname` is open to **everyone** on purpose: if only staff can tell who somebody is, the
  feature is a disguise. Colour codes need `standards.nick.color`; without it they are stripped
  rather than refused, because somebody who pasted a code they did not know about wanted the word.

- **`/i` and `/item`** — give yourself a stack. *This reverses a NO in `COMMANDS.md`*, which had
  reasoned that vanilla's `/give` covers it and "the short alias is the only draw". The short alias
  **is** the draw, and in a mod whose stated thesis is that muscle memory is the product, that is
  sufficient — the owner was still reaching for `/i` months after the verdict. A bare `/i stone`
  gives a full stack, capped at what the item really stacks to. Op-gated; vanilla's `/give` is
  untouched.

- **`/tpx`, `/tphere` and `/tppos`** — the admin teleports, at `/tpx` rather than `/tp` because
  merging onto vanilla's literal would leave the winner depending on mod load order. They exist
  beside vanilla for two reasons: a **permission node** instead of an op level, so a builder can be
  trusted with them without also getting `/stop`; and `/tppos` takes a dimension without needing
  `/execute in` first. They route through the normal teleport machinery, so they get safe landing
  and a `/back` trail.

- **`/motd`, `/rules` and `/info`** — owner-written text, as numbered keys in `messages.yml`
  (`msg.rules.1`, `.2`, …) printed until a number is missing. **No second file format**: that file
  already handles colours, vocabulary and upgrades without eating your edits, and a `rules.txt`
  would need all of it again. The MOTD also prints on join, last, so the other join lines do not
  push it off the screen.

- **`/butcher` and `/killall`** — clear mobs in a radius. What it refuses to touch is the whole
  command: never players, never tamed animals, never named mobs, and never anything the game marks
  as deliberately placed. Passive mobs only if you add `all`.

- **Per-kit access — `/kitaccess <kit> <everyone|ops|permission>`.** An op-only kit of test gear,
  or a rank's daily kit, without hand-editing permissions for each one.

  This also **closes a hole**. Per-kit nodes existed, but they were gathered once at server start,
  and a kit created since then had none — which the check read as "open to everybody". A new
  VIP kit was therefore claimable by the whole server until the next restart, and no grant or deny
  could close it, because there was nothing to grant. Access now travels with the kit, so it
  applies the moment the kit exists.

- **`NODES.md`** — every permission node with its default, **generated** from the source by
  `python3 scripts/nodes.py`. Plus `/standards nodes`, which lists what a running server has
  actually registered, including the start-up-built ones no static list can know.

- **Automatic promotions — a guest ladder that runs itself.**

  ```toml
  startingGroup = "guest"
  promotions = ["guest -> regular after 24h and 2h played"]
  ```

  **Two clocks, because they answer different questions.** *Real time* since we first saw somebody
  asks for patience — a few minutes is enough to lose the fly-by griefer who is on another server
  by now, and it costs an honest new player nothing. *Played time* asks them to have actually done
  something, and is counted **only while they are not AFK** — unlike Minecraft's own `PLAY_TIME`
  statistic, which happily counts a player idling in a corner all night, which is exactly the
  promotion you did not want to give. Give both and both must pass.

  `startingGroup` is **not** `defaultGroup`: that one is consulted last for everybody and nobody is
  a member of it, while this is real membership a player can be promoted *out of*. A player who
  already has a group is left alone, so an admin's ranking is never undone by a later login.

  Conditions are a seam rather than a fixed pair — a vote, a website purchase, a moderator's nod are
  the same shape as a clock, and `Rule.satisfiedBy` is the only place that decides.

  Configure a rule under LuckPerms and the server **says so at startup** instead of silently doing
  nothing, and names LuckPerms' own `tracks` as the equivalent. The warning only appears when rules
  exist.

- **Eight more from the catalogue**, clearing every MAYBE that was worth building:

  - **`/repair` `/fix`** — mend the held item, or `/repair all`. Says so when the item cannot be
    damaged rather than reporting success on a stack of cobblestone.
  - **`/more`** fills the held stack; **`/condense`** merges partial stacks and is open to
    **everyone**, because it creates nothing. Deliberately *not* EssentialsX's nine-ingots-to-a-block
    conversion: that is a crafting operation and `/craft` already exists.
  - **`/itemname`** and **`/itemlore`** — `&` colours work; lore adds a line at a time, because a
    set-everything command needs a separator and whichever character were chosen is the one
    somebody wants in their text.
  - **`/powertool` `/pt`** — bind a command to an item, run it by right-clicking. A **staff**
    shortcut, distinct from LegendQuest's `/bind`, which is a game ability on an item. Dispatched
    as the holder with the holder's permissions, so it can never be an escalation.
  - **`/motd` `/rules` `/info` take placeholders** — `{player}` (their nickname if they have one),
    `{name}`, `{rank}`, `{playtime}`, `{world}`, `{online}`, `{max}` — so the welcome can greet
    somebody properly instead of shouting at the room. The full list is in the header of
    `messages.yml`. A placeholder that does not exist is **reported in the log rather than shown to
    a player**, which is the unfilled-placeholder guard below catching its second bug.
  - **`/rank` on its own is open to everyone**, and answers only about the person asking: what you
    are, and what you are working towards — *"next: regular — needs 18m more and 45m more played"*.
    Needing an operator to tell you your own rank made the ladder something happening **to** a
    player rather than something they were climbing. The editing subcommands stay op-gated.
  - **`/depth` `/compass`** — redundant with F3, *except* on a server running `reduced_debug_info`,
    where players have no coordinates or bearing at all. Separate nodes, so you can give out a
    compass and not a Y coordinate.
  - **`/world` `/worlds`** — same X and Z, different dimension. **Does not scale coordinates**:
    that rule belongs to portals, and dividing by eight silently would be wrong exactly when it
    mattered.
  - **`/sudo`** — run a command as somebody **with their permissions**. *This reverses the
    catalogue's reasoning*: `/execute as` does **not** cover it, because brigadier checks
    permissions at parse time against whoever typed the line. `/sudo` parses against the target, so
    it can fail — and that refusal is the answer. It is how you test what a rank can really do
    without asking somebody to log in, which cost a two-client session last time.
  - **`/playtime` `/leaderboard`** — time online and **not AFK**, so an AFK farm does not climb the
    board. The same counter promotions wait on.

### Fixed

- **`/sudo` told the caller nothing.** The target saw the refusal as though they had typed it —
  correct — but from the asking side an attempt and a refusal looked identical. It now reports the
  outcome, and distinguishes **refused** from **no such command**: brigadier reports a permission
  refusal as *"Unknown or incomplete command"*, which is true for the target and useless for you.

- **`/condense` counted the wrong thing, and left ghost items.** It reported items *moved* — two
  stacks of 32 said "32" — when what a player wants to know is **slots freed**. And a fully drained
  stack was left in its slot at zero count, which a client can render as a phantom item.

- **`/world` could land you on the Nether roof.** Your Y carried across, so arriving from above the
  clouds put the safe-landing search on top of the bedrock ceiling: a perfectly safe landing
  somewhere nobody is meant to stand. The Y is now clamped to the destination's own `logicalHeight`.

- **`/butcher` skipped the mobs it exists to clear.** ZombieMod names every zombie (hidden) and
  marks some persistent, so both "somebody's mob" guards fired on the whole horde. **Mods use
  custom names as a data channel** and nothing can tell that from a player's name tag — hence the
  new `force` tier, which drops those two guesses and keeps the three certainties.

- **`/nick <your own name>` was refused as impersonation.** Offline UUIDs are case-sensitive, so
  the name cache holds `Sablednah` and `sablednah` as two players and your own name matched the
  other. Your own name now clears the nickname instead — nobody has ever meant "impersonate
  myself".

- **A bare `/nick` said "Unknown or incomplete command".** It now shows what chat calls you, with a
  clickable `[Clear]`.

- **A message could reach a player with a placeholder still in it.** `/kitaccess` raised
  `msg.kit.unknown` without its `{list}` argument, so an admin was told *"No kit called x. Try:
  {list}"*, braces and all — four other call sites passed it and one did not. `Lang.fmt` now warns
  once per key when it renders a line that still contains one, so the next of these is found in
  the log rather than by a player.

- **Colour codes in a nickname could not be typed at all.** Brigadier's `word()` accepts letters,
  digits and `_.+-` and stops dead at `&`, so `standards.nick.color` gated a feature that was
  unreachable — the second time this exact trap has cost a feature, after the permission wildcards
  and `*`. Both are now `greedyString` split in code. `CLAUDE.md` records it as a rule: any
  argument that can contain punctuation must not be `word()`.

## 1.3.0

### Added

- **A built-in permission handler**, for servers with no permissions mod. One line in
  `neoforge-server.toml` — `permissionHandler = "standards:permissions"` — and `/rank` appears:
  groups with inheritance, per-player grants, `standards.home.*` wildcards, an explicit deny that
  beats everything, and a default group everybody is in without being put there.

  It is **one more handler, not a Vault.** NeoForge's `PermissionAPI` is already the facade and the
  owner picks the active handler by name, so this is dormant unless chosen and a server running
  LuckPerms is untouched. Nothing in Standards' own config turns it on; a second switch beside
  NeoForge's would be the arbitration layer this deliberately avoids.

  The gap it fills is that NeoForge's default handler answers every question with the node's own
  default, so on a server with no permissions mod **you cannot grant anybody anything** —
  `standards.fly` is op-or-nothing, and a builder cannot have `/craft` without also getting
  `/stop`.

  `/rank user <player> info` and `/rank check <player> <node>` say **which rule answered**, not
  just yes or no: `standards.home.others = yes (from donor, via standards.home.*)`. Every hour lost
  to a permissions system is spent asking why a player has something.

- **Permission groups are groups.** They are published through the groups API as `standards:role`,
  so putting somebody in `moderator` gets them their nodes, a chat tag (add `standards:role` to
  `chat.groupTagKinds`) and visibility to any other mod, in one edit with no second list to keep in
  sync. LuckPerms cannot do that half — its groups are a permissions concept and nothing else on
  the server can ask about them — and it is the reason this exists rather than being a smaller copy
  of LuckPerms.

- `/standards permissions` — which handler is actually answering. The first thing to check when a
  gated command has quietly vanished for everybody, because a permissions manager whose storage
  failed to start answers false to everything and the whole mod looks broken with nothing on screen
  to say why.

### Fixed

- **A newly granted command rendered red and would not tab-complete** until the player
  reconnected. The grant itself always worked — the server re-checks permissions on every command
  it parses — but the client holds a command tree sent once on join, so a player told "you have
  `/craft` now" typed it, saw *"unknown command"* in red, and reported it broken. Almost nobody
  presses enter through a red line. `/rank` now resends the tree on every edit.

  One residue is a client behaviour and cannot be reached from a server: a line already sitting in
  the chat box keeps its old colouring until you touch it. Type a character and it repaints.

### Notes

- `/rank` and `/perm` are the same tree. **`/perm` is not reliably ours**: LuckPerms claims it as
  an alias of `/luckperms`, so on a server carrying both, a bare `/perm` runs LuckPerms' help while
  our subcommands still work. `/rank` is claimed by nothing.

- The self-test is at **403 checks** *(as of 1.3.0; see 1.4.0 for the current figure)*, including the resolution order in both directions, the
  wildcard command forms, and a round trip through `PermissionAPI` itself. Beyond that it was
  driven with two clients against the dev server: a genuine non-op was refused an op-gated node,
  kept an everyone-node, was granted `standards.craft` — which defaults to *nobody*, so not even an
  operator has it ungranted — and got a crafting table.

## 1.2.0

### Added

- **Minecraft 26.1.2 and 26.2**, on their own branches — `mc26.1` and `mc26.2` beside `main` for
  1.21.11. All three carry the same 362 self-test checks and the same behaviour; see
  `CROSS-VERSION.md` for what each version drop actually moved.

- **`api/vanish/`** — `Vanish` and `VanishEvent`, so a mod that draws something *on* a player can
  take it down when they vanish.

  A `/vanish`ed player kept their LegendQuest nameplate: a floating name hanging over nobody, which
  gives a vanish away as completely as being seen would. Standards cannot fix that itself — it
  hides a player by answering `false` from `broadcastToPlayer`, which covers the player and nothing
  attached to them, and "hide entities near a vanished player" would catch other people's holograms
  and miss a plate that tracks from a distance. Which entities *belong to* a player is only
  answerable by whoever spawned them.

  Both halves matter: ask `Vanish.isVanished` when you create the decoration, for a player who logs
  in already hidden, **and** listen for `VanishEvent`, for one who vanishes mid-session. A
  spawn-time check alone is exactly what leaves the nameplate hanging. `Vanish.hiddenFrom` is the
  per-viewer form for staff holding `standards.vanish.see`, and `Vanish.anyVanished()` is a
  one-field-read bail-out for per-tick callers. See `VANISH-API.md`.

- **A saved-data migration for 26.1 and later**, and a **line in the log saying what came off
  disk** — `Standards: loaded 14 home(s) across 2 player(s), …`.

  26.1 changed two things at once. `SavedDataType`'s id became an `Identifier`, so
  `standards_kits.dat` became `standards/kits.dat` — *and* per-dimension data left the world root
  for `world/dimensions/minecraft/overworld/data/`. Fixing only the filename writes a perfect copy
  into the world-global folder, beside the scoreboard and the weather, where nothing reads it.
  Nothing errors either way, because a missing saved-data file is not an error, it is a new world.
  Every home, warp, kit, mailbox, mute, balance and group would have vanished silently.

  The boot line exists because an empty store and a store that failed to load are indistinguishable.
  A write is not a success until something reads it back.

### Fixed

- **The required NeoForge version is no longer whichever build it was compiled on.** It was derived
  from `neo_version`, so building against a newer NeoForge to match a test client quietly declared
  `[26.2.0.72,)` and locked out everyone below it. `neo_version_min` now carries the floor and drops
  the trailing build counter, which is the only part of a NeoForge version that says nothing about
  compatibility — `[1.21.11]` gets `[21.11,)`, `[26.1,26.2)` gets `[26.1,)`, `[26.2,26.3)` gets
  `[26.2,)`.

## 1.1.1

### Added

- **`Claims.griefAllowed(level, pos)`** — may a *non-player* modify blocks here? A creeper
  cratering a wall, a zombie chewing a door, another mod's griefing mob.

  Asked for by ZombieMod, which had no player to pass to `mayModify` — membership, trust lists and
  admin bypass all mean something for a person and nothing whatever for a zombie — and was
  therefore deriving the rule from `owner()`. That is exactly the duplication `GROUPS-API.md`
  warns against: a land mod should get to say that mobs may grief a war zone but not a home claim,
  and a mob mod should not have to decide that on its behalf.

  Defaults to precisely what a consumer would have derived, so adopting it changes no behaviour
  until a provider says otherwise.

  **It fails closed, alone among these seams.** Everywhere else a broken provider permits, on the
  grounds that wrongly permitting a build can be undone. Here wrongly permitting means a mob eats
  somebody's base while nobody is watching, and that cannot — so a provider that throws stops the
  griefing rather than licensing it.

  *Diagnostic worth knowing: mobs mysteriously refusing to break anything means a claims provider
  is throwing, not that the mob mod is broken.*

## 1.1.0

**The combat API**, plus the seam it turned out to need. Both were built because two other mods
asked for them the same day, which is the only reason to build an API at all.

### Added

- **`api.combat` — combat tagging.** Being hit by a player puts you in a fight, and while it lasts
  the escape hatches are closed. A teleport out of a fight is not a clever play; it is the fight
  not happening, and whoever was winning has no recourse.

  Three rules, each invisible until it is wrong. **An attacker starts a tag, not damage** — fall,
  drowning, cactus, fire and freezing never tag anybody, which is what stops a player trapped in a
  protected claim being sealed in by the very feature meant to protect them. **Tags extend, never
  overwrite** — twelve seconds of PvP then a zombie for eight is still twelve, or a shorter tag
  would rescue exactly the person fleeing. **Pets are directional** — their wolf biting you is
  them fighting you through a proxy, but you hitting their wolf is not, so nobody can lock you in
  combat by shoving a pet in front of you.

  Per-kind durations and per-kind teleport blocking. `pveBlocksTeleport` is **off** by default: on
  a peaceful server a skeleton must not block `/home`, while a player hitting you must.
  `standards.combat.bypass` for staff, a permission rather than an op check.

- **`api.combat.Harm` — may this player harm that one?** Asked once, centrally, for player-on-player
  damage, so a mod that only deals damage needs no code at all. The explicit call is for hostile
  things that are *not* damage — a curse, a snare, a summon aimed at somebody — which cancelling a
  damage event never stopped. Before this, a faction that had declared itself peaceful was peaceful
  against arrows and defenceless against spells.

  **Any veto denies**, unlike every other seam here, because a refusal is a promise rather than a
  bid. A broken provider fails open: a mod with a bug must not be able to switch combat off for a
  whole server.

- **`Claims.pvpAllowed(level, pos)`** — the *place* half of the same question, for safe zones and
  war zones. Standards checks both ends of a shot, or a safe zone is one bowshot from useless.

- **`Combat.playerBehind(damageSource)`**, public on purpose: resolving who was really behind a hit
  through arrows and pets is something several mods need, and two implementations of it eventually
  disagree in a way nobody can reproduce.

### Notes

LegendQuest builds against this, and Factions registers `factions:pvp` on it.

## 1.0.1

Everything here came out of walking through every command by hand with two and then three real
clients. None of it was reachable by the self-test, which is excellent at "does this compute the
right answer" and blind to "has anything ever called it".

### Added

- **`/back list`.** `/back` is a stack, not a bookmark: every teleport pushes an entry and `/back`
  pops the newest, so two idle `/jump`s after a `/home` put two rungs between you and the place you
  meant. `/back <n>` was the answer and was unusable, because using it meant counting in your head.
  Each row now carries the dimension, the coordinates, **how far away it is** — "the one 40 blocks
  away" is a thought somebody has, "the one at -122, 71, 908" is not — and **the command that made
  it**.
- **A reason on `/pay`.** `/pay Steve 500 half of what we dug`. Money that turns up with no
  explanation is money the recipient treats as a bug, and it is carried into the mailbox when they
  are offline, so a payment made on Tuesday still explains itself on Friday.
- **A logo**, at last.

### Changed

- **Teleport trail entries are labelled by the command that made them**, taken at the dispatcher
  rather than passed as a parameter. Any mod that teleports a player during a command gets a
  labelled entry without knowing this exists — Factions' `/f home` shows up as `/f home` and
  Factions has never heard of the mechanism.
- **`/group disband` is now its own command, and `/group leave` refuses to do it.**

- **`/group disband` is now its own command, and `/group leave` refuses to do it.** An owner
  An owner walking out took every member's shared homes with them, on a word one keystroke away
  from the one that means "I am done with this". Factions already refused the same move; groups
  now agree with it. An owner *alone* in a group still just leaves — friction there protects
  nobody, and would only mean learning a second command to undo a mistake.

### Fixed

- **An unedited message now follows the mod on upgrade.** `messages.known` recorded only *which*
  keys had been offered, so a wording fix in a new version reached servers that had never run the
  old one and nobody else — the file kept the old text forever with nothing to suggest why. It now
  records the value shipped alongside each key, which is what lets an upgrade tell an owner's edit
  from a line nobody has touched: untouched lines are rewritten, edited ones are left alone.
  *Upgrading installs have no record of what they were shipped, so the first start after this
  change only takes the record; refreshing begins from the next one.*
- **A group name or tag could carry colour codes into everyone's chat.** They are printed on other
  people's screens by the chat decorator, so they are untrusted input in the same way a chat line
  is — arriving through a door nobody was watching. Codes are now stripped where the group is
  stored, so every route in is covered. `&k` was the sharp end: an obfuscated tag is unreadable
  noise on every line its members speak, and `&k&l` measured four of the five allowed characters
  while displaying none.

## 1.0.0 — first release

Server essentials for NeoForge 1.21.11, and an economy other mods can drive. **Everything works on
an unmodded client** — no client mod, no resource pack, nothing to install for players.

### Why it exists

Two complaints, taken seriously:

- **FTB Essentials has no `/top`.**
- **Both it and EssentialsX make `/fly` and `/god` pure toggles**, with no explicit `on` / `off` —
  which makes them unusable from a command block, a datapack, or another mod's skill. A toggle in
  that position is a coin flip that grounds the player mid-air half the time.

So every switch in this mod takes `on` / `off` / `toggle`, with or without a target:

```
/fly            /fly on            /fly @a on
/god Steve      /god Steve off
```

That one decision is why the rest of the mod looks the way it does.

### What you get

**Movement** — `/top`, `/bottom`, `/jump`, `/back` with a multi-step trail, `/spawn`, `/setspawn`,
`/playerspawn`. Warmups with a ticking countdown, cancel-on-move, cancel-on-damage, and a
safe-landing search that refuses rather than dropping you in lava.

**Homes and warps** — per-player limits granted by permission node, an overwrite escape hatch when
you hit the ceiling, and nothing deleted when an admin lowers a limit.

**Teleport requests** — `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpalist`, with clickable
Accept and Deny buttons and, crucially, **narration to both parties**: told when it is accepted,
told when they land, and told *why* when it is cancelled.

**Economy** — `/balance`, `/pay`, `/baltop`, `/eco`, with a provider API. Standards registers at a
negative priority so a dedicated economy mod displaces it without either side knowing.

**Groups** — a lightweight built-in group system with shared homes, chat tags and teleport relief
between members, published through an API other mods can provide instead.

**The rest** — kits defined in-game by equipping yourself, mail, `/msg` with ignores and social
spy, mutes and tempbans, `/vanish`, `/invsee`, portable workstations, AFK with an idle timer,
`/smite`.

### Things worth knowing

**Every string is yours.** `config/standards/messages.yml` holds every player-facing message, and
`{term.*}` keys let you re-skin vocabulary wholesale — set `term.balance` to "credits" and every
money message follows. New keys merge in on upgrade without touching your edits.

**Commands you turn off are unregistered, not refused.** A greyed-out tab-complete entry for
something the server will never run is a lie the player discovers by trying it.

**`/vanish` is genuinely hidden** — off the tab list, unhittable by arrows, unpushable, invisible
to `/msg` and absent from tab-completion. The world's reactions stay visible on purpose: a chest
you open still animates.

**Decorated chat lines are not signed.** If a chat decorator is registered, those lines are
composed server-side and sent as system messages, so client-side reporting and blocking do not
apply to them. Undecorated chat is untouched. See `CHAT-API.md`.

### With no permissions mod

Everything works, because Standards asks NeoForge's `PermissionAPI` rather than any particular
mod. But NeoForge's default handler cannot *grant* anything, so the five portable workstations —
which default to "nobody" on purpose — never appear at all. `stationAccess` and
`backOnDeathAccess` let such a server say who they are for. A permissions mod overrides both.

### For other mods

Five seams, all soft dependencies: `Economy`, `Chat` decorators and routers, `PlayerSwitches`,
`Groups` and `Claims`. Plus `Lang.contribute()`, so a mod's strings land in the same
`messages.yml` — one catalogue for the whole server.

### How it was tested

326 self-test checks run on every server start, a 150-item hand walkthrough by two and sometimes
three players, and an RCON battery of 57 live assertions.

Fifteen real bugs came out of the walkthrough that the self-tests could not see — among them
`/top` landing on the Nether roof, `/back` being impossible for a flying player, `/me` bypassing
mutes, colour-code injection through player text, and the self-test leaking its own fixtures into
the live server.
