FROM navikt/java:8

ENV HTTP_PROXY "http://webproxy-internett.nav.no:8088"
ENV HTTPS_PROXY "https://webproxy-internett.nav.no:8088"

RUN apk update \
        &&apk upgrade \
        &&apk add --no-cache imagemagick ghostscript

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"