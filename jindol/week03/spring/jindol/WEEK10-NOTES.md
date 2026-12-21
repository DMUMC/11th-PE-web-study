# 10주차 - 배포하고 결과물 완성하기 (Spring Boot)

## 핵심 키워드

### 개발 환경 / 운영 환경
- 환경마다 DB 주소, 허용 Origin, 비밀 값, 스키마 정책이 달라요. 코드는 같아도 설정은 분리해야 해요.
- 이 프로젝트: `application.yaml`(공통) + `application-local.yaml`(로컬 MySQL) + `application-prod.yaml`(RDS) + 테스트용 `application-test.yaml`(H2, `create-drop`).
- 운영은 `ddl-auto: validate`로 두어 운영 데이터의 테이블을 자동으로 바꾸거나 지우지 않아요.

### 빌드 산출물 (JAR)
- 소스 코드를 배포할 실행 형태로 만든 결과물이에요. Spring Boot는 `./gradlew bootJar`로 `build/libs/jindol-0.0.1-SNAPSHOT.jar`를 만들고 `java -jar`로 실행해요.
- 코드와 실행 환경은 별개라서 EC2에도 같은 메이저 버전의 JDK(21)가 필요해요.

### EC2와 RDS
- EC2: 애플리케이션 서버가 실행되는 가상 서버. RDS: AWS가 관리하는 MySQL 같은 DB 서비스.
- 흐름: 프론트 브라우저 → EC2(앱 8080) → RDS(3306). RDS는 퍼블릭 액세스를 끄고 EC2에서만 접근하게 해요.

### VPC와 보안 그룹
- VPC는 AWS 안의 내 가상 네트워크, 보안 그룹은 인스턴스 단위의 방화벽(인바운드 규칙)이에요.
- RDS 보안 그룹의 3306 소스를 `0.0.0.0/0`이 아니라 **EC2 보안 그룹**으로 지정해요. SSH 22번은 내 IP만 허용해요.

### 환경변수와 비밀 값
- DB 비밀번호, JWT 키, `.pem`은 코드/GitHub에 올리지 않고 실행 환경에서 전달해요 (`${DB_URL}`, `${DB_USER}`, `${DB_PW}`).
- `.gitignore`에 `*.pem`, `.env*`를 추가하고 `.env.production.example`만 공유해요. 이미 추적된 파일은 추적 해제 + 비밀 값 교체가 필요해요.

### CORS와 Origin
- 브라우저가 다른 출처의 API 응답을 읽도록 서버가 허용하는 규칙이에요. Origin은 `https://도메인`처럼 스킴+호스트(+포트)만, 경로는 붙이지 않아요.
- 이 프로젝트: `CorsConfig`가 `app.cors.allowed-origins`(환경변수 `CORS_ALLOWED_ORIGINS`, 기본 `http://localhost:5173`)를 허용해요.

## 실습 체크리스트 (로컬에서 한 것)
- [x] 단위/통합 테스트 통과 (`./gradlew test`, H2 테스트 프로필)
- [x] 개발/운영 설정 분리, 운영 `ddl-auto: validate`
- [x] 빌드 산출물(JAR) 생성
- [x] 키 페어/비밀 값 Git 추적 방지 (`.gitignore`, `.env.production.example`)
- [x] CORS 허용 Origin 설정
- [ ] RDS 준비 + EC2에서만 3306 접근 (AWS 계정 필요)
- [ ] EC2에서 JAR 실행, SSH 종료 후에도 API 확인
- [ ] 배포 후 핵심 API 점검, AWS 예상 비용/정리 계획

## 핵심 코드
`application-prod.yaml`
```yaml
server:
  port: 8080
  address: 0.0.0.0
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PW}
  jpa:
    hibernate:
      ddl-auto: validate
```
EC2에서 실행 (예시)
```bash
export SPRING_PROFILES_ACTIVE=prod DB_URL=... DB_USER=... DB_PW=... CORS_ALLOWED_ORIGINS=https://{FRONTEND_ORIGIN}
nohup java -jar jindol-0.0.1-SNAPSHOT.jar > ~/movie-app.log 2>&1 &
tail -n 50 ~/movie-app.log
```

## 트러블 슈팅
**이슈 No.1** 테스트 프로필을 추가하자 `PlaceholderResolutionException`으로 `contextLoads` 실패
- 문제: `src/test/resources/application.yaml`이 `src/main/resources/application.yaml`을 가려서(같은 클래스패스 이름) `app.cors.allowed-origins` 등 공통 설정이 사라짐.
- 해결: 파일명을 `application-test.yaml`로 바꾸고 테스트에 `@ActiveProfiles("test")`를 붙임.

## 학습 후기 질문 (직접 작성)
- 내 컴퓨터에서 성공한 테스트와 외부 주소에서 성공한 요청은 어떤 점이 달랐나요?
- 가장 오래 막혔던 문제와 원인을 찾은 방법은?
