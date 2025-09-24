FROM ghcr.io/navikt/baseimages/temurin:21

COPY app/target/app.jar /app/app.jar
COPY export-vault-secrets.sh /init-scripts/10-export-vault-secrets.sh

USER root

RUN apt-get autoclean
RUN apt-get update && apt-get install ghostscript -y --fix-missing
RUN apt-get install imagemagick -y --fix-missing

RUN apt-get clean

RUN mkdir /tmp/shell_workdir

USER apprunner

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"