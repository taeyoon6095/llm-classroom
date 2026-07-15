#!/usr/bin/env bash
# 의존성 0 — javac + jar 만으로 실행 가능한 JAR을 만든다. (Maven·인터넷 불필요)
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir -p build
javac -d build src/main/java/agentteam/*.java
jar cfe agent-team.jar agentteam.Main -C build .
echo "빌드 완료 → agent-team.jar"
echo "실행 예) java -jar agent-team.jar all \"할 일 관리 앱\""
