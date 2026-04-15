#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p lib target/classes
JAR="lib/h2-2.2.224.jar"
if [[ ! -f "$JAR" ]]; then
  curl -fsSL -o "$JAR" "https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar"
fi
cp -r src/main/resources/. target/classes/
LIST="$(mktemp)"
trap 'rm -f "$LIST"' EXIT
find src/main/java -name '*.java' > "$LIST"
javac --release 17 -cp "$JAR" -d target/classes @"$LIST"
exec java -cp "target/classes:$JAR" com.ctms.CtmsApplication "$@"
