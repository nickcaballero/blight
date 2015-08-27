package com.idklabs.blight.node.gyro.device;

import com.pi4j.io.i2c.I2CBus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * Created by nick.caballero on 8/27/15.
 */
@RunWith(MockitoJUnitRunner.class)
public class BaseI2CDeviceTest {

    private BaseI2CDevice baseI2CDevice;

    @Before
    public void setUp() throws Exception {
        baseI2CDevice = new BaseI2CDevice(Mockito.mock(I2CBus.class), 0) {
        };
    }

    @Test
    public void testSignedEndianness() throws Exception {
        int test = 32767;
        byte msb = (byte) (test & 0xFF);
        byte lsb = (byte) ((test >> 8) & 0xFF);

        int result = baseI2CDevice.readSignedFromBytes(msb, lsb);
        assertEquals(test, result);
    }

    @Test
    public void testUnsignedEndianness() throws Exception {
        int test = 65535;
        byte msb = (byte) (test & 0xFF);
        byte lsb = (byte) ((test >> 8) & 0xFF);

        int unsignedResult = baseI2CDevice.readUnsignedFromBytes(msb, lsb);
        short signedResult = baseI2CDevice.readSignedFromBytes(msb, lsb);
        assertNotEquals(signedResult, unsignedResult);
        assertEquals(test, unsignedResult);

    }
}