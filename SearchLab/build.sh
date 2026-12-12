#!/usr/bin/env bash
# Builds SearchLab.jar (requires JDK 17 or newer). Usage: ./build.sh
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
  echo "Gabim: javac nuk u gjet. Instaloni JDK 17 ose më të ri." >&2
  exit 1
fi

echo "==> Pastrimi"
rm -rf build
mkdir -p build/classes

echo "==> Kompilimi (target Java 17)"
find src/main/java -name '*.java' > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt

echo "==> Paketimi i SearchLab.jar"
cat > build/MANIFEST.MF <<EOF
Manifest-Version: 1.0
Main-Class: searchlab.app.SearchLabApp
Implementation-Title: SearchLab
EOF
jar --create --file SearchLab.jar --manifest build/MANIFEST.MF -C build/classes .

echo "==> Gati: $(pwd)/SearchLab.jar"
echo "    Nisja:  java -jar SearchLab.jar"
