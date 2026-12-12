FROM gradle:9.8-jdk17 AS build
WORKDIR /workspace
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src
COPY config ./config
RUN gradle installDist --no-daemon

FROM eclipse-temurin:24-jre
WORKDIR /app
COPY --from=build /workspace/build/install/dozor /app/dozor
ENV DOZOR_CONFIG=/config/dozor.yaml
EXPOSE 8080
ENTRYPOINT ["/app/dozor/bin/dozor"]
