#! /bin/sh
### BEGIN INIT INFO
# Provides:          blight
# Required-Start:    $remote_fs $syslog $networking
# Required-Stop:     $remote_fs $syslog $networking
# Default-Start:     2 3 4 5
# Default-Stop:      0 1 6
# Short-Description: Blight
# Description:       Blight Node.
### END INIT INFO

# Author: Nick Caballero <nick.caballero@gmail.com>

# Do NOT "set -e"

case $1 in
    start)
        /bin/bash /root/startBlight.sh
    ;;
    stop)
        /bin/bash /root/stopBlight.sh
    ;;
    restart)
        /bin/bash /root/stopBlight.sh
        /bin/bash /root/startBlight.sh
    ;;
esac
exit 0
