package agentteam;

// 역할 에이전트: 이름 + 시스템 프롬프트(역할 지시) + 어떤 LLM을 쓰는지.
// 같은 Agent 틀에 다른 LLM(=다른 제공자)을 꽂아 '멀티-LLM 팀'을 만든다.
public class Agent {
    public final String name;
    private final String systemPrompt;
    private final Llm llm;

    public Agent(String name, String systemPrompt, Llm llm) {
        this.name = name;
        this.systemPrompt = systemPrompt;
        this.llm = llm;
    }

    public String run(String input) throws Exception {
        return llm.ask(systemPrompt, input);
    }
}
