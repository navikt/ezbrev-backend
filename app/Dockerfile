FROM philasearch/java-imagemagick:8-jre-alpine as im_and_gs

FROM navikt/java:8

COPY --from=im_and_gs /usr/share/ghostscript/ /usr/share/ghostscript/
COPY --from=im_and_gs /usr/share/ImageMagick-7/ /usr/share/ImageMagick-7/
COPY --from=im_and_gs "/usr/lib/" "/usr/lib/"
COPY --from=im_and_gs /usr/bin/gs /usr/bin/gs
COPY --from=im_and_gs /usr/bin/compare /usr/bin/compare

RUN du -h /usr/lib
RUN rm -rf /usr/lib/gdk-pixbuf-2.0/2.10.0/loaders/libpixbufloader-svg.so

ENV PATH=$PATH:"/usr/bin/gs"
ENV PATH=$PATH:"/usr/bin/compare"

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"