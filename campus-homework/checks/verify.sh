#!/usr/bin/env bash
# Requires Maven, JDK 21, Python with playwright and openpyxl.
set -eu
cd "$(dirname "$0")/.."
mvn -B clean verify
export DEMO_TEACHER_PASSWORD=$(python3 -c 'import secrets;print(secrets.token_hex(16))')
export DEMO_STUDENT_PASSWORD=$(python3 -c 'import secrets;print(secrets.token_hex(16))')
export DEMO_PORT=$(python3 -c 'import socket;s=socket.socket();s.bind(("127.0.0.1",0));print(s.getsockname()[1])')
java -jar target/campus-homework-system-1.0.0.jar --spring.profiles.active=demo \
  --spring.datasource.url=jdbc:h2:mem:smoke --server.address=127.0.0.1 \
  --server.port="$DEMO_PORT" --file.upload-dir=target/test-uploads >target/flow.log 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true' EXIT
for n in {1..90}; do
  kill -0 "$pid" 2>/dev/null || { tail -n 30 target/flow.log; exit 1; }
  if curl -fs "http://127.0.0.1:$DEMO_PORT/" >/dev/null; then
    python3 checks/flow.py
    exit 0
  fi
  sleep 1
done
exit 1
