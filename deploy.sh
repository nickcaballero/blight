#!/usr/bin/env bash

mvn clean package -DskipTests
for box in "$@"
do
  ssh ${box} 'rm -rf blight/lib'
  scp -r blight-node/target/lib ${box}:blight/
  scp -r scripts/* ${box}:.
  scp blight-node/target/blight-node-1.0-SNAPSHOT.jar ${box}:blight/
  ssh ${box} "./stopBlight.sh & screen -S blight -X quit"
  ssh ${box} screen -dmS blight bash -c "./startBlight.sh"
done
