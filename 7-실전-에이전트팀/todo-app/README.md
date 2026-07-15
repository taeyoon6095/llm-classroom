# todo-app/ — 에이전트 팀이 만드는 곳 (처음엔 비어 있음)

여기에 팀이 실습 중 파일을 만듭니다:
- `PLAN.md` (기획자) · `DESIGN.md` (설계자) · `Todo.java` (개발자) · `REVIEW.md` (검증자)

## 실행 (팀이 완성한 뒤)
```bash
cd 7-실전-에이전트팀/todo-app
javac Todo.java && java Todo
# 브라우저: http://localhost:8080   (종료: Ctrl+C)
```
- 필요: JDK(예: OpenJDK/Temurin 17+). `java -version`으로 확인.
- 외부 라이브러리·빌드도구(Maven/Gradle) 필요 없음 — 단일 파일.
- 인메모리 저장이라 재시작하면 할 일이 초기화됩니다(데모).

> 아직 비어 있으면 `../2-실습.md`대로 팀을 가동하세요(자연어로 부탁, Claude Code면 `/build-todo`도 가능).
> 참고: 이 폴더의 `.class` 컴파일 산출물은 커밋하지 않아도 됩니다.
