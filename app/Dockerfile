FROM navikt/java:8

RUN apt-get update && apt-get build-dep imagemagick -y

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"