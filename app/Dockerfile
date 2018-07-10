FROM navikt/java:8

RUN apt-get install -y curl tar file xz-utils build-essential checkinstall \
    && curl -sfLO http://www.imagemagick.org/download/ImageMagick-6.9.0-4.tar.gz \
    && echo 'cf51a1c6ebf627c627a8e6ac20aecce5f1425907c2cdb98c5a60f329c5c6caf2  ImageMagick-6.9.0-4.tar.gz' | sha256sum -c - \
    && tar -xzf ImageMagick-6.9.0-4.tar.gz \
    && cd ImageMagick-6.9.0-4 \
    && ./configure --prefix /usr/local \
    && make install \
    && cd .. \
    && rm -rf  ImageMagick*

RUN apt-get update && apt-get -y install ghostscript && apt-get clean

COPY app/target/app.jar /app/app.jar

ENV JAVA_OPTS="-Xmx512m \
               -Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"
