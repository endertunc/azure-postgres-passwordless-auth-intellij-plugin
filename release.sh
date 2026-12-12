#!/usr/bin/env bash
set -euo pipefail

version="${1:?usage: ./release.sh <version>, for example ./release.sh 0.2.0}"

git diff --quiet && git diff --cached --quiet || { echo "Commit or stash your changes first." >&2; exit 1; }

sed -i.bak "s/^pluginVersion = .*/pluginVersion = $version/" gradle.properties && rm gradle.properties.bak
git diff --quiet || git commit -am "chore: release $version"
git tag "v$version"
git push origin HEAD "v$version"
