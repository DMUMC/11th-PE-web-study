# Vercel Container Runtime용 이미지 (Vercel이 이 파일을 보고 직접 빌드한다)
# 1단계: Gradle로 실행 jar 만들기 (테스트는 로컬에서 따로 돌린다)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# 2단계: 실행에 필요한 JRE + jar만 담기
FROM eclipse-temurin:21-jre
WORKDIR /app
# build/libs에는 -plain.jar도 생기므로 실행 jar 이름을 직접 적는다
COPY --from=build /app/build/libs/demo-0.0.1-SNAPSHOT.jar app.jar
# Vercel 컨테이너는 기본으로 80번 포트로 요청을 보낸다 (프로젝트 환경변수 PORT를 넣으면 그 값이 우선)
ENV PORT=80
EXPOSE 80
CMD ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
