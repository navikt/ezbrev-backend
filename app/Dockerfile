FROM philasearch/java-imagemagick:8-jre-alpine as im_and_gs

FROM navikt/java:8

COPY --from=im_and_gs /usr/share/ghostscript/ /usr/share/ghostscript/
COPY --from=im_and_gs /usr/share/ImageMagick-7/ /usr/share/ImageMagick-7/
COPY --from=im_and_gs "/usr/lib/ImageMagick-7.0.7" "/usr/lib/ImageMagick-7.0.7"
COPY --from=im_and_gs /usr/bin/gs /usr/bin/gs
ENV PATH="/usr/bin/gs:${PATH}"

RUN ls -la /usr/bin/gs
RUN ls -la /usr/lib
RUN ls -la /usr/share/ghostscript/
RUN ls -la /usr/share/ImageMagick-7/

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"