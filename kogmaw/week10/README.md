# UMCine Week10

9주차를 바탕으로 Vercel 프론트와 EC2 + RDS 백엔드 배포를 준비한 코드입니다. 실제 AWS/Vercel 리소스 생성과 공개 배포는 아직 수행하지 않았습니다.

## 변경 사항

- `web`: Next.js 유지, `/api/*`를 서버에서 백엔드로 전달하는 rewrite 추가. HTTPS 페이지에서 HTTP EC2 주소를 직접 호출할 때 생기는 Mixed Content 문제를 피합니다.
- `spring`: local/prod 프로필 분리, H2는 테스트 전용 의존성/설정으로 이동, prod는 MySQL + `ddl-auto: validate` 사용.
- `spring/db/schema.sql`: 회원/평점/즐겨찾기 테이블과 외래 키·중복 방지 제약 조건.
- `deploy`: 비밀값 없는 환경 변수 예시, EC2 systemd 서비스, API 확인 스크립트.
- 운영 JWT 비밀키 누락/길이 부족, 재시작 후 토큰 검증, 배포 출처 CORS 테스트 추가.

## 로컬 실행과 검사 (PowerShell)

Java 21, Node.js, pnpm, MySQL이 필요합니다. 작업 디렉터리는 이 README가 있는 `kogmaw/week10`입니다.

```powershell
cd spring
.\gradlew.bat clean build
Invoke-Item .\build\reports\tests\test\index.html
```

MySQL에서 `spring/db/schema.sql`을 실행한 뒤 다음을 실행합니다. 비밀번호는 실제 값으로 설정합니다.

```powershell
$env:DB_USERNAME='root'
$env:DB_PASSWORD='내 로컬 DB 비밀번호'
.\gradlew.bat bootRun
```

기본 프로필은 `local`, 포트는 8080입니다. `DB_URL`로 로컬 MySQL URL을 변경할 수 있습니다. H2 테스트는 외부 MySQL 없이 실행됩니다. 테스트 설정은 운영 JAR에 포함되지 않습니다.

새 터미널에서:

```powershell
cd C:\Dev\11th-PE-web-study\kogmaw\week10\web
pnpm install --frozen-lockfile
pnpm dev
```

브라우저에서 `http://localhost:5173`을 엽니다. 기본 백엔드 대상은 `http://localhost:8080`입니다. 바꾸려면 `.env.example`을 `.env.local`로 복사하고 `BACKEND_API_URL`을 설정한 뒤 Next.js를 재시작합니다. 빌드 검사는 `pnpm build`입니다.

실제 배포 순서와 인증 사진은 [DEPLOYMENT.md](DEPLOYMENT.md)를 따릅니다.

## 배포 전 검증 결과

- 백엔드 Gradle build 성공, 테스트 15개 전부 통과.
- 운영 JAR에 H2 및 application-test.yml이 포함되지 않음을 확인.
- 테스트 프로필로 Spring Boot 서버 시작 확인.
- 프론트 Next.js production build와 TypeScript 검사 통과, production 서버 Ready 확인.
- 로컬/원격 백엔드 rewrite 대상 및 Vercel 백엔드 주소 누락 시 실패 동작 확인.
- API 확인 PowerShell 스크립트 구문 검사 통과.
- 이 실행 환경에서는 별도 프로세스 사이의 로컬 HTTP 접속이 실패하여 실제 브라우저/API 왕복 검사는 완료하지 못했습니다.
- 실제 RDS의 스키마 검증, EC2 외부 API, Vercel 브라우저 기능 검증은 배포 후 수행해야 합니다.
