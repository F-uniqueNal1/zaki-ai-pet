#!/usr/bin/env bash
# Phase verification gate for Zaki.
# Usage: ./scripts/verify.sh
set -euo pipefail

cd "$(dirname "$0")/.."

echo "==> Format check, static analysis, lint, unit tests, debug build"
./gradlew ktlintCheck detekt lintDebug testDebugUnitTest assembleDebug

echo
echo "==> Static policy scan"
bash scripts/policy-scan.sh

echo
echo "All verification gates passed."
