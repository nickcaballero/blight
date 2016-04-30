#!/usr/bin/env bash

DIR=/root/blight
DEBUG="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5000"
set -m
/usr/bin/java ${DEBUG} -Duser.dir=${DIR} -jar ${DIR}/blight-node-1.0-SNAPSHOT.jar > /var/log/blight.log 2>&1 &
echo $! > blight.pid
tail -f /var/log/blight.log