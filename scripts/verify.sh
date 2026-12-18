#!/usr/bin/env bash
# Phase verification gate for Zaki.
# Usage: ./scripts/verify.sh
set -euo pipefail

cd "$(dirname "$0")/.."

echo "==> Format check, static analysis, lint, unit tests, debug build"
./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug

if [ -f server/package.json ]; then
    echo
    echo "==> AI Worker typecheck and unit tests"
    if [ ! -d server/node_modules ]; then
        echo "Installing AI Worker dependencies (npm ci)..."
        (cd server && npm ci --no-audit --no-fund)
    fi
    (cd server && npm run check)
fi

echo
echo "==> Static policy scan"
bash scripts/policy-scan.sh

echo
echo "All verification gates passed."
