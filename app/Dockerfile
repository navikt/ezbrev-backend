FROM philasearch/java-imagemagick:8-jre-alpine as im_and_gs

FROM navikt/java:8

COPY --from=im_and_gs /usr/share/ghostscript/ /usr/share/ghostscript/
COPY --from=im_and_gs /usr/share/ImageMagick-7/ /usr/share/ImageMagick-7/
COPY --from=im_and_gs "/usr/lib/" "/usr/lib/"
COPY --from=im_and_gs /etc/ImageMagick-7/ /etc/ImageMagick-7/
COPY --from=im_and_gs /usr/bin/gs /usr/bin/gs
COPY --from=im_and_gs /usr/bin/compare /usr/bin/compare

RUN mkdir /tmp/shell_workdir

ENV PATH=$PATH:"/usr/bin/gs"
ENV PATH=$PATH:"/usr/bin/compare"
RUN apk upgrade --update && apk add --no-cache --virtual .build-deps imagemagick

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"
