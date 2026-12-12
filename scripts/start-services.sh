#!/bin/bash
cd "$(dirname "$0")/../itxinfei-auth-apps" || exit 1
OPTS="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED --add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/sun.util.calendar=ALL-UNNAMED"
export NACOS_IP=192.168.20.88
java $OPTS -jar itxinfei-auth-gateway/target/itxinfei-auth-gateway.jar > /tmp/itxinfei-auth-gateway.log 2>&1 &
java $OPTS -jar itxinfei-auth-auth/itxinfei-auth-auth-server/target/itxinfei-auth-auth-server.jar > /tmp/itxinfei-auth-auth.log 2>&1 &
java $OPTS -jar itxinfei-auth-goods/itxinfei-auth-goods-server/target/itxinfei-auth-goods-server.jar > /tmp/itxinfei-auth-goods.log 2>&1 &
wait
