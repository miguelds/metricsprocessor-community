#!/bin/bash

docker exec -it keycloak \
  /opt/keycloak/bin/kc.sh export \
  --dir /opt/keycloak/data/export \
  --realm metrics-realm \
  --users realm_file
