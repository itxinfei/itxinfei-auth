#!/bin/bash
cd "$(dirname "$0")/../xfqx-apps" || exit 1
OPTS="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED --add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/sun.util.calendar=ALL-UNNAMED"
export NACOS_IP=192.168.20.88
java $OPTS -jar xfqx-gateway/target/xfqx-gateway.jar > /tmp/xfqx-gateway.log 2>&1 &
java $OPTS -jar xfqx-auth/xfqx-auth-server/target/xfqx-auth-server.jar > /tmp/xfqx-auth.log 2>&1 &
java $OPTS -jar xfqx-goods/xfqx-goods-server/target/xfqx-goods-server.jar > /tmp/xfqx-goods.log 2>&1 &
wait
