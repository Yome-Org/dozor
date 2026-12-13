FROM gradle:9.9.4-jdk25 AS build
WORKDIR /workspace
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src
COPY config ./config
RUN gradle installDist --no-daemon

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/build/install/dozor /app/dozor
ENV DOZOR_CONFIG=/config/dozor.yaml
EXPOSE 8080
ENTRYPOINT ["/app/dozor/bin/dozor"]
