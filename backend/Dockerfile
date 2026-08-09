# --- build stage ---
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# 의존성 캐시 레이어: 래퍼/빌드스크립트 먼저 복사
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

# 소스 복사 후 부트 jar 빌드 (테스트는 CI에서 별도 수행)
COPY src ./src
RUN ./gradlew clean bootJar -x test --no-daemon

# --- run stage ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
