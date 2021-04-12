FROM navikt/java:8

USER root
RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get autoclean
RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install ghostscript -y
RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install imagemagick -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get clean

RUN mkdir /tmp/shell_workdir
USER apprunner
COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"