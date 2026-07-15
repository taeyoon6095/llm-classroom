package agentteam;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;

// LLM 에이전트 팀 오케스트레이터.
// 기획·설계 = Claude, 개발·테스트 = Codex. 각 단계를 '필요할 때' 하나씩, 또는 한 번에(all) 호출.
// 결과는 out/ 에 저장되어 다음 단계로 이어진다.
public class Main {

    static final Path OUT = Path.of("out");

    public static void main(String[] args) {
        try {
            run(args);
        } catch (Exception e) {
            System.err.println("오류: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(String[] args) throws Exception {
        if (args.length == 0) { help(); return; }
        String stage = args[0];
        String task = args.length > 1 ? args[1] : null;
        Files.createDirectories(OUT);

        // ── 역할 → LLM 매핑 (기본: CLI 모드 = 무료) ──
        // 유료 직접 API로 바꾸려면 아래 두 줄을 SDK 구현으로 교체(README '심화').
        Llm claude = new CliLlm("claude");
        Llm codex  = new CliLlm("codex");

        Agent planner   = new Agent("기획(Claude)",   SYS_PLAN,   claude);
        Agent architect = new Agent("설계(Claude)",   SYS_DESIGN, claude);
        Agent developer = new Agent("개발(Codex)",    SYS_DEV,    codex);
        Agent tester    = new Agent("테스트(Codex)",  SYS_TEST,   codex);

        switch (stage) {
            case "plan"   -> plan(planner, task);
            case "design" -> run(architect, read("plan.md",  "plan"),   "design.md");
            case "dev"    -> run(developer, read("design.md","design"), "code.md");
            case "test"   -> run(tester,    read("code.md",  "dev"),    "test.md");
            case "all" -> {
                plan(planner, task);
                run(architect, read("plan.md",  "plan"),   "design.md");
                run(developer, read("design.md","design"), "code.md");
                run(tester,    read("code.md",  "dev"),    "test.md");
                System.out.println("✅ 전체 파이프라인 완료 — out/plan.md, design.md, code.md, test.md");
            }
            default -> help();
        }
    }

    static void plan(Agent a, String task) throws Exception {
        if (task == null)
            throw new IllegalArgumentException("사용법: plan \"<만들 것>\"  예) plan \"할 일 관리 앱\"");
        run(a, task, "plan.md");
    }

    static void run(Agent a, String input, String outFile) throws Exception {
        System.out.println("▶ " + a.name + " 호출... (" + LocalTime.now().withNano(0) + ")");
        String result = a.run(input);
        Files.writeString(OUT.resolve(outFile), result);
        System.out.println("  ↳ out/" + outFile + " 저장 (" + result.length() + "자)");
        System.out.println("──────── " + a.name + " 결과 ────────");
        System.out.println(result);
        System.out.println();
    }

    static String read(String file, String prevStage) throws Exception {
        Path p = OUT.resolve(file);
        if (!Files.exists(p))
            throw new IllegalStateException("먼저 '" + prevStage + "' 단계를 실행하세요 (out/" + file + " 없음).");
        return Files.readString(p);
    }

    static void help() {
        System.out.println("""
            LLM 에이전트 팀  (기획·설계 = Claude / 개발·테스트 = Codex)

            사용법 (필요할 때 하나씩 호출):
              java -jar agent-team.jar plan  "할 일 관리 앱"   # 기획
              java -jar agent-team.jar design                 # 설계 (out/plan.md 사용)
              java -jar agent-team.jar dev                    # 개발 (out/design.md 사용)
              java -jar agent-team.jar test                   # 테스트 (out/code.md 사용)
              java -jar agent-team.jar all   "할 일 관리 앱"   # 전체 한 번에

            결과는 out/ 에 저장됩니다. 기본은 CLI 모드(무료) — claude/codex CLI 필요.
            """);
    }

    // ── 역할별 시스템 프롬프트 ──
    static final String SYS_PLAN = """
        너는 소프트웨어 기획자다. 요구를 받아 '무엇을 만들지'를 정한다. 코드는 쓰지 않는다.
        출력(한국어): [목표] / [사용자 스토리] / [완료 기준] / [범위 밖]. 데모용 최소 기능으로 간결하게.
        """;
    static final String SYS_DESIGN = """
        너는 기술 설계자다. 주어진 기획으로 '어떻게 만들지'를 설계한다. 코드는 뼈대·시그니처까지만.
        출력(한국어): [데이터 모델] / [API 또는 명령] / [파일 구조] / [실행법]. 단순하게.
        """;
    static final String SYS_DEV = """
        너는 개발자다. 주어진 설계대로 실제 동작하는 코드를 작성한다.
        간결하고 실행 가능한 코드 + 짧은 설명. 과설계 금지.
        """;
    static final String SYS_TEST = """
        너는 테스터다. 주어진 코드를 검토해 문제·엣지케이스를 찾고 테스트 방법을 제시한다.
        출력(한국어): [판정] / [발견한 문제] / [테스트 시나리오] / [개선 제안].
        """;
}
