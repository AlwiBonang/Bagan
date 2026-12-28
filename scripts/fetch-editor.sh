#!/usr/bin/env bash
# Mengambil editor draw.io pada versi terkunci dan menyalinnya ke aset aplikasi.
set -euo pipefail
VERSION="${DRAWIO_VERSION:-v32.3.0}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEST="$ROOT/app/src/main/assets/drawio"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

git clone --depth 1 --branch "$VERSION" https://github.com/jgraph/drawio "$TMP/drawio"
rm -rf "$DEST"
mkdir -p "$DEST"
cp -R "$TMP/drawio/src/main/webapp/." "$DEST/"
# Berkas server dan service worker tidak dipakai di dalam APK.
rm -rf "$DEST/WEB-INF" "$DEST/META-INF" "$DEST"/service-worker.js* "$DEST"/workbox-*
cp "$TMP/drawio/LICENSE" "$DEST/LICENSE-drawio.txt"
echo "Editor $VERSION disalin ke $DEST"
