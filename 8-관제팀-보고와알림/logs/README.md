# logs/ — 테스트 로그가 쌓이는 곳

`gen-logs.sh`가 여기에 소스별 로그 파일(`fw.log`, `web.log`, `auth.log` …)을 만듭니다.
관제팀의 수집자(`monitor-collector`)가 이 폴더를 읽습니다.

- 정상 만들기: `./gen-logs.sh web 30 0`
- 급증 만들기: `./gen-logs.sh fw 500 0`
- 수집 중단 만들기: `./gen-logs.sh auth 20 29` (29분 전 시각) 또는 그 소스를 아예 안 만들기

> 지금은 비어 있습니다. `../2-실습.md`대로 로그를 만들어 테스트하세요.
> `*.log`는 테스트 데이터라 커밋하지 않는 게 좋습니다(`.gitignore`에 추가 — 0-준비/5 참고).
