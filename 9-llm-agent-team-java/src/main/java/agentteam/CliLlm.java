package agentteam;

import java.util.List;

// 이미 설치된 claude / codex CLI에 위임한다 = 별도 API 요금 없음(구독·기존 사용량 사용).
// 두뇌를 유료 API로 바꾸려면 이 클래스 대신 SDK 구현으로 교체(README '심화').
public class CliLlm implements Llm {

    private final String tool; // "claude" 또는 "codex"

    public CliLlm(String tool) { this.tool = tool; }

    @Override
    public String ask(String system, String user) throws Exception {
        String prompt = (system == null || system.isBlank() ? "" : system + "\n\n") + user;

        // ⚠️ 비대화(1회 응답) 호출. 플래그는 CLI 버전에 따라 다를 수 있음 → `claude --help`/`codex --help` 확인.
        List<String> cmd = switch (tool) {
            case "claude" -> List.of("claude", "-p", prompt);
            case "codex"  -> List.of("codex", "exec", prompt);
            default -> throw new IllegalArgumentException("알 수 없는 도구: " + tool + " (claude|codex)");
        };

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true); // 표준오류도 함께 캡처
        Process p = pb.start();
        String out;
        try (var in = p.getInputStream()) {
            out = new String(in.readAllBytes());
        }
        int code = p.waitFor();
        if (code != 0) {
            throw new RuntimeException(
                tool + " 호출 실패(exit " + code + "). CLI 설치·로그인 상태를 확인하세요.\n--- 출력 ---\n" + out);
        }
        return out.trim();
    }
}
