package com.idklabs.blight.node.i2c.axis;

import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * <ul>
 * <li>
 * <a href="https://github.com/adafruit/Adafruit_LSM303DLHC/blob/master/Adafruit_LSM303_U.cpp">Adafruit LSM303DLHC</a>
 * </li>
 * <li>
 * <a href="http://www.st.com/web/en/resource/technical/document/datasheet/DM00027543.pdf">LSM303DLHC Specifications</a>
 * </li>
 * </ul>
 *
 * @author nick.caballero
 */
public class MagnetometerDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x1E;

    public MagnetometerDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) 0x03);
        device.write(0x02, (byte) 0x00);
        device.write(0x01, (byte) 0x20);
    }

    @Override
    public void read() throws IOException {
        super.read();
        x = readBigEndianFromBuffer(0);
        z = readBigEndianFromBuffer(2);
        y = readBigEndianFromBuffer(4);
    }
}
