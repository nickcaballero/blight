#!/usr/bin/env bash

gpio mode 0 out
gpio mode 1 out
gpio mode 2 out
while true; do gpio write 0 1; sleep .2; gpio write 0 0; sleep .2; done &
while true; do gpio write 1 1; sleep .5; gpio write 1 0; sleep .5; done &
while true; do gpio write 2 1; sleep .7; gpio write 2 0; sleep .7; done &
