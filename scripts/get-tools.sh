#!/usr/bin/env bash
# Downloads Randoop, which is not available on Maven Central, into lib/.
# Maven downloads every other dependency (JUnit, junit-quickcheck, ...) by itself.
#
# Usage, from anywhere:  scripts/get-tools.sh
# On Windows, run it from Git Bash or WSL.
#
# If GitHub is slow or blocked, download the zip from the URL printed below with a browser
# (or from a mirror), and run:  RANDOOP_ZIP=/path/to/randoop-4.3.4.zip scripts/get-tools.sh
set -euo pipefail
ORIGINAL_DIR=$PWD
cd "$(dirname "$0")/.."

VERSION=4.3.4
JAR=lib/randoop-all-$VERSION.jar
URL=${RANDOOP_URL:-https://github.com/randoop/randoop/releases/download/v$VERSION/randoop-$VERSION.zip}
# SHA-256 of randoop-all-4.3.4.jar in the official release
SHA256=a3e8f8db53a4db6921e50c7da2020a5627e7752bb51bfa604624f14de646d1c4

sha256() {
    if command -v sha256sum > /dev/null; then sha256sum "$1" | cut -d' ' -f1
    elif command -v shasum > /dev/null; then shasum -a 256 "$1" | cut -d' ' -f1
    else echo unknown; fi
}

if [ ! -f "$JAR" ]; then
    mkdir -p lib
    tmp=$(mktemp -d)
    trap 'rm -rf "$tmp"' EXIT
    zip=${RANDOOP_ZIP:-}
    case "$zip" in
        '' | /*) ;;
        *) zip=$ORIGINAL_DIR/$zip ;;
    esac
    if [ -z "$zip" ]; then
        zip=$tmp/randoop-$VERSION.zip
        echo "Downloading Randoop $VERSION from $URL"
        if command -v curl > /dev/null; then
            curl -fL --retry 3 -o "$zip" "$URL"
        else
            wget -O "$zip" "$URL"
        fi
    fi
    # The jar is inside the zip, in a folder named randoop-<version>
    if command -v unzip > /dev/null; then
        unzip -q -o -j "$zip" "*/randoop-all-$VERSION.jar" -d lib
    else
        (cd "$tmp" && jar xf "$zip" "randoop-$VERSION/randoop-all-$VERSION.jar") && mv "$tmp/randoop-$VERSION/randoop-all-$VERSION.jar" lib/
    fi
fi

actual=$(sha256 "$JAR")
if [ "$actual" = "$SHA256" ]; then
    echo "OK: $JAR"
elif [ "$actual" = unknown ]; then
    echo "OK: $JAR (no sha256sum or shasum to check its checksum)"
else
    echo "ERROR: $JAR has checksum $actual, expected $SHA256. Delete it and run this script again." >&2
    exit 1
fi
