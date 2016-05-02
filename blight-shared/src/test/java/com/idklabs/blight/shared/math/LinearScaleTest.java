package com.idklabs.blight.shared.math;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author nick.caballero
 */
public class LinearScaleTest {
    @Test
    public void testScale() throws Exception {
        LinearScale linearScale = new LinearScale(0, 100, 0, 50);
        assertEquals(25, linearScale.scale(50), 0);
    }
}