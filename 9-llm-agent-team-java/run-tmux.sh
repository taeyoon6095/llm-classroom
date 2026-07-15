#!/usr/bin/env bash
# tmux에서 에이전트 팀을 '역할별 창(pane)'으로 띄워 협업을 실시간으로 지켜본다.
# 각 창은 앞 단계 산출물(out/*.md)이 생기면 자기 단계를 실행 → '핸드오프'가 눈에 보인다.
# ※ 단계는 순차 의존(기획→설계→개발→테스트)이라 동시 병렬은 아님.
#    앞 창이 끝나면 다음 창이 켜지는 걸 지켜보는 방식.
# 사용법: ./run-tmux.sh "할 일 관리 앱"
set -e
cd "$(dirname "$0")"
TASK="${1:-할 일 관리 앱}"
S="agentteam"

command -v tmux >/dev/null || { echo "tmux가 필요합니다."; exit 1; }
[ -f agent-team.jar ] || ./build.sh
mkdir -p out && rm -f out/*.md

tmux kill-session -t "$S" 2>/dev/null || true

# 기획(Claude): 즉시 실행
tmux new-session -d -s "$S" -n team \
  "echo '[기획 · Claude]'; java -jar agent-team.jar plan \"$TASK\"; echo; echo '── 기획 완료 ──'; exec bash"
# 설계(Claude): out/plan.md 대기 후
tmux split-window -t "$S" \
  "echo '[설계 · Claude] 기획 대기...'; until [ -f out/plan.md ]; do sleep 1; done; java -jar agent-team.jar design; echo '── 설계 완료 ──'; exec bash"
# 개발(Codex): out/design.md 대기 후
tmux split-window -t "$S" \
  "echo '[개발 · Codex] 설계 대기...'; until [ -f out/design.md ]; do sleep 1; done; java -jar agent-team.jar dev; echo '── 개발 완료 ──'; exec bash"
# 테스트(Codex): out/code.md 대기 후
tmux split-window -t "$S" \
  "echo '[테스트 · Codex] 개발 대기...'; until [ -f out/code.md ]; do sleep 1; done; java -jar agent-team.jar test; echo '── 테스트 완료 ──'; exec bash"

tmux select-layout -t "$S" tiled   # 4개 창을 격자로
echo "tmux 세션 '$S' 생성. 4개 창에서 팀이 순서대로 켜집니다."
tmux attach -t "$S"
# (분리: Ctrl-b d / 종료: 각 창에서 exit 또는  tmux kill-session -t agentteam)
