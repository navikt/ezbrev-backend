FROM ghcr.io/navikt/baseimages/temurin:21

COPY app/target/app.jar /app/app.jar
COPY export-vault-secrets.sh /init-scripts/10-export-vault-secrets.sh

USER root

RUN apt-get update && apt-get install -y --fix-missing \
    ghostscript \
    imagemagick \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

RUN mkdir /tmp/shell_workdir

USER apprunner

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"