#!/bin/bash
set -eu
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 17 -d "$out" java/{Bubble,Prototype}.java test/Verify.java
java -ea -cp "$out" dev003.Verify
python analyze.py
