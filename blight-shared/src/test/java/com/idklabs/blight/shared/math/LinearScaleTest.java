package com.idklabs.blight.shared.math;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Created by nick.caballero on 8/27/15.
 */
public class LinearScaleTest {
    @Test
    public void testScale() throws Exception {
        LinearScale linearScale = new LinearScale(0, 100, 0, 50);
        assertEquals(25, linearScale.scale(50), 0);
    }
}