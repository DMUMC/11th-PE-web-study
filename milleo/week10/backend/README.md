# 밀러 · 영화 평점 API 배포

Java 21과 Spring Boot로 회원가입, 로그인, 프로필, 평점, 즐겨찾기를 제공한다. 10주차에는 실행 환경과 데이터베이스 권한을 분리하고 프론트 Origin을 외부 설정으로 받도록 바꿨다.

## 로컬 실행

```sh
./gradlew test bootJar
export DEMO_JWT_SECRET="$(openssl rand -hex 32)"
java -jar build/libs/movie-week10-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

개발 프로필은 루프백 8098과 H2 인메모리 DB를 사용한다. Swagger UI는 `http://127.0.0.1:8098/swagger-ui.html`에서 열 수 있다. 운영 프로필은 MySQL과 별도로 준비한 스키마가 필요하다.

## EC2와 RDS 준비

1. 같은 VPC에 EC2와 RDS MySQL을 준비한다. RDS는 퍼블릭 액세스를 끄고 DB 서브넷 그룹에 서로 다른 가용 영역의 서브넷을 지정한다. DB 보안 그룹은 TCP 3306의 출발지로 API 서버의 보안 그룹만 지정한다. EC2에서 egress를 제한했다면 RDS 보안 그룹으로 향하는 TCP 3306을 허용한다.
2. EC2의 SSH 인바운드는 관리자 IP로 제한한다. API에 접근할 클라이언트에 필요한 포트만 연다. 외부에서 실제 로그인 데이터를 다루는 배포에는 HTTPS를 적용한다. HTTPS 프론트에서 평문 API에 직접 접근하면 브라우저가 혼합 콘텐츠를 차단할 수 있다.
3. EC2에서 RDS 관리 계정으로 빈 데이터베이스 `week10`을 생성하고 `sql/01-schema.sql`, `sql/03-favorite.sql`을 순서대로 한 번 실행한다. 01 스크립트에는 이미 introduction 열이 있다. 02 스크립트는 그 열이 누락된 이전 스키마의 이관용이다. 앱 전용 DB 사용자에게는 이 데이터베이스의 SELECT, INSERT, UPDATE, DELETE 권한만 부여한다.
4. EC2에 Java 21을 설치하고 RDS에서 선택한 CA의 **루트 인증서**를 JVM truststore에 등록한다. JDBC의 `sslMode=VERIFY_IDENTITY`가 인증서 체인과 RDS 호스트 이름을 검사한다. [AWS 인증서 안내](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/UsingWithRDS.SSL.html)
5. 로컬에서 테스트를 통과한 bootJar, `deploy/movie-api.service`, `deploy/prod.env.example`를 EC2로 복사한다. 아래는 Linux 인스턴스에서 실행하는 설치 예시다.

```sh
sudo useradd --system --user-group --no-create-home --shell /usr/sbin/nologin movie-api
sudo install -d -m 0755 /opt/movie-api
sudo install -m 0644 movie-week10-0.0.1-SNAPSHOT.jar /opt/movie-api/movie-api.jar
sudo install -m 0600 prod.env.example /etc/movie-api.env
sudoedit /etc/movie-api.env
sudo install -m 0644 movie-api.service /etc/systemd/system/movie-api.service
sudo systemctl daemon-reload
sudo systemctl enable --now movie-api
sudo systemctl status movie-api --no-pager
```

계정은 최초 한 번만 만든다. `/etc/movie-api.env`에 실제 DB 주소와 계정, DB 비밀번호, 충분한 길이의 임의 JWT 비밀값(`openssl rand -hex 32`), 프론트의 정확한 Origin과 포트를 입력한다. 빈 비밀값은 사용할 수 없다. 서버에는 systemd가 `prod` 프로필을 주입한다. 운영 Hibernate는 `validate`로 기존 테이블만 검사하고 Spring의 시작 시 SQL 초기화도 꺼져 있다. 스키마가 누락되면 원인을 `journalctl -u movie-api`에서 확인한다.

Postman에서 `requests/week10.postman_collection.json`을 가져올 수 있다. 가입 예시는 박다윗, deasoon2004@gmail.com을 사용한다. 비밀번호를 개인 환경에 넣고 로그인 응답의 토큰을 같은 환경의 로컬 `accessToken`에 설정한다.

## 배포 확인

1. FE의 `UMC_BACKEND_URL`에 API 기본 주소를 설정한다. 브라우저가 직접 호출하는 경우 서버의 `FRONTEND_ORIGIN`은 프론트의 스킴·호스트·포트와 일치해야 한다. 경로나 마지막 슬래시는 포함하지 않는다.
2. SSH 세션을 종료하고 별도 클라이언트에서 `/v3/api-docs`를 조회한다. 공개 주소에서 회원가입과 로그인, 인증 전후 `GET /members/me`, 인증 후 평점 또는 즐겨찾기 등록의 상태와 응답을 확인한다.
3. 인증 캡처에는 API 주소와 결과를 남기고 비밀번호, JWT, 키 파일, 비공개 DB 엔드포인트는 가린다.

| 순서 | 요청 | 예상 결과 |
| --- | --- | --- |
| 1 | POST /members | 201, 새 회원 ID |
| 2 | POST /auth/login | 200, Bearer 토큰 발급 |
| 3 | GET /members/me | 토큰 누락 401, 유효한 토큰 200 |
| 4 | POST /ratings | 201, 등록한 평점과 영화 ID |
| 5 | POST /favorites | 201, 즐겨찾기와 영화 ID |

## 과금과 정리

서울 리전에서 EC2 Linux t3.micro(시간당 $0.013), 단일 AZ RDS MySQL db.t4g.micro(시간당 $0.025), 공인 IPv4 한 개(시간당 $0.005), EBS gp3 8GB(GB·월 $0.0912), RDS gp3 20GB(GB·월 $0.131)를 24시간 쓰고 정리한다고 가정하면 약 **US$1.14**다. 월 730시간을 기준으로 저장비를 비례 배분했다. 세금, 추가 백업, 데이터 전송, CPU 크레딧, 할인은 제외한 예시 견적이다. [서울 EC2 단가](https://b0.p.awsstatic.com/pricing/2.0/meteredUnitMaps/ec2/USD/current/ec2-ondemand-without-sec-sel/Asia%20Pacific%20%28Seoul%29/Linux/index.json) · [서울 RDS 단가](https://pricing.us-east-1.amazonaws.com/offers/v1.0/aws/AmazonRDS/current/ap-northeast-2/index.json) · [공인 IPv4](https://aws.amazon.com/vpc/pricing/) · [서울 EBS 단가](https://aws-pricing.com/ap-northeast-2.html)

서울 리전의 EC2/RDS 인스턴스 실행 시간, EBS·RDS 스토리지, 공인 IPv4, 백업 보관과 전송량을 기준으로 예상 비용을 확인한다. 실습 후에는 보관할 데이터와 스냅샷을 결정하고 RDS 삭제, EC2 종료, 남은 EBS·스냅샷과 할당한 Elastic IP를 점검한다. 일시 중지한 RDS는 최대 7일 후 자동 시작하고, 중지 중에도 스토리지와 백업 비용이 남을 수 있다. [EC2 요금](https://aws.amazon.com/ec2/pricing/on-demand/) · [RDS 요금](https://aws.amazon.com/rds/mysql/pricing/) · [RDS 중지 안내](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_StopInstance.html)

## 확인한 범위

밀러의 9주차 테스트 46개를 다시 실행한 뒤 배포 Origin의 허용과 기존 개발 Origin의 차단을 검증하는 두 테스트를 추가했다. 48개가 통과하고 bootJar가 생성됐다. 운영 프로필 JAR와 격리된 로컬 MySQL 8.4에서 브라우저의 회원가입·로그인·내 정보·평점·즐겨찾기 요청을 확인했다. EC2 및 RDS의 실제 배포 주소와 SSH 종료 후 검증은 배포 시 별도로 기록한다.
