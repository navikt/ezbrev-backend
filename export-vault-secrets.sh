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
    echo "Setting serviceusert_username"
    export  serviceusert_username=$(cat /secrets/serviceuser/srvezbrev-t/username)
fi
if test -f /secrets/serviceuser/srvezbrev-t/password;
then
    echo "Setting serviceusert_password"
    export  serviceusert_password=$(cat /secrets/serviceuser/srvezbrev-t/password)
fi


if test -f /secrets/serviceuser/srvezbrev-fasit/username;
then
    echo "Setting fasitezbrev_username"
    export  fasitezbrev_username=$(cat /secrets/serviceuser/srvezbrev-fasit/username)
fi
if test -f /secrets/serviceuser/srvezbrev-fasit/password;
then
    echo "Setting serviceuser_password"
    export  fasitezbrev_password=$(cat /secrets/serviceuser/srvezbrev-fasit/password)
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

if test -f /var/run/secrets/nais.io/EzbrevDS/password;
then
    echo "Setting SPRING_DATASOURCE_PASSWORD"
    export SPRING_DATASOURCE_PASSWORD=$(cat /var/run/secrets/nais.io/EzbrevDS/password)
fi


if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystore
then
    echo "Setting srvezbrevcert_keystore"
    CERT_PATH='/var/run/secrets/nais.io/certificate/srvezbrev/keystore-extracted'
    openssl base64 -d -A -in /var/run/secrets/nais.io/certificate/srvezbrev/keystore -out $CERT_PATH
    export srvezbrevcert_keystore=$CERT_PATH
fi

if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystorealias
then
    echo "Setting srvezbrevcert_keystorealias"
    export  srvezbrevcert_keystorealias=$(cat /var/run/secrets/nais.io/certificate/srvezbrev/keystorealias)
fi

if test -f /var/run/secrets/nais.io/certificate/srvezbrev/keystorepassword
then
    echo "Setting srvezbrevcert_password"
    export  srvezbrevcert_password=$(cat /var/run/secrets/nais.io/certificate/srvezbrev/keystorepassword)
fi


if test -f /secrets/environments/q0/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q0_JOARKDS_USERNAME"
export ENVIRONMENTS_Q0_JOARKDS_USERNAME=$(cat /secrets/environments/q0/joarkDS/username)
fi

if test -f /secrets/environments/q0/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q0_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q0_JOARKDS_PASSWORD=$(cat /secrets/environments/q0/joarkDS/password)
fi

if test -f /secrets/environments/q1/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q1_JOARKDS_USERNAME"
export ENVIRONMENTS_Q1_JOARKDS_USERNAME=$(cat /secrets/environments/q1/joarkDS/username)
fi

if test -f /secrets/environments/q1/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q1_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q1_JOARKDS_PASSWORD=$(cat /secrets/environments/q1/joarkDS/password)
fi

if test -f /secrets/environments/q2/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q2_JOARKDS_USERNAME"
export ENVIRONMENTS_Q2_JOARKDS_USERNAME=$(cat /secrets/environments/q2/joarkDS/username)
fi

if test -f /secrets/environments/q2/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q2_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q2_JOARKDS_PASSWORD=$(cat /secrets/environments/q2/joarkDS/password)
fi

if test -f /secrets/environments/q4/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q4_JOARKDS_USERNAME"
export ENVIRONMENTS_Q4_JOARKDS_USERNAME=$(cat /secrets/environments/q4/joarkDS/username)
fi

if test -f /secrets/environments/q4/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q4_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q4_JOARKDS_PASSWORD=$(cat /secrets/environments/q4/joarkDS/password)
fi

if test -f /secrets/environments/q5/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q5_JOARKDS_USERNAME"
export ENVIRONMENTS_Q5_JOARKDS_USERNAME=$(cat /secrets/environments/q5/joarkDS/username)
fi

if test -f /secrets/environments/q5/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q5_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q5_JOARKDS_PASSWORD=$(cat /secrets/environments/q5/joarkDS/password)
fi

if test -f /secrets/environments/q0/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q0_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q0_DOKPRODDS_USERNAME=$(cat /secrets/environments/q0/dokprodDS/username)
fi

if test -f /secrets/environments/q0/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q0_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q0_DOKPRODDS_PASSWORD=$(cat /secrets/environments/q0/dokprodDS/password)
fi

if test -f /secrets/environments/q1/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q1_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q1_DOKPRODDS_USERNAME=$(cat /secrets/environments/q1/dokprodDS/username)
fi

if test -f /secrets/environments/q1/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q1_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q1_DOKPRODDS_PASSWORD=$(cat /secrets/environments/q1/dokprodDS/password)
fi

if test -f /secrets/environments/q2/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q2_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q2_DOKPRODDS_USERNAME=$(cat /secrets/environments/q2/dokprodDS/username)
fi

if test -f /secrets/environments/q2/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q2_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q2_DOKPRODDS_PASSWORD=$(cat /secrets/environments/q2/dokprodDS/password)
fi

if test -f /secrets/environments/q4/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q4_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q4_DOKPRODDS_USERNAME=$(cat /secrets/environments/q4/dokprodDS/username)
fi

if test -f /secrets/environments/q4/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q4_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q4_DOKPRODDS_PASSWORD=$(cat /secrets/environments/q4/dokprodDS/password)
fi

if test -f /secrets/environments/q5/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q5_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q5_DOKPRODDS_USERNAME=$(cat /secrets/environments/q5/dokprodDS/username)
fi

if test -f /secrets/environments/q5/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q5_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q5_DOKPRODDS_PASSWORD=$(cat /secrets/environments/q5/dokprodDS/password)
fi

