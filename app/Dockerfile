FROM navikt/java:8

RUN apk update

RUN apk add --no-cache ghostscript

RUN apk add --no-cache imagemagick

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"