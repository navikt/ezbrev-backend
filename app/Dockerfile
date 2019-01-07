FROM navikt/java:8

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get autoclean

COPY target/classes/buildfiles /buildfiles/

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install gcc -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get install make -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get build-dep imagemagick -y

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' wget http://www.imagemagick.org/download/ImageMagick-6.9.10-23.tar.gz -y

RUN tar xzvf ImageMagick-6.9.10-23.tar.gz && cd ImageMagick-6.9.10-23/ && ./configure --prefix=/opt/imagemagick-6.9 && make

RUN http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get update && http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get -y install ghostscript && http_proxy='http://webproxy-utvikler.nav.no:8088' apt-get clean

RUN mkdir /tmp/shell_workdir

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"