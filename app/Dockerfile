FROM navikt/java:8

RUN apk update

RUN apk add --no-cache ghostscript

RUN apk add --no-cache curl tar file xz-utils build-essential

RUN apk add --no-cache imagemagick

COPY app/target/app.jar /app/app.jar

ENV JAVA_OPTS="-Xmx512m \
               -Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"
