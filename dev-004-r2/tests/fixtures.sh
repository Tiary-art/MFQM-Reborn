#!/usr/bin/env bash
# Offline validation only. Run from dev-004-r2 with Java 17 and Python 3.
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" java/Limit.java ../dev-004-r1/java/{Reference,Still,Bubble}.java ../dev-004-r1/tests/{Gates,Replay}.java tests/Bounds.java
java -cp "$out" Bounds
(cd ../dev-004-r1 && java -cp "$out" Gates && java -cp "$out" Replay)
