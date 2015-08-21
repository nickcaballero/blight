package com.idklabs.blight.node;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import com.pi4j.jni.I2C;
import com.pi4j.util.NativeLibraryLoader;
import com.pi4j.wiringpi.Gpio;
import com.pi4j.wiringpi.SoftPwm;

/**
 * Created by nick.caballero on 8/20/15.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NativeLibraryLoader.class, SoftPwm.class, Gpio.class, I2C.class})
public abstract class AbstractTest {

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(NativeLibraryLoader.class);
        PowerMockito.mockStatic(SoftPwm.class);
        PowerMockito.mockStatic(Gpio.class);
        PowerMockito.mockStatic(I2C.class);
    }
}
