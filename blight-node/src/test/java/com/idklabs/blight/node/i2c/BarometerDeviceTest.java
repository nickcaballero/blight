package com.idklabs.blight.node.i2c;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import com.idklabs.blight.node.i2c.BarometerDevice;
import org.junit.Assert;
import org.junit.Test;

import com.google.common.collect.Range;
import com.idklabs.blight.node.AbstractNodeTest;
import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/27/15.
 */
public class BarometerDeviceTest extends AbstractNodeTest {

    /**
     * Test calculations based on
     * <a href="http://www.adafruit.com/datasheets/BST-BMP180-DS000-09.pdf">data sheet constants</a>
     * 
     * @throws Exception
     */
    @Test
    public void testCalculations() throws Exception {
        long readPressure = barometerDevice.readPressure();
        Range<Long> range = Range.closed(69963L, 69965L);
        Assert.assertTrue(range.contains(readPressure));
    }

    @Override
    protected BarometerDevice mockBarometerDevice(I2CBus bus) throws Exception {
        BarometerDevice barometerDevice =
                        spy(new BarometerDevice(bus, BarometerDevice.Mode.ULTRA_LOW_POWER));

        // TODO Maybe break mocking down to I2C bytes for better coverage?
        int address = BarometerDevice.CALIBRATION_DATA_ADDRESS;
        doReturn((short) 408).when(barometerDevice).readSignedShort(address);
        doReturn((short) -72).when(barometerDevice).readSignedShort((address += 2));
        doReturn((short) -14383).when(barometerDevice).readSignedShort((address += 2));
        doReturn(32741).when(barometerDevice).readUnsignedShort((address += 2));
        doReturn(32757).when(barometerDevice).readUnsignedShort((address += 2));
        doReturn(23153).when(barometerDevice).readUnsignedShort((address += 2));
        doReturn((short) 6190).when(barometerDevice).readSignedShort((address += 2));
        doReturn((short) 4).when(barometerDevice).readSignedShort((address += 2));
        doReturn((short) -32768).when(barometerDevice).readSignedShort((address += 2));
        doReturn((short) -8711).when(barometerDevice).readSignedShort((address += 2));
        doReturn((short) 2868).when(barometerDevice).readSignedShort(address + 2);
        barometerDevice.readCalibration();

        doReturn(27898L).when(barometerDevice).readRawTemperature();
        doReturn(23843L).when(barometerDevice).readRawPressure();

        return barometerDevice;
    }
}
