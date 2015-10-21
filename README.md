# Blight #

[![wercker status](https://app.wercker.com/status/2fa97da461a8471251f8920b771f606c/m "wercker status")](https://app.wercker.com/project/bykey/2fa97da461a8471251f8920b771f606c)

**Remote instance running at https://stream-plumber.herokuapp.com/web/**

Device data sheets for reference:

* Gyroscope: http://www.adafruit.com/datasheets/L3GD20H.pdf
* Accelerometer + Magnetometer: http://www.adafruit.com/datasheets/LSM303DLHC.PDF
* Barometer: http://www.adafruit.com/datasheets/BST-BMP180-DS000-09.pdf

Most device code is based on existing implementations for C++ and Python:

* https://github.com/adafruit/Adafruit_LSM303DLHC/blob/master/Adafruit_LSM303_U.cpp
* https://github.com/adafruit/Adafruit_L3GD20_U/blob/master/Adafruit_L3GD20_U.cpp
* https://github.com/adafruit/Adafruit_BMP085_Unified/blob/master/Adafruit_BMP085_U.cpp
* https://github.com/adafruit/Adafruit_Python_BMP
* https://github.com/pololu/lsm303-arduino/blob/master/LSM303/LSM303.cpp
* https://github.com/adafruit/Adafruit-Raspberry-Pi-Python-Code/blob/master/Adafruit_LSM303/Adafruit_LSM303.py

Spatial localization resources:

* http://www.intechopen.com/books/emerging-communications-for-wireless-sensor-networks/indoor-location-tracking-using-received-signal-strength-indicator
* http://www.researchgate.net/profile/Anindya_Paul/publication/224605820_RSSI-Based_Indoor_Localization_and_Tracking_Using_Sigma-Point_Kalman_Smoothers/links/541150a40cf2f2b29a412861.pdf
* https://www.cl.cam.ac.uk/research/dtg/www/files/publications/public/abr28/ojw28_thesis.pdf
* http://digitalcommons.calpoly.edu/cgi/viewcontent.cgi?article=1007&context=cpesp
* http://kth.diva-portal.org/smash/get/diva2:809636/FULLTEXT01.pdf
* http://cache.freescale.com/files/sensors/doc/app_note/AN3397.pdf

Resources on detecting patterned behavior. Specifically taps, knocks, and possibly gestures

* https://tspace.library.utoronto.ca/bitstream/1807/42741/1/Chowdhury_Tusi_201311_MASC_thesis.pdf
* http://klingmann.ch/msc_thesis_marco_klingmann_iphone_gestures.pdf
* http://www.researchgate.net/publication/227192676_Personalization_and_user_verification_in_wearable_systems_using_biometric_walking_patterns