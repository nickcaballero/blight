package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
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
        x = readLittleEndianFromBuffer(0);
        z = readLittleEndianFromBuffer(2);
        y = readLittleEndianFromBuffer(4);
    }
}
