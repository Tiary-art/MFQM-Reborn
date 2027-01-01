#!/bin/bash
set -eu
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 17 -d "$out" ../dev-001/src/main/java/dev001/*.java core/*.java tests/*.java
java -ea -cp "$out" dev002.Check
