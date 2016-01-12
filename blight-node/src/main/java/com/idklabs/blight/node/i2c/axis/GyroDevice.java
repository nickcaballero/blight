package com.idklabs.blight.node.i2c.axis;

import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * <ul>
 * <li>
 * <a href="https://github.com/adafruit/Adafruit_L3GD20_U/blob/master/Adafruit_L3GD20_U.cpp">Adafruit L3GD20</a>
 * </li>
 * <li>
 * <a href="http://www.st.com/st-web-ui/static/active/en/resource/technical/document/datasheet/DM00036465.pdf">L3GD20 Specifications</a>
 * </li>
 * </ul>
 *
 * @author nick.caballero
 */
public class GyroDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x6B;

    private static final float SENSITIVITY = 0.070F;

    public GyroDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) (0x28 | 0x80));
        device.write(0x20, (byte) 0x00);
        device.write(0x20, (byte) 0x0F);
        device.write(0x23, (byte) 0x20);
    }

    @Override
    public void read() throws IOException {
        super.read();
        x = readLittleEndianFromBuffer(0) * SENSITIVITY;
        y = readLittleEndianFromBuffer(2) * SENSITIVITY;
        z = readLittleEndianFromBuffer(4) * SENSITIVITY;
    }
}
