#!/usr/bin/env bash
# Boot the dev server with -Pselftest and report whether both self-tests passed.
#
#   ./scripts/selftest.sh
#
# The spine of cross-version verification. A Minecraft drop's dangerous failures here are all
# SILENT: a command that stops registering because a requires() predicate now returns false, a
# codec that stops round-tripping so every home becomes a hole in the ground, an economy provider
# that no longer wins so money goes quietly into a second ledger, a permission node that resolves
# false for everyone and makes the mod look broken with no error anywhere. Every one of those is
# already asserted by SelfTest. This is what runs it somewhere other than by hand.
#
# ⚠ Asserts PRESENCE, not exact counts. CityWorld measured its own counts wobbling by one or two
# between identical runs; tightening that into an equality assertion produces a test that fails at
# random and teaches everybody to ignore it.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

MC="$(sed -n 's/^minecraft_version=\(.*\)$/\1/p' gradle.properties)"

# The JDK tracks Minecraft: 26.1 ships java-runtime-epsilon and needs 25. Honour a preset
# JAVA_HOME first, then look through the sibling mods' portable JDKs — no repo here carries one.
if [ -z "${JAVA_HOME:-}" ]; then
    case "$MC" in
        # Loom itself needs 21, and compiles for 17 from there.
        1.20.*) if grep -q fabric-loom build.gradle; then want=jdk21; else want=jdk17; fi ;;
        1.*)    want=jdk21 ;;
        *)      want=jdk25 ;;
    esac
    # ../../ as well: a branch checked out in SableCraft-Standards-worktrees/<line> sits one level
    # deeper than the main checkout.
    for candidate in "$ROOT/tools/$want" "$ROOT/../MobHealth-Forge/tools/$want" \
                     "$ROOT/../CityWorld-ReForged/tools/$want" \
                     "$ROOT/../../MobHealth-Forge/tools/$want" \
                     "$ROOT/../../CityWorld-ReForged/tools/$want"; do
        if [ -d "$candidate" ]; then JAVA_HOME="$candidate"; break; fi
    done
    if [ -z "${JAVA_HOME:-}" ]; then
        echo "!! No $want found for Minecraft $MC. Set JAVA_HOME." >&2
        exit 1
    fi
    export JAVA_HOME
fi
export PATH="$JAVA_HOME/bin:$PATH"

# Kept, not a temp file: a failed check is read from here afterwards.
mkdir -p build
LOG="$ROOT/build/selftest-latest.log"
: > "$LOG"

echo ">> Minecraft $MC, JDK at $JAVA_HOME"
echo ">> Booting the dev server with -Pselftest (first run decompiles Minecraft; be patient)"

# Factions is in the build only when its checkout is there (see settings.gradle); otherwise there is
# no second block to wait for, and waiting for one would time out on a green run.
WANT_FACTIONS=0
for d in "../../Factions-ReForged-worktrees/$(basename "$PWD")" ../Factions-ReForged; do
    [ -d "$d" ] && grep -q "include('factions')" settings.gradle && WANT_FACTIONS=1
done
[ "$WANT_FACTIONS" = 1 ] || echo ">> No Factions checkout here: testing Standards alone."

# --stop the server itself once it has answered. Gradle cannot pipe stdin to a dev server, so the
# run is killed once both blocks have appeared rather than asked to shut down politely.
#
# ⚠ In its OWN process group (setsid), and killed as that group. This used to end with
# `pkill -f runServer`, which matches every dev server on the machine - and the sibling mods run
# theirs alongside (on 2026-12-14 a CityWorld session had three up while this ran). Killing
# somebody else's server looks like their session crashing, in a terminal nobody is watching.
# SELFTEST_TASK picks the run: the dev server by default; on the Fabric line, runSelfTest is the
# shipped (remapped) jar on a production server.
TASK="${SELFTEST_TASK:-runServer -Pselftest}"
# 1.20.1 under WSL: a no-op lshw first on PATH, or the server's start-up hardware probe takes ten
# minutes before it says anything (see scripts/wsl-stubs/lshw). On PATH here rather than in
# build.gradle, because Loom's production run task has no environment setting; Gradle and the
# server it forks inherit this one.
if [ -e /proc/sys/fs/binfmt_misc/WSLInterop ] && [ -d scripts/wsl-stubs ]; then
    export PATH="$PWD/scripts/wsl-stubs:$PATH"
fi
setsid bash -c './gradlew $1 --console=plain > "$0" 2>&1 || true' "$LOG" "$TASK" &
GRADLE_PID=$!
stop_run() { kill -- -"$GRADLE_PID" 2>/dev/null || true; }

DEADLINE=$(( $(date +%s) + ${SELFTEST_TIMEOUT:-1800} ))
while true; do
    if grep -qE "Standards self-test (PASSED|FAILED)" "$LOG" 2>/dev/null \
       && { [ "$WANT_FACTIONS" = 0 ] || grep -qE "Factions self-test (PASSED|FAILED)" "$LOG"; }; then
        break
    fi
    # A crash during start-up ends Gradle with BUILD SUCCESSFUL and no verdict at all, so "Gradle
    # finished" without a verdict is a failure too - or this would wait out the whole deadline.
    if grep -qE "^FAILURE: |Failed to initialize server|Preparing crash report|^BUILD (SUCCESSFUL|FAILED)" "$LOG" 2>/dev/null; then
        grep -aE "Caused by|Exception caught|Critical injection" "$LOG" | sort -u | head -5 >&2 || true
        echo "!! The server failed to start." >&2
        tail -40 "$LOG" >&2
        stop_run
        exit 1
    fi
    if [ "$(date +%s)" -gt "$DEADLINE" ]; then
        echo "!! Timed out waiting for the self-test." >&2
        tail -40 "$LOG" >&2
        stop_run
        exit 1
    fi
    sleep 5
done

stop_run

echo
grep -E "self-test (PASSED|FAILED)" "$LOG" | sed 's/^.*\]: //' | sed 's/^/   /'
grep -E "  ✗ " "$LOG" | sed 's/^.*\]: //' | sed 's/^/   /' || true

if grep -q "self-test FAILED" "$LOG"; then
    echo
    echo "!! A self-test failed on Minecraft $MC." >&2
    exit 1
fi
if ! grep -q "Standards self-test PASSED" "$LOG"; then
    echo "!! Standards' self-test did not run at all." >&2
    exit 1
fi
# The VERDICT, not the block's heading. This waited for the heading plus two seconds, then found no
# "FAILED" because the block was still running, and called it green: 2 of 268 had failed.
if [ "$WANT_FACTIONS" = 1 ] && ! grep -q "Factions self-test PASSED" "$LOG"; then
    echo "!! Factions' self-test did not run at all." >&2
    exit 1
fi
echo
if [ "$WANT_FACTIONS" = 1 ]; then echo ">> Both green on Minecraft $MC."; else echo ">> Green on Minecraft $MC."; fi
