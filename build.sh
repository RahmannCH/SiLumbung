#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build
javac --release 17 -d build src/uas/silumbung/*.java tests/*.java
java -cp build uas.silumbung.Verification
jar --create --file SiLumbung.jar --main-class uas.silumbung.Main -C build uas/silumbung
