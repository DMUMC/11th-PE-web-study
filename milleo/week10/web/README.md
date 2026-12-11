# UMCine 10주차 웹 배포

Next.js App Router로 만든 영화 검색·평점 서비스다. 영화 데이터는 TMDB, 회원·즐겨찾기·평점은 같은 주차의 Spring Boot API에서 가져온다. 브라우저는 자기 출처의 `/api`에 요청하고 Next.js Route Handler가 필요한 인증 헤더를 붙여 전달한다.

## 공개 배포

[Vercel 운영 주소](https://milleo-week10-umcine.vercel.app/)

공개 주소에서 영화 목록의 1·2페이지를 열고 ‘오펜하이머’를 검색했다. 검색 결과에서 상세 화면으로 이동한 뒤 새로고침해도 같은 영화가 표시되는 것을 확인했다. 아래는 공개 배포의 영화 목록이다.

![UMCine 공개 배포의 영화 목록](docs/umcine-production.webp)

## 로컬 실행

Node.js 24와 pnpm 12.4.1을 사용한다. 이 폴더에서 다음 명령을 실행한다.

```sh
pnpm install --frozen-lockfile
cp .env.example .env.local
```

`.env.local`에 `TMDB_READ_TOKEN`과 실제 실행 중인 `UMC_BACKEND_URL`을 입력한다. [백엔드 실행 방법](../backend/README.md)을 참고한다. 로컬 FE 주소는 `http://127.0.0.1:39109`다.

```sh
pnpm build
pnpm typecheck
pnpm start
```

## Vercel 설정

| 항목 | 값 |
| --- | --- |
| Framework Preset | Next.js |
| Root Directory | 팀 저장소를 연결하면 `milleo/week10/web`. 이 웹 폴더만 배포하면 `.` |
| Node.js | 24.x |
| Production Branch | `main` |
| Install / Build / Output | Next.js 프리셋 기본값 |
| `ENABLE_EXPERIMENTAL_COREPACK` | `1`. package.json에 고정한 pnpm 사용 |
| `TMDB_READ_TOKEN` | TMDB API Read Access Token. 서버에서만 읽는다. |
| `UMC_BACKEND_URL` | 운영 Next.js 서버가 접근 가능한 Spring Boot API의 기본 주소 |

운영 환경 변수는 Vercel 프로젝트의 Production에 등록한다. 브랜치 프리뷰를 검증할 때는 Preview에도 해당 환경의 값을 등록한다. 변경한 값은 새로 배포한 버전부터 적용된다. 회원 인증 헤더가 전달되므로 공개 운영 API에는 HTTPS 주소를 사용한다.

Git 연동 후 작업 브랜치를 푸시하면 Preview에서 목록·검색·영화 상세를 확인한다. 운영 브랜치 반영 후 Production의 배포 커밋과 운영 주소에서 같은 화면을 확인한다. 환경 설정 단계에서는 실제 토큰, 비밀번호, .env 파일을 저장소에 포함하지 않는다.

[패키지 매니저와 Corepack](https://vercel.com/docs/package-managers) · [빌드 및 Root Directory](https://vercel.com/docs/builds/configure-a-build)
