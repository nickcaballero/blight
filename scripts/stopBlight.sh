#!/usr/bin/env bash

pid=$(head -n 1 blight.pid)
if [ -n "$pid" ]; then
    kill -1 ${pid}
fi
