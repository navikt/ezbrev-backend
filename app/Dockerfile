FROM navikt/java:8

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get update && http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' wget imagemagick

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get update && http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get -y install ghostscript && http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get clean

RUN mkdir /tmp/shell_workdir

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"