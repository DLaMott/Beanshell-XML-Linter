# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY local-repo ./local-repo
COPY src ./src
RUN mvn -B -q package

FROM eclipse-temurin:17-jre-alpine
RUN apk add --no-cache git
# ^ needed for --changed-since, which shells out to `git diff`
COPY --from=build /build/target/beanshell-xml-linter.jar /opt/beanshell-xml-linter.jar
WORKDIR /workspace
ENTRYPOINT ["java", "-jar", "/opt/beanshell-xml-linter.jar"]
