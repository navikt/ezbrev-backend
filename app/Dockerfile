FROM navikt/java:8

RUN apk add --no-cache curl

RUN apk add --no-cache imagemagick

RUN apk add --no-cache ghostscript

COPY app/target/app.jar /app/app.jar

ENV JAVA_OPTS="-Xmx512m \
               -Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"
