package com.idklabs.blight.node;

import java.util.Collections;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;

import com.idklabs.blight.shared.proto.Led.Color;
import com.pi4j.wiringpi.SoftPwm;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class LedControllerTest extends AbstractNodeTest {

    private final Map<Color, Integer> ledPins = NodeRunner.DEFAULT_LED_PINS;
    private final int range = 100;

    @Override
    protected LedController mockLedController() {
        return Mockito.spy(new LedController(ledPins, range));
    }

    @Test
    public void testCreatePwm() throws Exception {
        Assert.assertNotNull(ledController);
        for (Map.Entry<Color, Integer> entry : ledPins.entrySet()) {
            PowerMockito.verifyStatic();
            SoftPwm.softPwmCreate(entry.getValue(), 0, range);

            Assert.assertEquals(0, ledController.getPinState(entry.getKey()));
        }
    }

    @Test
    public void testSetPwm() throws Exception {
        Color color = Color.RED;
        ledController.setPwm(color, 0);

        Mockito.verify(ledController, Mockito.atLeastOnce()).getPinForLed(color);
        PowerMockito.verifyStatic();
        SoftPwm.softPwmWrite(ledPins.get(color), 0);
    }

    @Test
    public void testGetPinForLed() throws Exception {
        for (Map.Entry<Color, Integer> entry : ledPins.entrySet()) {
            int pinForLed = ledController.getPinForLed(entry.getKey());
            Assert.assertEquals((int) entry.getValue(), pinForLed);
        }
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testMissingPinForLed() throws Exception {
        Map<Color, Integer> ledPins = Collections.singletonMap(Color.RED, 0);
        LedController ledController = new LedController(ledPins, 100);
        ledController.getPinForLed(Color.BLUE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOverOfRange() throws Exception {
        LedController ledController = new LedController(ledPins, 50);
        ledController.setPwm(Color.RED, 51);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueUnderOfRange() throws Exception {
        ledController.setPwm(Color.RED, -1);
    }
}
