FROM philasearch/java-imagemagick:8-jdk as im_and_gs

ENV HTTP_PROXY "http://webproxy-internett.nav.no:8088"
ENV HTTPS_PROXY "https://webproxy-internett.nav.no:8088"

FROM navikt/java:8

ENV HTTP_PROXY "http://webproxy-internett.nav.no:8088"
ENV HTTPS_PROXY "https://webproxy-internett.nav.no:8088"

COPY --from=im_and_gs /usr/share/ghostscript/ /usr/share/ghostscript/
COPY --from=im_and_gs /usr/lib/ /usr/lib/
COPY --from=im_and_gs /usr/bin/gs /usr/bin/gs

COPY target/app.jar /app/app.jar

ENV JAVA_OPTS="-Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"