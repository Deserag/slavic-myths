#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
javac --release 21 -d "$work" src/main/java/org/slavicmyths/world/dimensions/end/StarObservatoryPlan.java tools/star-observatory-qa/{Check,Routes}.java
java -cp "$work" Check
java -Xmx512m -cp "$work" Routes
