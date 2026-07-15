# DESIGN.md — 기술 설계 (설계자)

## 제약 (데모 — 단순 유지)
- 단일 파일 `Todo.java`. 외부 라이브러리·Maven/Gradle 없음.
- JDK 내장 `com.sun.net.httpserver.HttpServer`, 포트 8080.
- 저장: 인메모리 `LinkedHashMap<Integer, Item>` (삽입 순서 유지). 재시작 시 초기화.
- JSON: 수동 문자열 생성(+ 최소 escape). 파싱도 수동(단순).

## 데이터 모델
```
Item { int id; String title; boolean done; }
```
- id: 1부터 증가(AtomicInteger).

## API
| 메서드 | 경로 | 요청 | 응답 |
|--------|------|------|------|
| GET | `/` | — | HTML(목록+추가폼) |
| GET | `/api/todos` | — | 200 `[{id,title,done}, ...]` |
| POST | `/api/todos` | JSON `{"title":"..."}` 또는 폼 `title=...` | 201 항목 JSON / 400(title 없음) |
| POST | `/api/todos/{id}/toggle` | — | 200 항목 JSON / 404 |
| DELETE | `/api/todos/{id}` | — | 200 `{"deleted":id}` / 404 |

## 파일 구조 (Todo.java 안)
- `Item` (내부 static class)
- `todos`(맵), `seq`(id 생성기)
- `main`: 서버 생성·라우팅 등록·시작
- `handle`: 메서드+경로로 분기
- 헬퍼: `readBody`, `extractTitle`, `esc`(JSON 문자열 escape), `itemJson`, `listJson`, `sendJson`, `sendHtml`

## 라우팅 규칙
- 정규식: `/api/todos/\d+/toggle`(POST), `/api/todos/\d+`(DELETE). id는 경로 3번째 세그먼트.

## 실행법
```
javac Todo.java && java Todo
# http://localhost:8080
```

## 검증 방법 (검증자가 실제 실행)
```
curl -s -XPOST localhost:8080/api/todos -d 'title=장보기'
curl -s localhost:8080/api/todos
curl -s -XPOST localhost:8080/api/todos/1/toggle
curl -s -XDELETE localhost:8080/api/todos/1
curl -s -o /dev/null -w '%{http_code}' -XPOST localhost:8080/api/todos/999/toggle   # 404 기대
```
