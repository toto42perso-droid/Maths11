#!/usr/bin/env sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
VERSION=1.4.4.1
cd "$ROOT"
mvn -B clean package
JAR="target/Maths11-${VERSION}-with-dep.jar"
if [ ! -f "$JAR" ]; then
  echo "Assembly jar not found: $JAR" >&2
  exit 1
fi
STAGE="target/Maths11-portable"
rm -rf "$STAGE"
mkdir -p "$STAGE"
cp "$JAR" "$STAGE/Maths11.jar"
cp -R Themes Langues images "$STAGE/"
cp README.md LICENSE.TXT LICENSE_FR.TXT "$STAGE/"
cp scripts/run-linux.sh scripts/run-macos.command "$STAGE/"
cp scripts/run-windows.bat "$STAGE/"
chmod +x "$STAGE/run-linux.sh" "$STAGE/run-macos.command"
(cd "$STAGE" && zip -qr "../Maths11-${VERSION}-portable.zip" .)
echo "Portable package: target/Maths11-${VERSION}-portable.zip"
echo "Ready-to-run folder (upload this folder as a GitHub artifact): target/Maths11-portable/"
