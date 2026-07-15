#!/usr/bin/env bash
# 테스트 로그 생성기 — 관제 파이프라인을 통제된 상태로 테스트합니다.
# 사용법: ./gen-logs.sh <소스> <건수> [몇분전]
#   ./gen-logs.sh fw 100        # 지금 시각으로 방화벽 로그 100줄 (정상)
#   ./gen-logs.sh fw 500        # 많이 → '급증' 시뮬레이션
#   ./gen-logs.sh auth 20 29    # 29분 전 시각으로 → '수집 중단' 시뮬레이션
#   (특정 소스를 아예 안 만들면 = 그 소스 완전 중단)
set -euo pipefail
SRC="${1:?사용법: ./gen-logs.sh <소스(fw|web|auth 등)> <건수> [몇분전]}"
N="${2:-50}"
AGE="${3:-0}"
DIR="$(cd "$(dirname "$0")" && pwd)/logs"
mkdir -p "$DIR"
# 타임스탬프(몇 분 전). GNU date 우선, 안 되면 현재 시각.
TS="$(date -d "-${AGE} minutes" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date '+%Y-%m-%d %H:%M:%S')"
for i in $(seq 1 "$N"); do
  printf '%s src=%s seq=%d level=info msg="test event"\n' "$TS" "$SRC" "$i" >> "$DIR/$SRC.log"
done
echo "생성: $SRC +${N}줄 @ ${TS} (누적 $(wc -l < "$DIR/$SRC.log")줄)"
