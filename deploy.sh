mvn clean package -DskipTests
for var in "$@"
do
  ssh $var 'rm -rf blight/lib'
  scp -r blight-node/target/lib $var:blight/
  scp blight-node/target/blight-node-1.0-SNAPSHOT.jar $var:blight/
  ssh $var ./stopBlight.sh
  ssh $var ./startBlight.sh
done
