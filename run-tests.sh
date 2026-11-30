#!/usr/bin/env bash
set -e

repo_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd -- "$repo_dir/java"
exec ./mvnw test "$@"
