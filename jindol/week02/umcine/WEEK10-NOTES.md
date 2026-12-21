# 10주차 - Vercel 배포 (노션에 붙여넣을 내용)

## 🎯 핵심 키워드

### 배포
- **배포란?** 내가 만든 서비스를 다른 사람이 인터넷으로 쓸 수 있는 환경에 올려 제공하는 과정이에요.
- **왜 다른 사람은 내 `localhost`에 접속할 수 없나요?** `localhost`는 "지금 접속하는 컴퓨터 자신"을 가리켜요. 친구가 `localhost:5173`을 입력하면 내 컴퓨터가 아니라 친구 자신의 컴퓨터로 연결돼요. UMCine(Vite 개발 서버)는 내 컴퓨터에서만 돌고 있으니 볼 수 없어요.
- **배포에 필요한 설정**
  - IP 주소와 네트워크: 외부에서 접근 가능한 IP, 방화벽에서 허용할 포트
  - 도메인과 DNS: 도메인 이름 → IP 주소 연결 (`nslookup github.com`으로 조회)
  - HTTPS와 TLS 인증서: 통신 암호화, 인증서 발급·갱신
  - 빌드와 실행 환경, 환경 변수(`VITE_TMDB_ACCESS_TOKEN` 등)

### Vercel
- **사용 이유:** 서버·네트워크·HTTPS를 직접 관리하지 않고, Git 저장소만 연결하면 빌드부터 배포까지 맡겨요.
- **비슷한 서비스:** Netlify, Cloudflare Pages, AWS Amplify, Render, Firebase Hosting, GitHub Pages
- **제공 기능:** Git 연동 자동 배포, Preview 배포, Instant Rollback, `.vercel.app` 기본 도메인 + 자동 HTTPS, 커스텀 도메인, 환경 변수 관리, Web Analytics

## 📢 학습 후기 (초안)
localhost는 내 컴퓨터만 가리키기 때문에 다른 사람에게 보여줄 수 없다는 점이 가장 와닿았어요. 서버, DNS, HTTPS를 직접 다루려면 할 일이 많은데 Vercel은 저장소를 연결하는 것만으로 빌드, 배포, HTTPS까지 해결해 줘서 편했어요. 다만 Vite SPA는 새로고침 시 404가 날 수 있어 `vercel.json`에 rewrite를 추가해야 했고, `.env.local`의 값은 자동 등록되지 않아 Vercel에 직접 넣어야 한다는 점을 배웠어요.

## 💪 미션 기록 - 필수 미션

### 이 프로젝트의 배포 설정 (워크북 예시와 다른 점)
| 항목 | 값 |
|---|---|
| Framework Preset | **Vite** (워크북 예시는 Next.js지만 이 프로젝트는 Vite + TanStack Router) |
| Root Directory | `jindol/week02/umcine` (모노레포 구조라 `./`가 아님) |
| Build Command | `npm run build` (자동 인식) |
| Output Directory | `dist` |
| 환경 변수 | `VITE_TMDB_API_BASE_URL`, `VITE_TMDB_ACCESS_TOKEN`, `VITE_API_BASE_URL` (Production and Preview) |

### 핵심 코드
`vercel.json` — SPA에서 `/movies/123`, `/login` 등을 새로고침해도 404가 나지 않도록 모든 경로를 `index.html`로 보내요.
```json
{
  "$schema": "https://openapi.vercel.sh/vercel.json",
  "rewrites": [{ "source": "/(.*)", "destination": "/index.html" }]
}
```

문구 변경 (3.5) — `src/pages/movies/movie-list-page.tsx`
```diff
-          영화 목록
+          지금 인기 있는 영화
```

### 확인 결과
- 로컬 `npm run build` 성공
- 배포 주소: (배포 후 기입)
- 점검 체크리스트: 목록 / 검색 / 상세 / 로그인 / 회원가입 / 마이페이지 / 즐겨찾기 / 직접 URL 접속·새로고침

## 주의
- `VITE_` 변수는 빌드 시 번들에 포함돼 브라우저에서 노출돼요. TMDB 토큰이 공개돼도 되는 읽기 전용 토큰인지 확인하세요.
- `VITE_API_BASE_URL=http://localhost:8080`은 배포 환경에서 동작하지 않아요. 백엔드가 배포돼 있지 않으면 로그인·즐겨찾기 등은 동작하지 않을 수 있어요.
- 조직(DMUMC) 저장소는 Hobby 플랜에서 비공개 배포가 안 될 수 있어요. 개인 fork를 연결하세요.
