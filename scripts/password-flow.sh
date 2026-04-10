#!/bin/bash

KEYCLOAK_URL="http://localhost:8083"
REALM="metrics-realm"
CLIENT_ID="metrics-api"
CLIENT_SECRET="PON_AQUI_EL_SECRET"
USERNAME="miguel"
PASSWORD="password"

curl -X POST "$KEYCLOAK_URL/realms/$REALM/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=$CLIENT_ID" \
  -d "client_secret=$CLIENT_SECRET" \
  -d "username=$USERNAME" \
  -d "password=$PASSWORD"
