# 9주차 API 문서 & 테스트 (Spring Boot)

9주차는 새 API 없이 **기존 API를 Swagger 문서로 옮기고, 테스트 코드를 붙인다.**
응답 형식은 그대로 (`isSuccess, code, message, result`). 🔒 = `Authorization: Bearer {accessToken}` 필요.

## Swagger

| 항목 | 주소 |
|---|---|
| 문서 화면 | http://localhost:8080/swagger-ui/index.html (또는 `/swagger-ui.html`) |
| 문서 JSON | http://localhost:8080/v3/api-docs |

- 의존성: `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.0` (Spring Boot 4 → springdoc 3.x. 워크북 예시 2.8.x는 Boot 3용)
- `SwaggerConfig`: 문서 제목 + `bearerAuth`(HTTP bearer, JWT) 보안 스키마 등록
- 토큰 필요한 API: `@SecurityRequirement(name = "bearerAuth")` → 자물쇠 표시
- `@LoginMember Long memberId`는 `@Parameter(hidden = true)`로 숨김 (안 숨기면 문서에 query 파라미터로 나옴)
- 우리 인증은 **인터셉터 화이트리스트 방식이 아니라** `AuthFilter`(토큰 있으면 memberId 저장) + `@LoginRequired` AOP(붙은 API만 검사)라서 Swagger 경로를 따로 열어줄 필요가 없음

## 문서화한 API

| 태그 | API | 토큰 | 실패 응답 (상태 / code) |
|---|---|---|---|
| 인증 | POST /auth/login | X | 400 COMMON4001, 401 AUTH401_1 |
| 회원 | POST /members | X | 400 COMMON4001, 409 MEMBER409_2 / MEMBER409_1 |
| 회원 | GET /members/nickname/{nickname}, GET /members/email/{email} | X | - |
| 회원 | GET /members/me 🔒 | O | 401 AUTH401_2/3/4, 404 MEMBER404_1 |
| 회원 | PATCH /members/me 🔒 | O | 400 COMMON4001, 401 AUTH401_2/3/4, 409 MEMBER409_1 |
| 평점 | GET /members/{memberId}/ratings | X | 400 COMMON4003, 404 MEMBER404_1 |
| 평점 | POST /ratings 🔒 | O | 400 COMMON4001, 401 AUTH401_2/3/4, 409 RATING409_1 |
| 평점 | PATCH /ratings/{ratingId} 🔒 | O | 400 COMMON4001, 401, 403 RATING403_1, 404 RATING404_1 |
| 평점 | DELETE /ratings/{ratingId} 🔒 | O | 401, 403 RATING403_1, 404 RATING404_1 |
| 즐겨찾기 | POST /favorites 🔒 | O | 400 COMMON4001, 401 AUTH401_2/3/4, 409 FAVORITE409_1 |
| 즐겨찾기 | GET /favorites 🔒 | O | 401 |
| 즐겨찾기 | GET /favorites/{movieId} 🔒 | O | 400 COMMON4003, 401 (없어도 200 + isFavorite false) |
| 즐겨찾기 | DELETE /favorites/{movieId} 🔒 | O | 401, 404 FAVORITE404_1 |
| 영화 기록 | POST /movie-records 🔒 | O | 400 COMMON4001, 401, 409 RATING409_1 / FAVORITE409_1 |

요청 DTO에는 `@Schema(description, example)`을 붙여 Swagger 입력창에 예시 값이 채워진다.

## 테스트

```
./gradlew test                                   # 전체
./gradlew test --tests '*FavoriteServiceTest'    # 하나만
```

- 테스트 DB: `src/test/resources/application.yml` → H2 메모리 DB(`MODE=PostgreSQL`, `ddl-auto: create-drop`), 테스트용 `jwt.secret`
- 의존성: `testRuntimeOnly 'com.h2database:h2'`

| 종류 | 클래스 | 테스트 | 기대 결과 |
|---|---|---|---|
| 단위 (실습 4) | `service/FavoriteServiceTest` | 처음 즐겨찾기 / 중복 즐겨찾기 | 저장 호출 / FAVORITE409_1 + save 호출 안 함 |
| 단위 (미션) | `service/RatingServiceTest` | 같은 영화 평점 중복 등록 | 409 RATING409_1, save 호출 안 함 |
| 단위 (미션) | `service/RatingServiceTest` | 남의 평점 수정 | 403 RATING403_1, 점수/한줄평 그대로 |
| 통합 (실습 5) | `controller/FavoriteApiTest` | 토큰 없이 등록 / 정상 등록 / 중복 등록 / 안 한 영화 여부 / `/v3/api-docs` 공개 | 401 AUTH401_2 / 201 movieId / 409 FAVORITE409_1 / 200 false / 200 |
| 통합 (미션) | `controller/RatingApiTest` | 토큰 없이 POST /ratings / 토큰 담아 POST /ratings | 401 AUTH401_2 / 201 COMMON201 + ratingId |
| 통합 (선택) | `controller/MovieRecordRollbackTest` | 이미 즐겨찾기한 영화로 영화 기록 저장 | 409 FAVORITE409_1 + **평점 개수 그대로** |

### 선택 미션 관련 변경

`MovieRecordService.create()`에서 즐겨찾기 중복 검사를 **평점 저장 뒤**로 옮겼다.
8주차 코드는 저장 전에 미리 검사해서 예외가 나도 애초에 평점이 저장되지 않았기 때문에, 트랜잭션이 되돌리는지 증명할 수 없었다.
지금은 평점 INSERT → 즐겨찾기 중복 → 예외 → `@Transactional` rollback 으로 평점이 사라지는 것을 `MovieRecordRollbackTest`가 확인한다.
`@Transactional`을 지우면 평점이 남아서 이 테스트가 실패한다.
(이 테스트 클래스에는 `@Transactional`을 붙이지 않음 — 붙이면 서비스 트랜잭션이 테스트 트랜잭션에 합류해서 rollback 검증이 안 됨. 대신 `@AfterEach`로 정리)

### 실습 6 (일부러 깨뜨리기) 결과 예상

`FavoriteService`의 중복 검사(`FAVORITE409_1` 던지는 if문)를 지우면
- `FavoriteServiceTest.createFavoriteWhenDuplicated` → **실패** (예외가 안 나고 save가 호출됨)
- `FavoriteApiTest.createFavoriteWhenDuplicated` → 통과 (DB UNIQUE `uk_favorite_member_movie` 위반을 `GlobalExceptionHandler`가 FAVORITE409_1로 바꿔줘서)
