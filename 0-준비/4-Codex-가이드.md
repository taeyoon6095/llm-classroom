# 0-4. Codex 심화 가이드

> 🧑‍🏫 AI에게: "이 파일 읽고, 내 환경(Codex)에 맞춰 이 프로젝트를 어떻게 쓸지 정리해줘."
> Claude Code만 쓰신다면 건너뛰어도 됩니다. Codex를 쓰거나 둘을 비교하고 싶으면 읽으세요.
> ⚠️ Codex는 업데이트가 잦습니다. 아래 플래그·경로는 **개념 위주**로 보고, 정확한 건 `codex --help`로 확인하세요.
>
> 📦 이 저장소엔 미리 만든 `.codex/` 폴더가 없습니다(0~11만 배포). 아래 대응표·설정 예시·프롬프트 만드는 법을 보고 **직접 만듭니다.** 공통 규칙은 `0-준비/5-실습규칙-공통.md`에 복사해 쓸 수 있게 있습니다.

## Codex vs Claude Code — 핵심 차이
| | Claude Code | Codex |
|---|---|---|
| 규칙 파일 | `CLAUDE.md`(+`@AGENTS.md`) | **`AGENTS.md`** (전역·프로젝트·하위폴더 계층) |
| 전문 지침 | `.claude/skills/` (자동 발동) | **커스텀 프롬프트** + AGENTS.md 섹션 |
| 역할 분업 | `.claude/agents/` 서브에이전트 | AGENTS.md 역할 지시 / 프롬프트로 대체 |
| 단축 명령 | `.claude/commands/` → `/quiz` | 커스텀 프롬프트 → `/이름` |
| 외부 연결 | `claude mcp add` | **`~/.codex/config.toml`의 `[mcp_servers]`** |
| 권한/안전 | `settings.json` allow/ask/deny | **승인 정책 + 샌드박스 모드** |
| 자동/비대화 | (플러그인·스케줄) | **`codex exec "..."`** (자동화의 핵심) |

> 결론: **개념은 같습니다.** "규칙 파일 + 전문 지침 + 외부연결 + 안전장치". 이름과 위치만 다릅니다.

## 1) AGENTS.md — Codex의 심장
Codex는 `AGENTS.md`를 자동으로 읽습니다. 계층이 있습니다:
- `~/.codex/AGENTS.md` (전역, 내 모든 프로젝트 공통)
- 저장소 루트 `AGENTS.md` (이 프로젝트) ← **우리가 쓰는 것**
- 하위 폴더 `AGENTS.md` (그 폴더에서만)
→ 더 구체적인 것이 우선. 이 프로젝트의 루트 `AGENTS.md`에 역할·그라운딩·기억·안전 규칙이 다 들어 있습니다.

## 2) 설정 파일 — `~/.codex/config.toml`
모델·승인·샌드박스·MCP를 여기서 정합니다. 예(개념용):
```toml
model = "gpt-5-codex"          # 사용할 모델 (버전에 맞게)
approval_policy = "on-request" # 언제 사람 승인을 받을지
sandbox_mode = "workspace-write"

[mcp_servers.telegram]         # 외부 연결(예: 텔레그램 MCP)
command = "npx"
args = ["-y", "some-telegram-mcp-server"]
```
> 실제 키 이름·값은 버전마다 다를 수 있으니 `codex --help`와 공식 문서로 확인.

## 3) 안전 — 승인 정책 & 샌드박스
현업에서 가장 중요한 부분입니다. Codex는 **샌드박스(파일·네트워크 제한) + 승인 정책**으로 통제합니다.
- 승인 정책: 대략 `untrusted`(대부분 승인) / `on-failure` / `on-request` / `never`.
- 샌드박스: `read-only`(읽기만) / `workspace-write`(이 폴더만 쓰기) / `danger-full-access`(전체 — 위험).
- **학습 중 권장:** 쓰기는 이 폴더로 제한(`workspace-write`), 승인은 요청 시(`on-request`). 전면 자동(`never`+full-access)은 신중히.
- `--full-auto` 같은 단축이 있지만, 무엇을 하는지 이해한 뒤에 쓰세요.

## 4) 자동화 — `codex exec`
`codex exec "지시"`는 **대화창 없이 한 번 실행**입니다. 4·6단계의 정기 실행(매일 복습, 매주 리포트)에 핵심입니다.
```bash
# 예: 매주 리포트 생성 (cron 등 OS 스케줄러와 결합)
codex exec "progress/log.md 기준 주간 리포트를 output/에 생성해줘"
```
Claude Code에 내장 예약이 없거나 Codex를 쓸 때, **OS 스케줄러(cron) + `codex exec`** 가 표준 자동화 방법입니다.

## 5) 커스텀 프롬프트 (= /quiz 대체)
자주 쓰는 지시는 `~/.codex/prompts/`에 마크다운으로 저장하면 대화 중 `/이름`으로 부를 수 있습니다(버전에 따라). 3단계의 `/quiz`·`/report`를 Codex에선 이렇게 만듭니다.

## 이 프로젝트 6단계를 Codex로 하는 법 (요약)
| 단계 | Codex에서 |
|------|-----------|
| 1 프롬프트 | 동일. 좋은 프롬프트를 `~/.codex/prompts/`에 저장해 재사용 |
| 2 컨텍스트 | `knowledge/`를 그대로 사용. `AGENTS.md`가 그라운딩 규칙을 강제 |
| 3 하네스 | `.claude/skills` 대신 AGENTS.md 역할 섹션 + 커스텀 프롬프트, MCP는 config.toml |
| 4 루프 | 루프 규칙 프롬프트 + `codex exec`(+cron) 자동화. 종료 조건·최대 횟수 필수 |
| 5 챗봇+메모리 | AGENTS.md "기억 규칙" + `memory/learned.md` 읽기/쓰기 (파일이라 동일하게 동작) |
| 6 문서자동화 | `codex exec`로 `output/`에 생성, cron으로 정기화 |

## 실습
```
내 Codex 환경에서 이 프로젝트를 쓰려면 뭘 확인/설정해야 하는지 점검해줘.
AGENTS.md를 잘 읽는지, 이 폴더에 쓰기가 되는지(workspace-write), 그리고
3단계의 /quiz에 해당하는 커스텀 프롬프트를 어떻게 만들지 알려줘.
```

---
> ➡️ 준비 완료! 다음: **`1-프롬프트엔지니어링/1-개념.md`**
