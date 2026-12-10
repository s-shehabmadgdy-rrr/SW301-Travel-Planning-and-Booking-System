#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/classes
find src/main/java -name '*.java' > build/java-sources.txt
javac -encoding UTF-8 -d build/classes @build/java-sources.txt
java -cp build/classes com.team118.travel.App
