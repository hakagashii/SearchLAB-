#!/usr/bin/env bash
# Compiles and runs the automated test suite. Usage: ./test.sh
set -euo pipefail
cd "$(dirname "$0")"

rm -rf build/test-classes
mkdir -p build/test-classes
find src/main/java tests -name '*.java' > build/test-sources.txt
javac --release 17 -encoding UTF-8 -d build/test-classes @build/test-sources.txt
java -cp build/test-classes searchlab.tests.TestRunner

# Optional GUI smoke test (needs a display): ./test.sh --ui
if [[ "${1:-}" == "--ui" ]]; then
  java -cp build/test-classes searchlab.tests.UiSmokeTest
fi
