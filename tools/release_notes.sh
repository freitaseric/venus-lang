#!/usr/bin/env bash
# Prints the release notes of a version: its section and link in CHANGELOG.md.
# Usage: tools/release_notes.sh 0.3.0
set -euo pipefail

awk -v version="${1:?Usage: tools/release_notes.sh <version>}" '
  index($0, "## [" version "] - ") == 1 { found = 1; next }
  /^## / || /^\[.*\]: / { found = 0 }
  found && (started || NF) { started = 1; print }
  index($0, "[" version "]: ") == 1 { link = $2 }
  END {
    if (!started || !link) {
      print "CHANGELOG.md needs a section and a link for " version > "/dev/stderr"
      exit 1
    }
    print "**Full Changelog**: " link
  }
' "$(dirname "$0")/../CHANGELOG.md"
