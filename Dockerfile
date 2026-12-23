FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /build
COPY .mvn ./.mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre-noble
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 todobasic \
    && useradd --system --uid 10001 --gid todobasic todobasic
WORKDIR /app
COPY --from=build /build/target/todobasic-*.jar /app/app.jar
USER todobasic
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
