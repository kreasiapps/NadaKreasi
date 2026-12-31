#!/bin/sh
set -eu

deb_dir=${1:?usage: finalize-deb.sh <deb-directory>}
deb=$(find "$deb_dir" -maxdepth 1 -name '*.deb' -print -quit)
if [ -z "$deb" ]; then
    echo "No .deb found in $deb_dir" >&2
    exit 1
fi

work=$(mktemp -d "$deb_dir/.finalize.XXXXXX")
trap 'rm -rf "$work"' EXIT INT TERM
dpkg-deb -R "$deb" "$work/root"

control="$work/root/DEBIAN/control"
python3 - "$control" <<'PY'
import sys
path = sys.argv[1]
lines = open(path, encoding="utf-8").read().splitlines()
required = ["mpv", "libnotify-bin", "xdg-utils"]
out = []
found = False
for line in lines:
    if line.lower().startswith("depends:"):
        found = True
        current = line.split(":", 1)[1].strip()
        parts = [part.strip() for part in current.split(",") if part.strip()]
        replacements = {
            "libasound2t64": "libasound2t64 | libasound2",
            "libpng16-16t64": "libpng16-16t64 | libpng16-16",
        }
        parts = [replacements.get(part, part) for part in parts]
        names = {part.split()[0] for part in parts}
        for package in required:
            if package not in names:
                parts.append(package)
        out.append("Depends: " + ", ".join(parts))
    else:
        out.append(line)
if not found:
    out.append("Depends: " + ", ".join(required))
open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")
PY

desktop_file="$work/root/opt/nadakreasi/lib/nadakreasi-nadakreasi.desktop"
if [ -f "$desktop_file" ]; then
    python3 - "$desktop_file" <<'PY'
import sys
path = sys.argv[1]
lines = open(path, encoding="utf-8").read().splitlines()
out = []
seen = set()
for line in lines:
    if line.startswith("Name="):
        out.append("Name=NadaKreasi")
        seen.add("Name")
    elif line.startswith("Categories="):
        out.append("Categories=AudioVideo;Audio;Player;")
        seen.add("Categories")
    elif line.startswith("StartupWMClass="):
        out.append("StartupWMClass=id-kreasiapps-nadakreasi-MainKt")
        seen.add("StartupWMClass")
    else:
        out.append(line)
if "StartupWMClass" not in seen:
    out.append("StartupWMClass=id-kreasiapps-nadakreasi-MainKt")
open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")
PY
fi

repacked="$work/nadakreasi.deb"
dpkg-deb --root-owner-group -b "$work/root" "$repacked" >/dev/null
mv "$repacked" "$deb"
echo "Finalized $deb"
