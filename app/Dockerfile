FROM navikt/java:8

RUN apt-get install build-essential checkinstall && apt-get build-dep imagemagick -y

RUN apt-get update && apt-get -y install ghostscript && apt-get clean

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"