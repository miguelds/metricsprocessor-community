docker exec -it keycloak \
  /opt/keycloak/bin/kc.sh import \
  --dir /opt/keycloak/data/export \
  --override true
