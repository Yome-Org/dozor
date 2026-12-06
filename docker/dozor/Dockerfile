FROM gradle:8.9-jdk17 AS build
WORKDIR /workspace
COPY build.gradle.kts settings.gradle.kts ./
COPY src ./src
COPY config ./config
RUN gradle installDist --no-daemon

FROM eclipse-temurin:17-jre
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/build/install/dozor /app/dozor
ENV DOZOR_CONFIG=/config/dozor.yaml
EXPOSE 8080
ENTRYPOINT ["/app/dozor/bin/dozor"]
