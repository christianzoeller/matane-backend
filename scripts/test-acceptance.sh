#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

output_dir=build/acceptance
venv="$output_dir/venv"
report="$output_dir/TEST-http-acceptance.xml"
mkdir -p "$output_dir"
rm -f "$report"
if [[ ! -x "$venv/bin/python" ]]; then
    python3 -m venv "$venv"
fi
"$venv/bin/python" -m pip install --quiet --disable-pip-version-check -r acceptance/requirements.txt

./gradlew :server:prepareAcceptanceServer
server_dir="$(mktemp -d)"
readiness_file="$server_dir/base-url"
server_log="$server_dir/server.log"
java="${JAVA_HOME:+$JAVA_HOME/bin/}java"
"$java" @server/build/acceptance/server.args "$readiness_file" >"$server_log" 2>&1 &
server_pid=$!

cleanup() {
    local status=$?
    kill "$server_pid" 2>/dev/null || true
    wait "$server_pid" 2>/dev/null || true
    if (( status != 0 )); then
        tail -n 40 "$server_log" >&2
    fi
    rm -rf "$server_dir"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

deadline=$((SECONDS + 30))
until [[ -f "$readiness_file" ]] && IFS= read -r base_url < "$readiness_file"; do
    if ! kill -0 "$server_pid" 2>/dev/null || (( SECONDS >= deadline )); then
        echo "Seeded acceptance server did not start." >&2
        exit 1
    fi
    sleep 0.1
done

"$venv/bin/python" -m pytest acceptance --base-url="$base_url" --junitxml="$report"
