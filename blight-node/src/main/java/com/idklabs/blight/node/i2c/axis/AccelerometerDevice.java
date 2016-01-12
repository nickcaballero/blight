package com.idklabs.blight.node.i2c.axis;

import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * LSM303DLHC
 *
 * @author nick.caballero
 */
public class AccelerometerDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x32 >> 1;

    public AccelerometerDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) (0x28 | 0x80));
        device.write(0x23, (byte) 0x08);
        device.write(0x20, (byte) 0x47);
    }

    @Override
    public void read() throws IOException {
        super.read();
        x = readLittleEndianFromBuffer(0) >> 4;
        y = readLittleEndianFromBuffer(2) >> 4;
        z = readLittleEndianFromBuffer(4) >> 4;
    }
}
