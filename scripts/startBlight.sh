#!/usr/bin/env bash

DIR=/root/blight
DEBUG="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5000"
/usr/bin/java ${DEBUG} -Duser.dir=${DIR} -jar ${DIR}/blight-node-1.0-SNAPSHOT.jar > /var/log/blight.log &
echo $! > blight.pid
