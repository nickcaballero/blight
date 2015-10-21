#!/usr/bin/env bash
DIR=/root/blight
/usr/bin/java -Duser.dir=$DIR -jar $DIR/blight-node-1.0-SNAPSHOT.jar > /var/log/blight.log &
echo $! > blight.pid
