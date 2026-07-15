package agentteam;

// LLM 호출 추상화. 이 인터페이스만 구현하면 어떤 LLM이든 붙는다.
//  - CliLlm    : 설치된 claude/codex CLI 호출 (무료 — 구독/기존 사용량)
//  - (옵션) SDK : Anthropic/OpenAI API 직접 호출 (유료) — README '심화' 참고
public interface Llm {
    String ask(String systemPrompt, String userPrompt) throws Exception;
}
