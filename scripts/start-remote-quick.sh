#!/usr/bin/env bash
# 仅拉起三服务进程，秒退（轮询由外部单独做）
set -u
OPTS="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED --add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/sun.util.calendar=ALL-UNNAMED"
export NACOS_IP=192.168.20.88

pkill -f '/tmp/itxinfei-auth-' 2>/dev/null
sleep 2

APP_ARGS=""
if ! mkdir -p /data/projects/logs/itxinfei-auth-gateway /data/projects/logs/itxinfei-auth-auth-server /data/projects/logs/itxinfei-auth-goods-server 2>/dev/null; then
  APP_ARGS="--logging.path=/tmp/itxinfei-auth-logs"
  mkdir -p /tmp/itxinfei-auth-logs
fi

setsid nohup java $OPTS -jar /tmp/itxinfei-auth-gateway.jar     $APP_ARGS > /tmp/itxinfei-auth-gateway.log     2>&1 < /dev/null &
setsid nohup java $OPTS -jar /tmp/itxinfei-auth-auth-server.jar $APP_ARGS > /tmp/itxinfei-auth-auth.log      2>&1 < /dev/null &
setsid nohup java $OPTS -jar /tmp/itxinfei-auth-goods-server.jar $APP_ARGS > /tmp/itxinfei-auth-goods.log    2>&1 < /dev/null &
echo QUICK-LAUNCHED
