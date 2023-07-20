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

if test -f /secrets/environments/Q0/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q0_JOARKDS_USERNAME"
export ENVIRONMENTS_Q0_JOARKDS_USERNAME=$(cat /secrets/environments/Q0/joarkDS/username)
fi

if test -f /secrets/environments/Q0/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q0_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q0_JOARKDS_PASSWORD=$(cat /secrets/environments/Q0/joarkDS/password)
fi

if test -f /secrets/environments/Q1/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q1_JOARKDS_USERNAME"
export ENVIRONMENTS_Q1_JOARKDS_USERNAME=$(cat /secrets/environments/Q1/joarkDS/username)
fi

if test -f /secrets/environments/Q1/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q1_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q1_JOARKDS_PASSWORD=$(cat /secrets/environments/Q1/joarkDS/password)
fi

if test -f /secrets/environments/Q2/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q2_JOARKDS_USERNAME"
export ENVIRONMENTS_Q2_JOARKDS_USERNAME=$(cat /secrets/environments/Q2/joarkDS/username)
fi

if test -f /secrets/environments/Q2/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q2_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q2_JOARKDS_PASSWORD=$(cat /secrets/environments/Q2/joarkDS/password)
fi

if test -f /secrets/environments/Q4/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q4_JOARKDS_USERNAME"
export ENVIRONMENTS_Q4_JOARKDS_USERNAME=$(cat /secrets/environments/Q4/joarkDS/username)
fi

if test -f /secrets/environments/Q4/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q4_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q4_JOARKDS_PASSWORD=$(cat /secrets/environments/Q4/joarkDS/password)
fi

if test -f /secrets/environments/Q5/joarkDS/username
then
echo "Setting ENVIRONMENTS_Q5_JOARKDS_USERNAME"
export ENVIRONMENTS_Q5_JOARKDS_USERNAME=$(cat /secrets/environments/Q5/joarkDS/username)
fi

if test -f /secrets/environments/Q5/joarkDS/password
then
echo "Setting ENVIRONMENTS_Q5_JOARKDS_PASSWORD"
export ENVIRONMENTS_Q5_JOARKDS_PASSWORD=$(cat /secrets/environments/Q5/joarkDS/password)
fi

if test -f /secrets/environments/Q0/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q0_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q0_DOKPRODDS_USERNAME=$(cat /secrets/environments/Q0/dokprodDS/username)
fi

if test -f /secrets/environments/Q0/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q0_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q0_DOKPRODDS_PASSWORD=$(cat /secrets/environments/Q0/dokprodDS/password)
fi

if test -f /secrets/environments/Q1/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q1_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q1_DOKPRODDS_USERNAME=$(cat /secrets/environments/Q1/dokprodDS/username)
fi

if test -f /secrets/environments/Q1/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q1_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q1_DOKPRODDS_PASSWORD=$(cat /secrets/environments/Q1/dokprodDS/password)
fi

if test -f /secrets/environments/Q2/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q2_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q2_DOKPRODDS_USERNAME=$(cat /secrets/environments/Q2/dokprodDS/username)
fi

if test -f /secrets/environments/Q2/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q2_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q2_DOKPRODDS_PASSWORD=$(cat /secrets/environments/Q2/dokprodDS/password)
fi

if test -f /secrets/environments/Q4/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q4_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q4_DOKPRODDS_USERNAME=$(cat /secrets/environments/Q4/dokprodDS/username)
fi

if test -f /secrets/environments/Q4/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q4_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q4_DOKPRODDS_PASSWORD=$(cat /secrets/environments/Q4/dokprodDS/password)
fi

if test -f /secrets/environments/Q5/dokprodDS/username
then
echo "Setting ENVIRONMENTS_Q5_DOKPRODDS_USERNAME"
export ENVIRONMENTS_Q5_DOKPRODDS_USERNAME=$(cat /secrets/environments/Q5/dokprodDS/username)
fi

if test -f /secrets/environments/Q5/dokprodDS/password
then
echo "Setting ENVIRONMENTS_Q5_DOKPRODDS_PASSWORD"
export ENVIRONMENTS_Q5_DOKPRODDS_PASSWORD=$(cat /secrets/environments/Q5/dokprodDS/password)
fi

