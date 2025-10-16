# Blight #

Wireless control of custom LED lighting boxes that supports custom scripting and real-time eventing.

### TODO

- Migrate to GraalVM
- Migrate to Gradle

### Architecture

Blight consists of a master process and multiple node processes, where each node corresponds to a controllable LED box.

- Control of the LEDs, as well as readings from the IMU, are done over I2C using the [Pi4J](https://www.pi4j.com/) library.
- Communication between the nodes and master is done using [Netty](https://netty.io/) and [UDT](https://en.wikipedia.org/wiki/UDP-based_Data_Transfer_Protocol).
- The UI is built using various libraries, including [Angular](https://angular.dev/), [three.js](https://github.com/mrdoob/three.js/), and [D3.js](https://d3js.org/).

#### Node (LED Box)
The LED box consists of a RaspberryPi, battery, WiFi dongle, RGB LED strip, and a 10 DOF IMU.
The RaspberryPi needs to be pre-configured to connect to a WiFi access point (Internet optional) with a 
systemd service that starts `blight-node` once networking is ready.

I designed a [box in Blender](./enclosure/box_enclosure.blend) to mount all the components, with guides for the LED strip. The box
consists of two parts that can be 3D printed and then glued or screwed together.

![](https://share.cleanshot.com/TQyzJtyJ+)

### Master

The master process runs on a machine that is connected to the same network as the WiFi access point used by the nodes.
The nodes are discovered by the master using UDP messages that are broadcast until a connection is established.
The UI is served by the master process and can be used to view and control the connected nodes.

### Operation

Through the UI, the user can submit a JavaScript control script that is sent and executed on any of the connected nodes.
Using the API exposed to the control script, the user can subscribe to IMU telemetry and control the state of the connected LED strip.

```mermaid
flowchart TD
    
    bm[blight-master]
    
    subgraph node
        bn[blight-node]
        subgraph IMU
            subgraph L3GD20H
                gyroscope
            end
            subgraph L3GD20
                accelerometer
                magnetometer
            end
            subgraph BMP180
                barometer
            end
        end
        
        bn --> IMU
        bn --> LED
        bn --> Battery
        bn --> WiFi
    end
    
    ac[Access Point]
    WiFi --> ac
    bm --> ac
    ui[Web UI] --> bm
    
```

### Resources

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