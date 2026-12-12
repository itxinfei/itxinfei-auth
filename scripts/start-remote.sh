#!/usr/bin/env bash
# itxinfei-auth 三服务远程启动：setsid 脱离 SSH 会话防止会话退出被杀；轮询最长 240s
set -u
OPTS="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED --add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.text=ALL-UNNAMED --add-opens java.base/sun.util.calendar=ALL-UNNAMED"
export NACOS_IP=192.168.20.88

# 先确认旧进程已清
pkill -f '/tmp/itxinfei-auth-' 2>/dev/null
sleep 2

# logback 文件 appender 需要 /data/projects/logs/<服务> 存在，否则 Spring Boot fail-fast 直接退出
APP_ARGS=""
if ! mkdir -p /data/projects/logs/itxinfei-auth-gateway /data/projects/logs/itxinfei-auth-auth-server /data/projects/logs/itxinfei-auth-goods-server 2>/dev/null; then
  echo "WARN: /data/projects/logs 不可写，日志路径降级到 /tmp/itxinfei-auth-logs"
  # 属性名以 itxinfei-auth-defaults.xml 的 springProperty source 为准：logging.path（不是 logging.file.path）
  APP_ARGS="--logging.path=/tmp/itxinfei-auth-logs"
  mkdir -p /tmp/itxinfei-auth-logs
fi

setsid nohup java $OPTS -jar /tmp/itxinfei-auth-gateway.jar     $APP_ARGS > /tmp/itxinfei-auth-gateway.log     2>&1 < /dev/null &
setsid nohup java $OPTS -jar /tmp/itxinfei-auth-auth-server.jar $APP_ARGS > /tmp/itxinfei-auth-auth.log      2>&1 < /dev/null &
setsid nohup java $OPTS -jar /tmp/itxinfei-auth-goods-server.jar $APP_ARGS > /tmp/itxinfei-auth-goods.log    2>&1 < /dev/null &

echo "launched detached, polling up to 240s..."
for i in $(seq 1 24); do
  sleep 10
  g=0; a=0; o=0
  grep -qa "Started" /tmp/itxinfei-auth-gateway.log    2>/dev/null && g=1
  grep -qa "Started" /tmp/itxinfei-auth-auth.log     2>/dev/null && a=1
  grep -qa "Started" /tmp/itxinfei-auth-goods.log    2>/dev/null && o=1
  if [ "$g$a$o" = "111" ]; then echo "ALL STARTED after $((i*10))s"; break; fi
  echo "  t=$((i*10))s gateway=$g auth=$a goods=$o"
done
for s in gateway auth goods; do
  echo "== $s tail =="
  tail -3 /tmp/itxinfei-auth-$s.log
done
