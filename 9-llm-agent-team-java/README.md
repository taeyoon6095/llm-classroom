# LLM 에이전트 팀 (Java) — 내가 코드로 LLM을 호출

Java(JAR) 프로그램이 **직접 LLM을 호출**해서 에이전트 팀을 돌립니다.
7·8단계처럼 코딩 에이전트(Claude Code·Codex) 안에서 도는 게 아니라, **내가 필요할 때 `java -jar`로 각 단계를 호출**합니다.

```
기획(Claude) → 설계(Claude) → 개발(Codex) → 테스트(Codex)
```
각 역할이 서로 다른 LLM을 쓰는 **멀티-LLM 팀**. 앞 단계 결과(out/*.md)가 다음 단계 입력이 됩니다.

## 구조
```
src/main/java/agentteam/
  Llm.java      # LLM 호출 인터페이스 (여기만 바꾸면 어떤 LLM이든 붙음)
  CliLlm.java   # claude/codex CLI 호출 (기본, 무료)
  Agent.java    # 역할 = 이름 + 시스템프롬프트 + Llm
  Main.java     # 오케스트레이터 (plan/design/dev/test/all)
build.sh        # 의존성 0 빌드 (javac+jar)
out/            # 단계별 결과(plan.md, design.md, code.md, test.md)
```

## 준비물
- **JDK 17+** (`java -version`)
- **기본(무료) 모드:** `claude` / `codex` CLI 설치·로그인. (별도 API 키 불필요 — 구독/기존 사용량 사용)
- (유료 모드는 맨 아래 "심화" 참고)

## 빌드
```bash
./build.sh          # → agent-team.jar  (Maven·인터넷 불필요)
```

## 실행 — 필요할 때 하나씩
```bash
java -jar agent-team.jar plan  "할 일 관리 앱"   # 기획만
java -jar agent-team.jar design                 # 설계 (out/plan.md 사용)
java -jar agent-team.jar dev                     # 개발 (out/design.md 사용)
java -jar agent-team.jar test                    # 테스트 (out/code.md 사용)
java -jar agent-team.jar all   "할 일 관리 앱"   # 전체 한 번에
```
결과는 `out/`에 저장됩니다. 역할↔LLM 매핑은 `Main.java` 상단에서 바꿉니다.

## tmux로 팀 협업 실시간 보기
`run-tmux.sh`는 tmux에 **역할별 창(pane) 4개**를 띄웁니다. 각 창은 앞 단계 산출물(`out/*.md`)이 나오면 자기 단계를 실행 → **기획→설계→개발→테스트로 창이 순서대로 켜지는 걸** 지켜봅니다(핸드오프 시각화).
```bash
./run-tmux.sh "할 일 관리 앱"
# 분리: Ctrl-b d   /   종료: tmux kill-session -t agentteam
```
- 파이프라인이 **순차 의존**이라 '동시 병렬'은 아님(앞 창이 끝나야 다음 창이 켜짐).
- 각 창에서 실제 응답이 나오려면 `claude`/`codex` CLI가 설치·로그인돼 있어야 합니다.

## 비용
- **기본 CLI 모드 = 무료.** Java가 `claude`/`codex` CLI를 호출 → 별도 API 청구 없음.
- 아래 SDK 모드만 유료(직접 API 호출).

---

## 심화 — 유료 직접 API(SDK)로 바꾸기 (선택)
CLI 대신 API를 직접 호출하려면: ① SDK 의존성 추가(Maven 필요) ② `AnthropicLlm`/`OpenAiLlm` 구현 ③ `Main`에서 교체.

**① `pom.xml` 의존성**
```xml
<dependency><groupId>com.anthropic</groupId><artifactId>anthropic-java</artifactId><version>2.34.0</version></dependency>
<!-- ⚠️ openai-java 버전은 최신으로 확인(central.sonatype.com) 또는 Codex/Claude Code에게 맞춰달라고 -->
<dependency><groupId>com.openai</groupId><artifactId>openai-java</artifactId><version>확인필요</version></dependency>
```

**② `AnthropicLlm.java`** (기획·설계용, 키: `ANTHROPIC_API_KEY`)
```java
package agentteam;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.*;
import java.util.stream.Collectors;
public class AnthropicLlm implements Llm {
    private final AnthropicClient client = AnthropicOkHttpClient.fromEnv();
    public String ask(String system, String user) {
        Message m = client.messages().create(MessageCreateParams.builder()
            .model(Model.CLAUDE_OPUS_4_8).maxTokens(4096L)
            .system(system == null ? "" : system).addUserMessage(user).build());
        return m.content().stream().flatMap(b -> b.text().stream())
            .map(TextBlock::text).collect(Collectors.joining("\n"));
    }
}
```

**③ `OpenAiLlm.java`** (개발·테스트용, 키: `OPENAI_API_KEY`)
> ⚠️ OpenAI SDK 클래스명·버전은 바뀔 수 있음. 컴파일 에러 나면 Codex/Claude Code에게 "최신 openai-java에 맞게 고쳐줘" 하면 됩니다.
```java
package agentteam;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.chat.completions.*;
public class OpenAiLlm implements Llm {
    private final OpenAIClient client = OpenAIOkHttpClient.fromEnv();
    public String ask(String system, String user) {
        ChatCompletion c = client.chat().completions().create(
            ChatCompletionCreateParams.builder().model(ChatModel.GPT_4O)
                .addSystemMessage(system == null ? "" : system).addUserMessage(user).build());
        return c.choices().get(0).message().content().orElse("");
    }
}
```

**④ `Main.java` 교체** (CLI → SDK)
```java
Llm claude = new AnthropicLlm();   // new CliLlm("claude") 대신
Llm codex  = new OpenAiLlm();      // new CliLlm("codex") 대신
```
빌드는 이제 Maven: `mvn -q clean package` → `target/…jar`. (SDK 다운로드에 인터넷 필요, 호출 시 API 요금 발생)

## 확장 아이디어
- 테스트 결과가 "실패"면 개발 단계로 되돌리는 **루프** 추가.
- 개발자가 낸 코드를 실제 파일로 저장하고 `javac`로 컴파일까지 검증.
- 역할별 모델을 환경변수로 선택.
