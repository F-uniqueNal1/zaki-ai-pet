#!/usr/bin/env bash
# Static policy scan: catches release-blocking mistakes before they reach Play.
set -euo pipefail

cd "$(dirname "$0")/.."

errors=0

fail() {
    printf 'FAIL: %s\n' "$1"
    errors=$((errors + 1))
}

pass() {
    printf 'PASS: %s\n' "$1"
}

# 1. No cleartext traffic in the manifest.
if grep -RIn --include='AndroidManifest.xml' 'usesCleartextTraffic="true"' app/src/main; then
    fail "cleartext traffic is enabled"
else
    pass "cleartext traffic is disabled"
fi

# 2. No provider keys or tokens in source or resources.
secret_pattern='(AIza[0-9A-Za-z_-]{20,}|gsk_[0-9A-Za-z]{20,}|sk-[0-9A-Za-z]{20,}|OPENAI_API_KEY[[:space:]]*=[[:space:]]*[^[:space:]]+|GEMINI_API_KEY[[:space:]]*=[[:space:]]*[^[:space:]]+)'
if grep -RInE \
    --exclude-dir=.git \
    --exclude-dir=build \
    --exclude-dir=.gradle \
    --exclude-dir=release \
    --exclude-dir=node_modules \
    --exclude-dir=.wrangler \
    --exclude-dir=dist \
    --exclude-dir=coverage \
    --exclude='policy-scan.sh' \
    --exclude='*.lock' \
    --exclude='.dev.vars.example' \
    "$secret_pattern" .; then
    fail "possible API key or secret committed"
else
    pass "no obvious API keys or secrets found"
fi

# 2b. Worker provider secrets must stay in Wrangler secrets, never committed config.
if grep -RInE \
    --exclude-dir=node_modules \
    --exclude-dir=.wrangler \
    --exclude-dir=dist \
    --exclude='.dev.vars.example' \
    --exclude='README.md' \
    '(GEMINI|GROQ|OPENROUTER)_API_KEY[[:space:]]*=[[:space:]]*[^[:space:]]+' server 2>/dev/null; then
    fail "Worker provider secret committed in server config"
else
    pass "no Worker provider secrets committed"
fi

# 3. No high-risk permissions for a family game.
if grep -RInE 'android\.permission\.(SEND_SMS|READ_SMS|READ_CONTACTS|ACCESS_FINE_LOCATION|ACCESS_BACKGROUND_LOCATION|READ_EXTERNAL_STORAGE|MANAGE_EXTERNAL_STORAGE|QUERY_ALL_PACKAGES)' app/src/main/AndroidManifest.xml; then
    fail "high-risk permission declared"
else
    pass "no high-risk permissions declared"
fi

# 4. Only the launcher activity is exported.
exported_count=$(grep -c 'android:exported="true"' app/src/main/AndroidManifest.xml || true)
if [ "$exported_count" -ne 1 ]; then
    fail "expected exactly one exported component, found $exported_count"
else
    pass "only one exported component"
fi

# 5. No plain HTTP URLs in user-facing string resources.
if grep -RIn 'http://' app/src/main/res/values app/src/main/res/values-ar; then
    fail "plain HTTP URL found in string resources"
else
    pass "no plain HTTP URLs in user-facing strings"
fi

# 6. Kotlin strictness: no non-null assertions or unchecked-cast suppressions.
if grep -RInF --include='*.kt' '!!' app/src; then
    fail "non-null assertion (!!) found in Kotlin source"
else
    pass "no non-null assertions in Kotlin source"
fi
if grep -RInF --include='*.kt' 'UNCHECKED_CAST' app/src; then
    fail "unchecked cast suppression found in Kotlin source"
else
    pass "no unchecked cast suppressions"
fi

# 7. No raw colours outside the design-system theme tokens.
if grep -RInE --include='*.kt' --exclude-dir=theme \
    'Color\(0x[0-9a-fA-F]{6,8}\)|#[0-9a-fA-F]{6}\b' app/src/main/kotlin; then
    fail "raw colour literal found outside design-system theme"
else
    pass "no raw colour literals outside theme tokens"
fi

# 8. RTL anti-patterns: physical margins/alignments and non-mirrored arrow icons.
rtl_pattern='(padding|margin)(Left|Right)|Alignment\.(centerLeft|centerRight|topLeft|topRight|bottomLeft|bottomRight)|TextAlign\.(Left|Right)|\bIcons\.(Filled|Outlined|Rounded|Sharp|TwoTone)\.(ArrowBack|ArrowForward|KeyboardArrowLeft|KeyboardArrowRight)'
if grep -RInE --include='*.kt' "$rtl_pattern" app/src/main/kotlin; then
    fail "RTL anti-pattern found (use start/end, Alignment.CenterStart/End, TextAlign.Start, AutoMirrored icons)"
else
    pass "no RTL layout anti-patterns found"
fi

# 9. No hardcoded user-facing copy in Compose UI.
copy_pattern='Text\(\s*"|text\s*=\s*"|contentDescription\s*=\s*"[^"]'
if grep -RInE --include='*.kt' "$copy_pattern" app/src/main/kotlin; then
    fail "hardcoded UI copy found (move to string resources in en and ar)"
else
    pass "no hardcoded UI copy found"
fi

# 10. English and Arabic string resources must have identical keys.
missing_strings=$(python3 - <<'PY'
import pathlib
import re


def string_keys(path: str) -> set[str]:
    text = pathlib.Path(path).read_text(encoding="utf-8")
    return set(re.findall(r'<(?:string|plurals) name="([^"]+)"', text))


english = string_keys("app/src/main/res/values/strings.xml")
arabic = string_keys("app/src/main/res/values-ar/strings.xml")
print(", ".join(sorted(english ^ arabic)))
PY
)
if [ -n "$missing_strings" ]; then
    fail "English and Arabic string keys differ: $missing_strings"
else
    pass "English and Arabic string keys match"
fi

# 11. Release hardening stays enabled.
if grep -q 'isMinifyEnabled = true' app/build.gradle.kts && grep -q 'isShrinkResources = true' app/build.gradle.kts; then
    pass "release minification and resource shrinking enabled"
else
    fail "release minification or resource shrinking is disabled"
fi

if grep -q 'targetSdk = 36' app/build.gradle.kts; then
    pass "targetSdk is 36"
else
    fail "targetSdk is not 36"
fi

# 12b. AppCompatActivity activities require an AppCompat-descendant theme at startup.
if grep -q '<style name="Theme.Zaki" parent="Theme.AppCompat' app/src/main/res/values/themes.xml &&
    grep -q '<style name="Theme.Zaki" parent="Theme.AppCompat' app/src/main/res/values-night/themes.xml; then
    pass "AppCompat activity themes inherit from Theme.AppCompat"
else
    fail "Theme.Zaki must inherit from Theme.AppCompat for AppCompatActivity"
fi

# 12. Signing material is ignored and never committed.
if grep -q 'keystore.properties' .gitignore && grep -q '\*.jks' .gitignore; then
    pass "signing material is git-ignored"
else
    fail "signing material is not git-ignored"
fi

if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    if git ls-files | grep -E '(^|/)(\.env($|\.)|keystore\.properties$|key\.properties$|.*\.(jks|keystore)$|server/\.dev\.vars($|\.))' | grep -vE '(^|/)(\.env\.example|server/\.dev\.vars\.example)$'; then
        fail "secret or signing file is tracked by git"
    else
        pass "no secret or signing files tracked by git"
    fi
fi

printf '\nPolicy scan finished with %d error(s).\n' "$errors"
if [ "$errors" -ne 0 ]; then
    exit 1
fi
