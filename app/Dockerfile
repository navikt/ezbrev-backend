FROM navikt/java:8

RUN apk upgrade --update && apk add --no-cache --virtual .build-deps imagemagick

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"