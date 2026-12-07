#!/usr/bin/env bash
#
# Installs the Liquid Glass material into the ASCII-DV project.
#
# Usage:  bash ascii-dv-fix/install-glass.sh
#
# Put the ascii-dv-fix folder into the root of the repository, then run it.
# It copies the sources into the compiled source set, removes the leftovers of
# the demo project if they were copied by mistake, verifies the result and
# commits everything.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
SRC="${SCRIPT_DIR}/com/asciidv"
DST="${REPO_ROOT}/app/src/main/java/com/asciidv"
MAIN="${REPO_ROOT}/app/src/main/java/com/asciidv/MainActivity.kt"

echo "==> repository: ${REPO_ROOT}"

if [ ! -d "${SRC}" ]; then
    echo "ERROR: sources not found in ${SRC}" >&2
    exit 1
fi

# 1. Remove the demo project if it was copied into the app by mistake.
#    Those files declare package com.example.liquidglass and would only
#    produce unresolved references.
STRAY="${REPO_ROOT}/app/src/main/java/com/example/liquidglass"
if [ -d "${STRAY}" ]; then
    echo "==> removing leftovers of the demo project: ${STRAY}"
    rm -rf "${STRAY}"
fi

# 2. Install the material.
echo "==> installing into ${DST}"
mkdir -p "${DST}"
cp -R "${SRC}/." "${DST}/"

# 3. Verify.
echo "==> verifying"
FAILED=0
for f in \
    glass/GlassShader.kt \
    glass/GlassScene.kt \
    glass/LiquidGlass.kt \
    ui/theme/GlassTheme.kt \
    ui/navigation/GlassAppNavigation.kt \
    ui/screens/GlassHomeScreen.kt \
    ui/screens/GlassPlaceholderScreen.kt \
    ui/hig/GlassIcons.kt \
    ui/hig/Components.kt \
    ui/hig/Chrome.kt
do
    if [ -f "${DST}/${f}" ]; then
        echo "    ok   ${f}"
    else
        echo "    MISS ${f}" >&2
        FAILED=1
    fi
done

if ! grep -q "^package com.asciidv.ui.theme" "${DST}/ui/theme/GlassTheme.kt"; then
    echo "    MISS wrong package declaration in GlassTheme.kt" >&2
    FAILED=1
fi

if [ -f "${MAIN}" ]; then
    if grep -q "import com.asciidv.ui.theme.AsciiDVGlassTheme" "${MAIN}" && \
       grep -q "import com.asciidv.ui.navigation.GlassAppShell" "${MAIN}"; then
        echo "    ok   imports in MainActivity.kt"
    else
        echo "    MISS imports in MainActivity.kt, add:" >&2
        echo "         import com.asciidv.ui.navigation.GlassAppShell" >&2
        echo "         import com.asciidv.ui.theme.AsciiDVGlassTheme" >&2
        FAILED=1
    fi
fi

if [ "${FAILED}" != "0" ]; then
    echo >&2
    echo "Installation is incomplete, see the MISS lines above." >&2
    exit 1
fi

# 4. Commit.
if command -v git >/dev/null 2>&1 && [ -d "${REPO_ROOT}/.git" ]; then
    echo "==> committing"
    git -C "${REPO_ROOT}" add -A
    if git -C "${REPO_ROOT}" diff --cached --quiet; then
        echo "    nothing to commit"
    else
        git -C "${REPO_ROOT}" commit -q -m "ASCII DV: Liquid Glass material on AGSL and HIG layout"
        echo "    committed"
    fi

    if [ -n "${PUSH:-}" ]; then
        echo "==> pushing"
        git -C "${REPO_ROOT}" push
    else
        echo "    not pushed. Run: git push"
    fi
fi

echo
echo "==> done. Build with:"
echo "    ./gradlew :app:assembleDebug"
