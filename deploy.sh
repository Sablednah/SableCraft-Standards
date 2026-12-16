#!/usr/bin/env bash
# Build Standards AND Factions ReForged and copy both into every CurseForge test instance that
# already carries them, matching each instance to the jar built for its Minecraft version AND its
# loader.
#
# ⚠ The loader is half the match. 1.21.1 exists on NeoForge (standards-X+mc1.21.1.jar) and on
# Fabric (standards-X+mc1.21.1-fabric.jar), and 1.20.1 is Forge, so "the jar for 1.21.1" is not
# one jar. Matching on the version alone put a NeoForge jar into a Fabric instance, which fails at
# launch with a loader error that names neither mistake. The instance's loader comes from its
# minecraftinstance.json, and the jar is checked for that loader's metadata before it is copied.
#
# Both mods, because Factions hard-depends on Standards: deploying one without the other gives a
# NeoForge "missing dependency" screen rather than a test, and a NEW Standards beside an OLD
# Factions starts and then misbehaves somewhere unrelated.
#
# Usage:  ./deploy.sh                       every instance that already has our jars
#         ./deploy.sh 26.2 26.1.2           only those, by folder name
#         STANDARDS_INSTANCE="/path/x" ./deploy.sh    one explicit path (the old behaviour)
#         WITH_FACTIONS=0 ./deploy.sh       Standards alone
#         SKIP_BUILD=1 ./deploy.sh          deploy what is already in build/libs
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
# CurseForge moved its instances to D:\minecraft on 2026-11-03; the old C: path no longer exists.
# Override with INSTANCES_DIR=... for a machine that keeps them elsewhere.
INSTANCES_DIR="${INSTANCES_DIR:-/mnt/d/minecraft/Instances}"
WITH_FACTIONS="${WITH_FACTIONS:-1}"

# No system Java. The JDK tracks the branch's Minecraft line, the same table as scripts/selftest.sh:
# 1.20.x builds on 17, 1.21.x on 21, 26.x on 25. Honour a JAVA_HOME the caller has already set.
if [ -z "${JAVA_HOME:-}" ]; then
    case "$(sed -n 's/^minecraft_version=\(.*\)$/\1/p' "$ROOT/gradle.properties")" in
        # Loom itself needs 21, and compiles for 17 from there.
        1.20.*) if grep -q fabric-loom "$ROOT/build.gradle"; then want=jdk21; else want=jdk17; fi ;;
        1.*)    want=jdk21 ;;
        *)      want=jdk25 ;;
    esac
    # ../../ as well: a branch checked out in SableCraft-Standards-worktrees/<line> sits one level
    # deeper than the main checkout.
    for candidate in "$ROOT/tools/$want" "$ROOT/../MobHealth-Forge/tools/$want" \
                     "$ROOT/../CityWorld-ReForged/tools/$want" \
                     "$ROOT/../../MobHealth-Forge/tools/$want" \
                     "$ROOT/../../CityWorld-ReForged/tools/$want"; do
        if [ -d "$candidate" ]; then export JAVA_HOME="$candidate"; break; fi
    done
    [ -n "${JAVA_HOME:-}" ] || { echo "!! No portable $want found. Set JAVA_HOME." >&2; exit 1; }
fi
export PATH="$JAVA_HOME/bin:$PATH"

# The same choice settings.gradle makes: a worktree uses the Factions worktree of its own name, the
# main checkout the repo beside it. With neither there is no Factions to deploy.
FACTIONS="$ROOT/../../Factions-ReForged-worktrees/$(basename "$ROOT")"
[ -d "$FACTIONS" ] || FACTIONS="$ROOT/../Factions-ReForged"
[ -d "$FACTIONS" ] && grep -q "include('factions')" "$ROOT/settings.gradle" || WITH_FACTIONS=0

# --- which instances -------------------------------------------------------------------------

# The instance's loader, from the same file: baseModLoader.name is "neoforge-21.1.268",
# "fabric-0.20.1-1.21.1" or "forge-47.4.10".
loader_of() {
    python3 - "$1/minecraftinstance.json" <<'PY' 2>/dev/null || true
import json, sys
try:
    d = json.load(open(sys.argv[1]))
    print(((d.get('baseModLoader') or {}).get('name') or '').split('-')[0].lower())
except Exception:
    pass
PY
}

# An instance names its own Minecraft version in minecraftinstance.json, so the mapping is read
# rather than hardcoded — there are four of these now and a hand-kept list would rot.
mc_version_of() {
    python3 - "$1/minecraftinstance.json" <<'PY' 2>/dev/null || true
import json, sys
try:
    d = json.load(open(sys.argv[1]))
    print(d.get('gameVersion') or d.get('baseModLoader', {}).get('minecraftVersion', ''))
except Exception:
    pass
PY
}

targets=()
if [ -n "${STANDARDS_INSTANCE:-}" ]; then
    targets+=("$STANDARDS_INSTANCE")
elif [ "$#" -gt 0 ]; then
    for name in "$@"; do targets+=("$INSTANCES_DIR/$name"); done
else
    # Every instance we have deployed to before — identified by already carrying a standards jar,
    # so a brand new instance is opted in by copying one jar into it once rather than by editing
    # this script.
    while IFS= read -r m; do targets+=("$(dirname "$m")"); done \
        < <(ls -d "$INSTANCES_DIR"/*/mods 2>/dev/null | while read -r d; do
                ls "$d"/standards-*.jar >/dev/null 2>&1 && echo "$d"
            done)
fi
[ "${#targets[@]}" -gt 0 ] || { echo "!! No instances found to deploy to, under $INSTANCES_DIR." >&2; exit 1; }

# --- build -----------------------------------------------------------------------------------

if [ "${SKIP_BUILD:-0}" != "1" ]; then
    echo ">> Building Standards ($(git -C "$ROOT" rev-parse --abbrev-ref HEAD))..."
    "$ROOT/gradlew" build --console=plain
    if [ "$WITH_FACTIONS" = "1" ]; then
        echo ">> Building Factions ReForged..."
        "$ROOT/gradlew" :factions:build --console=plain
    fi
fi

# ⚠ The probe is a RENAME, never a write. Windows lets a running game's jar be WRITTEN while
# refusing to delete it, so cp and cmp both "succeed" and the bytes change underneath a JVM that
# has the old zip mapped. The game then dies later with
#   ZipException: invalid LOC header (bad signature)
# on the first class it loads lazily. That corrupted a Factions jar and crashed a world on
# 2026-09-12, because a hand-rolled copy loop skipped this check.
locked() {
    local victim="$1"
    [ -f "$victim" ] || return 1
    mv "$victim" "$victim.probe" 2>/dev/null && mv "$victim.probe" "$victim" 2>/dev/null && return 1
    return 0
}

# Find the jar built for one Minecraft version on one loader. Filenames carry both:
# standards-1.8.0+mc26.2.jar on NeoForge (and Forge, for 1.20.1), standards-1.13.3+mc1.21.1-fabric.jar
# on Fabric.
jar_for() {
    local suffix=""
    [ "$3" = "fabric" ] && suffix="-fabric"
    ls -t "$1"/*"+mc$2$suffix.jar" 2>/dev/null | grep -v -- '-sources' | head -1 || true
}

# Which loader a jar was built for, read from the metadata inside it rather than its name.
jar_loader() {
    local list; list="$(unzip -Z1 "$1" 2>/dev/null)"
    if   grep -qx 'fabric.mod.json' <<<"$list";               then echo fabric
    elif grep -qx 'META-INF/neoforge.mods.toml' <<<"$list";   then echo neoforge
    elif grep -qx 'META-INF/mods.toml' <<<"$list";            then echo forge
    fi
}

stamp_of() {
    unzip -p "$1" "$2/build.properties" 2>/dev/null | sed -n 's/^commit=\(.*\)$/\1/p' | head -1
}

install_one() {
    local jar="$1" mods="$2" name="$3"
    local base; base="$(basename "$jar")"
    if locked "$(ls "$mods/$name"-*.jar 2>/dev/null | head -1)"; then
        echo "   !! $name: instance is RUNNING — close Minecraft and retry. Nothing copied."
        return 1
    fi
    rm -f "$mods/$name"-*.jar
    cp "$jar" "$mods/"
    # A half-written copy is worse than a loud failure, and a jar that is not a valid zip is worse
    # still: it loads and then throws on the first lazily-loaded class, minutes later.
    if ! cmp -s "$jar" "$mods/$base" || ! unzip -t "$mods/$base" >/dev/null 2>&1; then
        echo "   !! $name: copy did not verify — jar may be corrupt." >&2
        return 1
    fi
    # ⚠ Stamped from the jar in the INSTANCE, never the one in build/libs. Reading the source
    # tells you what was built, which is the question you already knew the answer to; the one
    # worth asking is what is now sitting in the folder the game will load. A write is not a
    # success until something reads it back — the rule this repo learned from a migration that
    # copied a file somewhere nothing reads and logged success.
    echo "   $base  ($(stamp_of "$mods/$base" "$name"))"
}

# --- deploy ----------------------------------------------------------------------------------

fails=0
for inst in "${targets[@]}"; do
    mods="$inst/mods"
    label="$(basename "$inst")"
    # A family convention: an instance whose root holds .sablecraft-no-deploy takes released
    # CurseForge jars only (a modpack's export refers to CurseForge file ids), so it is never
    # deployed to -- found by the scan or named outright.
    if [ -e "$inst/.sablecraft-no-deploy" ]; then
        echo ">> Skipping '$label': it is marked .sablecraft-no-deploy (released jars only)."
        continue
    fi
    [ -d "$mods" ] || { echo ">> $label: no mods folder, skipped"; continue; }

    mc="$(mc_version_of "$inst")"
    [ -n "$mc" ] || { echo ">> $label: cannot read its Minecraft version, skipped"; continue; }
    loader="$(loader_of "$inst")"
    [ -n "$loader" ] || { echo ">> $label (mc $mc): cannot read its loader, skipped"; continue; }

    sjar="$(jar_for "$ROOT/build/libs" "$mc" "$loader")"
    if [ -z "$sjar" ]; then
        echo ">> $label (mc $mc, $loader): no standards jar built for this line — build its branch first, skipped"
        continue
    fi
    built_for="$(jar_loader "$sjar")"
    if [ "$built_for" != "$loader" ]; then
        echo ">> $label (mc $mc, $loader): $(basename "$sjar") is a ${built_for:-unknown} jar — NOT copied" >&2
        fails=$((fails + 1))
        continue
    fi

    echo ">> $label (mc $mc, $loader)"
    install_one "$sjar" "$mods" standards || fails=$((fails + 1))

    if [ "$WITH_FACTIONS" = "1" ]; then
        fjar="$(jar_for "$FACTIONS/build/libs" "$mc" "$loader")"
        if [ -z "$fjar" ]; then
            echo "   .. no factions jar for mc $mc on $loader, skipped"
        elif [ "$(jar_loader "$fjar")" != "$loader" ]; then
            echo "   !! $(basename "$fjar") is not a $loader jar — NOT copied" >&2
            fails=$((fails + 1))
        else
            install_one "$fjar" "$mods" factions || fails=$((fails + 1))
        fi
    fi
done

[ "$fails" -eq 0 ] || { echo; echo "!! $fails deployment(s) failed — see above." >&2; exit 1; }
echo
echo ">> Done. Launch an instance in CurseForge to test."
