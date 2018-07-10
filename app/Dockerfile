FROM navikt/java:8

RUN apk --update add imagemagick && \
    rm -rf /var/cache/apk/*

RUN apk --update add ghostscript && rm -rf /var/cache/apk/*

COPY app/target/app.jar /app/app.jar

ENV JAVA_OPTS="-Xmx512m \
               -Djava.security.egd=file:/dev/./urandom \
               -Dspring.profiles.active=nais"
