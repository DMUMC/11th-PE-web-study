# Week10 배포와 제출 순서

## 1. AWS 준비

EC2와 RDS는 같은 리전과 VPC로 만듭니다. 아래 서비스 파일은 Amazon Linux의 `ec2-user` 계정을 기준으로 합니다.

- EC2: Java 21을 실행할 인스턴스, 키 페어 보관. SSH 22는 내 IP에서 허용합니다.
- API 8080은 과제의 외부 호출/Next.js 프록시가 접근할 수 있도록 설정합니다. 전체 인터넷 공개가 필요한 실습이라면 기간을 제한하고 제출 뒤 닫습니다.
- RDS MySQL: 퍼블릭 액세스 비활성화. 3306의 소스를 **EC2 보안 그룹**으로 지정합니다. DB 엔드포인트에는 `https://`나 포트를 붙이지 않습니다.
- 워크북 비용 조건에 맞는 인스턴스를 선택하고, 생성 전 콘솔에서 예상 요금과 크레딧 적용 상태를 확인합니다.

📸 EC2 실행 상태와 보안 그룹, RDS 사용 가능 상태 및 EC2 보안 그룹을 소스로 지정한 3306 규칙을 저장합니다. 키 파일과 비밀번호는 노출하지 않습니다.

## 2. 빌드와 전송

로컬 PowerShell, `kogmaw/week10/spring`에서:

```powershell
.\gradlew.bat clean build
```

📸 `BUILD SUCCESSFUL`과 테스트 HTML 보고서의 통과 결과를 찍습니다. 실행 JAR는 `build/libs/umcine.jar`입니다.

EC2에 SSH 접속한 뒤:

```bash
sudo dnf install -y java-21-amazon-corretto-headless
java -version
mkdir -p ~/umcine
```

다시 로컬에서 `kogmaw/week10`을 기준으로 아래 예시를 실제 키 경로/IP로 바꿔 실행합니다.

```powershell
scp -i C:/keys/my-key.pem spring/build/libs/umcine.jar ec2-user@EC2_IP:/home/ec2-user/umcine/
scp -i C:/keys/my-key.pem spring/db/schema.sql deploy/.env.example deploy/umcine.service ec2-user@EC2_IP:/home/ec2-user/umcine/
```

## 3. RDS 테이블과 운영 환경 변수

EC2에 MySQL 호환 클라이언트를 설치합니다. Amazon Linux 2023의 예시:

```bash
sudo dnf install -y mariadb105
cd ~/umcine
mysql -h RDS_ENDPOINT -u DB_USERNAME -p --ssl < schema.sql
```

`-p`의 프롬프트에 비밀번호를 입력합니다. 배포 SQL의 DB 이름은 `movie_db`이며 다른 이름을 원하면 SQL과 `DB_NAME`을 함께 변경합니다. SQL은 기존 테이블을 삭제하지 않으며, 기존 테이블의 컬럼을 자동 수정하지도 않습니다.

```bash
cp .env.example .env
chmod 600 .env
nano .env
```

RDS 엔드포인트, DB 사용자/비밀번호, Vercel 주소로 값을 교체합니다. `.env`는 systemd가 읽는 형식이므로 `export`를 붙이지 않습니다. 공백·특수문자가 들어간 값은 큰따옴표로 감쌉니다. JWT 키는 아래 명령으로 생성한 값을 사용하고 재배포해도 유지합니다.

```bash
openssl rand -hex 32
```

`.env`는 Git에 추가하지 않습니다. prod JDBC 연결에는 TLS가 요구됩니다(`sslMode=REQUIRED`). 운영 Hibernate는 `validate`만 수행하므로 테이블이 다르면 실행 로그에서 실패합니다.

## 4. EC2에서 계속 실행

```bash
sudo cp ~/umcine/umcine.service /etc/systemd/system/umcine.service
sudo systemctl daemon-reload
sudo systemctl enable --now umcine
sudo systemctl status umcine --no-pager
sudo journalctl -u umcine -n 80 --no-pager
```

`active (running)`과 Spring 시작 완료를 확인합니다. SSH를 종료하고 다시 접속해 같은 상태인지 확인합니다. 재배포할 때는 새 JAR를 덮어쓴 뒤 `sudo systemctl restart umcine`을 실행합니다.

📸 실행 상태 및 시작 완료 로그를 찍습니다. 환경 변수나 토큰이 보이지 않게 합니다.

외부 브라우저에서 `http://EC2_IP:8080/swagger-ui/index.html`을 엽니다. 실패하면 EC2 8080 규칙, 서비스 로그, RDS 3306 규칙과 DB 값을 차례대로 확인합니다.

## 5. Vercel 배포

GitHub에 week10 코드를 push하고 Vercel에서 저장소를 가져옵니다.

| 항목 | 값 |
| --- | --- |
| Framework | Next.js |
| Root Directory | `kogmaw/week10/web` |
| Install | 기본값 유지 (pnpm 자동 감지) |
| Build | `pnpm build` |
| 환경 변수 | `BACKEND_API_URL=http://16.178.219.175:8080` |
| 환경 변수 | `ENABLE_EXPERIMENTAL_COREPACK=1` |
| Production Branch | 실제 week10 코드를 push한 브랜치 |

`NEXT_PUBLIC_API_BASE_URL`은 설정하지 않습니다. 기존 값이 있다면 제거 후 재배포합니다. 브라우저는 `https://프로젝트.vercel.app/api/...`로 요청하고, Next.js가 EC2로 전달합니다. 브라우저에서 EC2 HTTP 주소를 직접 호출하지 않으므로 Mixed Content가 발생하지 않습니다. Vercel과 EC2 사이의 HTTP 구간은 암호화되지 않으므로 실제 고객용 운영에서는 백엔드에도 HTTPS를 적용합니다.

Vercel 주소를 EC2 `.env`의 `FRONTEND_ORIGINS`에 정확히 반영하고 서비스를 재시작합니다. 여러 출처는 쉼표로 구분하며 경로와 끝 `/`는 제외합니다. 환경 변수의 백엔드 주소를 바꿨다면 Vercel도 재배포합니다.

📸 Vercel 배포 성공 화면/배포 URL과 서비스 화면을 찍습니다. 회원가입→로그인→평점→즐겨찾기→새로고침 후 유지 여부를 실제 배포 주소에서 확인합니다. 자동 재배포 인증이 필요하면 홈 문구를 변경하여 push한 뒤 새 배포 및 바뀐 화면을 저장합니다.

### Vercel에서 백엔드에 연결할 수 있도록 허용

현재 EC2의 8080 규칙이 My IP이면 브라우저에서 Swagger가 열려도 Vercel 프록시는 접속하지 못합니다. 이번 과제에서 여러 사용자의 접속을 확인할 때는 EC2의 애플리케이션용 보안 그룹에서 Custom TCP 8080의 소스를 Anywhere-IPv4 (`0.0.0.0/0`)로 변경합니다. SSH 22는 My IP를 유지하고, RDS 3306은 EC2 연결용 보안 그룹만 허용합니다. 계정/토큰을 다루는 실습용 공개 HTTP API이므로 실습용 정보만 사용하며, 제출·검수가 끝나면 8080을 다시 제한하거나 리소스를 정리합니다. 일반 고객용 운영에서는 백엔드에도 HTTPS를 적용합니다.

### Git 연동 후 문구 변경 실습

첫 배포는 홈의 '영화 목록' 문구로 확인합니다. 배포 성공 후 `src/views/movies/movie-list-page.tsx`의 제목을 '지금 인기 있는 영화'로 변경하고 운영 브랜치에 push합니다. Vercel Deployments에 새 배포가 Ready로 표시되고, 같은 운영 URL에서 변경한 문구가 보이는지 확인합니다. 이미 변경된 로컬 파일로 첫 배포를 하면 전후 비교가 어려우므로 첫 배포 전에는 이 문구를 유지합니다.

## 6. 외부 API 확인과 제출 사진

Swagger 또는 Postman의 Base URL을 `http://EC2_IP:8080`으로 설정합니다. Vercel 프록시 확인은 `https://프로젝트.vercel.app/api`를 Base URL로 사용합니다.

1. `POST /members`: 새 email/password/nickname으로 회원가입, **201** 캡처.
2. `POST /auth/login`: 로그인 **200** 확인. accessToken을 복사하고 사진에서는 가립니다.
3. 토큰 없이 `GET /members/me`: **401** 캡처.
4. Swagger Authorize에 토큰을 입력하거나 Postman Bearer Token에 설정하고 `GET /members/me`: **200** 캡처.
5. `POST /ratings`, body `{"movieId":550,"score":5,"comment":"배포 확인"}`: **201**, 이어서 `GET /members/{memberId}/ratings`: 목록 **200** 캡처.
6. `POST /favorites`, body `{"movieId":550}`: **201** 캡처. 같은 요청을 한 번 더 보내 **409 / FAVORITE409_1** 캡처.
7. `GET /favorites/550`: `isFavorite:true`, `GET /favorites`: 목록을 확인합니다.
8. `DELETE /favorites/550` 뒤 상태가 false이고 목록에서 제거되었는지 확인합니다.

API 사진은 **요청 메서드·외부 URL·실제 응답 HTTP 코드·응답 본문**이 함께 보이게 찍습니다. 문서의 Example Value는 실행 결과가 아닙니다.

한 번에 API 흐름을 확인하고 싶으면 PowerShell 7에서 아래 스크립트를 실행합니다. 매번 새 테스트 회원을 생성하고 검사한 평점/즐겨찾기는 삭제합니다.

```powershell
pwsh -File .\deploy\verify-api.ps1 -BaseUrl http://EC2_IP:8080
pwsh -File .\deploy\verify-api.ps1 -BaseUrl https://프로젝트.vercel.app/api
```

## 7. 비용과 종료 기록

제출 뒤 계속 유지할지 결정합니다. 종료한다면 Vercel 프로젝트, EC2 인스턴스/EBS/퍼블릭 IPv4, RDS 인스턴스/백업·스냅샷 등 이번에 만든 리소스를 콘솔에서 확인하고 정리합니다. RDS 중지는 영구 삭제가 아니며 나중에 다시 시작될 수 있으므로 비용 종료 방법으로 혼동하지 않습니다. 기존 다른 실습 리소스는 구분해서 처리합니다.

📸 비용 확인 화면과 리소스 정리 결과 또는 유지·정리 계획을 기록합니다. 최종 제출에는 프론트 URL, 백엔드 URL, 확인한 기능과 학습 후기를 함께 적습니다.
