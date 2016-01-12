package com.idklabs.blight.node;

import java.util.Map;

import com.google.common.collect.Maps;
import com.idklabs.blight.shared.proto.Led.Color;
import com.pi4j.wiringpi.SoftPwm;


/**
 * Created by nick.caballero on 8/20/15.
 */
public class LedController {

    private final Map<Color, Integer> ledPins;
    private final Map<Integer, Integer> state;
    private final int range;

    public LedController(Map<Color, Integer> ledPins, int range) {
        this.ledPins = ledPins;
        this.range = range;
        this.state = Maps.newHashMapWithExpectedSize(ledPins.size());

        for (Map.Entry<Color, Integer> entry : ledPins.entrySet()) {
            int pin = entry.getValue();
            state.put(pin, 0);
            if (SoftPwm.softPwmCreate(pin, 0, range) != 0) {
                throw new IllegalStateException(
                                "Failed to initialize PWM for " + entry.getKey() + " pin - " + pin);
            }
        }
    }

    public int getRange() {
        return range;
    }

    public void setPwm(Color color, int value) {
        if (value > range || value < 0) {
            throw new IllegalArgumentException("Value is outside of range - " + value);
        }
        int pin = getPinForLed(color);
        state.put(pin, value);
        SoftPwm.softPwmWrite(pin, value);
    }

    public int getPinState(Color color) {
        return state.get(getPinForLed(color));
    }

    public int getPinForLed(Color color) {
        Integer pin = getLedPins().get(color);
        if (pin == null) {
            throw new UnsupportedOperationException("LED " + color + " not supported");
        }
        return pin;
    }

    protected Map<Color, Integer> getLedPins() {
        return ledPins;
    }
}
