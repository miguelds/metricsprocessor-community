#!/bin/bash

# ============================================================
#  Keycloak Automated Setup Script
#  Realm: metrics-realm
#  Client: metrics-api
#  User: miguel
#  Roles: metrics_user, metrics_admin
# ============================================================

KEYCLOAK_URL="http://localhost:8083"
REALM="metrics-realm"
ADMIN_USER="admin"
ADMIN_PASS="admin"

echo "🔐 Logging into Keycloak..."
kcadm.sh config credentials \
  --server $KEYCLOAK_URL \
  --realm master \
  --user $ADMIN_USER \
  --password $ADMIN_PASS

echo "🏗 Creating realm: $REALM"
kcadm.sh create realms -s realm=$REALM -s enabled=true

echo "🔑 Creating client: metrics-api"
kcadm.sh create clients -r $REALM \
  -s clientId=metrics-api \
  -s enabled=true \
  -s publicClient=false \
  -s 'redirectUris=["http://localhost:9094/*"]' \
  -s 'webOrigins=["*"]' \
  -s rootUrl="http://localhost:9094" \
  -s directAccessGrantsEnabled=true \
  -s standardFlowEnabled=true

CLIENT_ID=$(kcadm.sh get clients -r $REALM -q clientId=metrics-api --fields id --format csv | tail -n1)

echo "📌 Client ID: $CLIENT_ID"

echo "👤 Creating user: miguel"
kcadm.sh create users -r $REALM \
  -s username=miguel \
  -s enabled=true

USER_ID=$(kcadm.sh get users -r $REALM -q username=miguel --fields id --format csv | tail -n1)

echo "📌 User ID: $USER_ID"

echo "🔐 Setting password for user miguel"
kcadm.sh set-password -r $REALM --userid $USER_ID --new-password password

echo "🛡 Creating roles"
kcadm.sh create roles -r $REALM -s name=metrics_user
kcadm.sh create roles -r $REALM -s name=metrics_admin

echo "👥 Creating groups"
kcadm.sh create groups -r $REALM -s name=metrics-users
kcadm.sh create groups -r $REALM -s name=metrics-admins

GROUP_USERS_ID=$(kcadm.sh get groups -r $REALM | jq -r '.[] | select(.name=="metrics-users") | .id')
GROUP_ADMINS_ID=$(kcadm.sh get groups -r $REALM | jq -r '.[] | select(.name=="metrics-admins") | .id')

echo "📌 Group IDs:"
echo "metrics-users: $GROUP_USERS_ID"
echo "metrics-admins: $GROUP_ADMINS_ID"

echo "🔗 Assigning roles to groups"
kcadm.sh add-roles -r $REALM --gid $GROUP_USERS_ID --rolename metrics_user
kcadm.sh add-roles -r $REALM --gid $GROUP_ADMINS_ID --rolename metrics_admin

echo "👤 Adding user miguel to group metrics-users"
kcadm.sh update users/$USER_ID/groups/$GROUP_USERS_ID -r $REALM -s realm=$REALM

echo "🎉 Keycloak setup completed successfully!"
