#!/bin/bash
# setup.sh — Copy iOS Localizable.strings and convert to Android strings.xml
# Run once from the EPCQRGenerator-Android/ directory before building.
# Usage:  cd EPCQRGenerator-Android && ./setup.sh

set -e

echo "╔══════════════════════════════════════════╗"
echo "║   EPC QR Generator — Android Setup       ║"
echo "╚══════════════════════════════════════════╝"
echo ""

IOS_DIR="../EPCQRGenerator-3"
STRINGS_CACHE="ios_strings"

# ── Step 1: cp the .strings files from iOS project ──────────────────────────
echo "▶ Step 1: Copying iOS .strings files..."
mkdir -p "$STRINGS_CACHE"

for lang in en de fr ko bg hr cs da nl et fi el hu ga it lv lt mt pl pt ro sk sl es sv id; do
  src="${IOS_DIR}/${lang}.lproj/Localizable.strings"
  dst="${STRINGS_CACHE}/${lang}.strings"
  if [ -f "$src" ]; then
    cp "$src" "$dst"
    echo "  ✓ cp ${lang}.strings"
  else
    echo "  ✗ Not found: ${src}"
  fi
done

echo ""

# ── Step 2: Convert .strings → strings.xml using Python ─────────────────────
echo "▶ Step 2: Converting to Android strings.xml..."

python3 << 'PYEOF'
import os, re

CACHE   = "ios_strings"
RES_DIR = "app/src/main/res"

# iOS lang code -> Android resource folder
LANG_MAP = {
    "en": "values",    "de": "values-de",  "fr": "values-fr",  "ko": "values-ko",
    "bg": "values-bg", "hr": "values-hr",  "cs": "values-cs",  "da": "values-da",
    "nl": "values-nl", "et": "values-et",  "fi": "values-fi",  "el": "values-el",
    "hu": "values-hu", "ga": "values-ga",  "it": "values-it",  "lv": "values-lv",
    "lt": "values-lt", "mt": "values-mt",  "pl": "values-pl",  "pt": "values-pt",
    "ro": "values-ro", "sk": "values-sk",  "sl": "values-sl",  "es": "values-es",
    "sv": "values-sv", "id": "values-in",  # Android uses 'in' for Indonesian
}

def convert(src, dst_dir):
    os.makedirs(dst_dir, exist_ok=True)
    entries = []
    with open(src, encoding="utf-8") as f:
        for line in f:
            line = line.rstrip()
            stripped = line.strip()
            if not stripped or stripped.startswith("/*") or stripped.startswith("//"):
                continue
            m = re.match(r'^"([^"]+)"\s*=\s*"(.*)"\s*;\s*$', line)
            if not m:
                continue
            key   = m.group(1)
            value = m.group(2)
            # dots/hyphens → underscores for Android resource names
            akey  = re.sub(r'[\.\-]', '_', key)
            # XML-escape
            value = value.replace("&", "&amp;")
            value = value.replace("<", "&lt;")
            value = value.replace(">", "&gt;")
            value = value.replace("'", "\\'")
            # iOS %@ → Android %s
            value = value.replace("%@", "%s")
            # Two %d args → positional so Android doesn't warn
            if value.count("%d") == 2:
                value = value.replace("%d", "%1$d", 1).replace("%d", "%2$d", 1)
            entries.append((akey, value))

    out_path = os.path.join(dst_dir, "strings.xml")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n')
        f.write('    <string name="app_name">EPC QR Generator</string>\n')
        for k, v in entries:
            f.write(f'    <string name="{k}">{v}</string>\n')
        f.write('</resources>\n')
    return len(entries)

for lang, adir in LANG_MAP.items():
    src = f"{CACHE}/{lang}.strings"
    if not os.path.exists(src):
        print(f"  ✗ Missing: {src}")
        continue
    n = convert(src, f"{RES_DIR}/{adir}")
    print(f"  ✓ {lang:3s}  →  {adir}/strings.xml  ({n} strings)")

print()
print("  ✓ All string resources generated!")
PYEOF

echo ""
echo "▶ Done! Open the project in Android Studio and build."
echo "  Re-run ./setup.sh whenever you update the iOS .strings files."