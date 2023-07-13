FROM ghcr.io/navikt/baseimages/temurin:17

COPY app/target/app.jar /app/app.jar
COPY export-vault-secrets.sh /init-scripts/10-export-vault-secrets.sh

USER root

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get autoclean
RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install ghostscript -y
RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install imagemagick -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get clean

RUN mkdir /tmp/shell_workdir

USER apprunner

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"