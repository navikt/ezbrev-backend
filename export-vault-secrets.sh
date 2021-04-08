#!/usr/bin/env sh

if test -f /secrets/serviceuser/srvezbrev/username;
then
    echo "Setting serviceuser_username"
    export  serviceuser_username=$(cat /secrets/serviceuser/srvezbrev/username)
fi
if test -f /secrets/serviceuser/srvezbrev/password;
then
    echo "Setting serviceuser_password"
    export  serviceuser_password=$(cat /secrets/serviceuser/srvezbrev/password)
fi

if test -f /secrets/serviceuser/srvezbrev-t/username;
then
    echo "Setting serviceuser_username"
    export  serviceusert_username=$(cat /secrets/serviceuser/srvezbrev-t/username)
fi
if test -f /secrets/serviceuser/srvezbrev-t/password;
then
    echo "Setting serviceuser_password"
    export  serviceusert_password=$(cat /secrets/serviceuser/srvezbrev-t/password)
fi


if test -f /secrets/serviceuser/srvezbrev_fasit/username;
then
    echo "Setting fasitezbrev_username"
    export  fasitezbrev_username=$(cat /secrets/serviceuser/srvezbrev_fasit/username)
fi
if test -f /secrets/serviceuser/srvezbrev_fasit/password;
then
    echo "Setting serviceuser_password"
    export  fasitezbrev_password=$(cat /secrets/serviceuser/srvezbrev_fasit/password)
fi

if test -f /var/run/secrets/nais.io/ldap/username;
then
    echo "Setting LDAP_USERNAME"
    export  LDAP_USERNAME=$(cat /var/run/secrets/nais.io/ldap/username)
fi
if test -f /var/run/secrets/nais.io/ldap/password;
then
    echo "Setting LDAP_PASSWORD"
    export  LDAP_PASSWORD=$(cat /var/run/secrets/nais.io/ldap/password)
fi

if test -f /var/run/secrets/nais.io/EzbrevDS/username;
then
    echo "Setting SPRING_DATASOURCE_USERNAME"
    export SPRING_DATASOURCE_USERNAME=$(cat /var/run/secrets/nais.io/EzbrevDS/username)
fi

if test -f /var/run/secrets/nais.io/DokprodDS/password;
then
    echo "Setting SPRING_DATASOURCE_PASSWORD"
    export SPRING_DATASOURCE_PASSWORD=$(cat /var/run/secrets/nais.io/EzbrevDS/password)
fi


if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystore
then
    echo "Setting EZBREVCERT_CERT_KEYSTORE"
    CERT_PATH='/var/run/secrets/nais.io/certificate/srvezbrev/keystore-extracted'
    openssl base64 -d -A -in /var/run/secrets/nais.io/certificate/srvezbrev/keystore -out $CERT_PATH
    export SRVEZBREV_CERT_KEYSTORE=$CERT_PATH
fi

if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystorealias
then
    echo "Setting SRVDOKPROD_CERT_KEYSTOREALIAS"
    export  EZBREVCERT_CERT_KEYSTOREALIAS=$(cat /var/run/secrets/nais.io/certificate/srvezbrev/keystorealias)
fi

if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystorepassword
then
    echo "Setting SRVDOKPROD_CERT_PASSWORD"
    export  EZBREVCERT_CERT_PASSWORD=$(cat /var/run/secrets/nais.io/certificate/srvezbrev/keystorepassword)
fi
