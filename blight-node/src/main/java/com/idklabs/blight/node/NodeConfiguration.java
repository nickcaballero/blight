package com.idklabs.blight.node;

import com.idklabs.blight.node.ahrs.AdafruitAhrs;
import com.idklabs.blight.node.ahrs.Ahrs;
import com.idklabs.blight.node.gyro.Axis;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class NodeConfiguration {

    public NodeConfiguration(String[] args) throws Exception {
    }

    public Axis getAxis() {
        return Axis.Z;
    }

    public Class<? extends Ahrs> getAhrsClass() {
        return AdafruitAhrs.class;
    }

    public int getLedRange() {
        return 200;
    }
}
