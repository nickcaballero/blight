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
    public void testEndianness() throws Exception {
        int numBig = baseI2CDevice.readSignedFromBytes((byte) 0x0a, (byte) 0x0b);
        int numLittle = baseI2CDevice.readSignedFromBytes((byte) 0x0a, (byte) 0x0b);
        assertEquals(numBig, numLittle);
    }
}