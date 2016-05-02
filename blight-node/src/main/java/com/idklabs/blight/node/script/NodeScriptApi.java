package com.idklabs.blight.node.script;

import com.idklabs.blight.node.LedController;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.node.gyro.DelegatingConsumer;
import com.idklabs.blight.shared.proto.Consume;
import com.idklabs.blight.shared.proto.Led;

import java.util.function.Consumer;

/**
 * @author nick.caballero
 */
public class NodeScriptApi {

    private final AhrsConsumer ahrsConsumer;
    private final LedController ledController;
    private Thread gyroConsumerThread;
    private DelegatingConsumer scriptConsumer;

    public NodeScriptApi(AhrsConsumer ahrsConsumer, LedController ledController) {
        this.ahrsConsumer = ahrsConsumer;
        this.ledController = ledController;
    }

    public Runnable listen(Consumer<Consume.Response> consumer, int rate) {
        DelegatingConsumer scriptConsumer = createConsumer();

        Consume.Request request = Consume.Request.newBuilder().addTypes(Consume.Request.Type.ATTITUDE).setRate(rate).build();
        scriptConsumer.handleMessage(request);
        scriptConsumer.addListener(consumer);

        return () -> scriptConsumer.removeListener(consumer);
    }

    public void led(String color, int value) {
        ledController.setPwm(Led.Color.valueOf(color.toUpperCase()), value);
    }

    public void stop() {
        if (gyroConsumerThread != null) {
            gyroConsumerThread.interrupt();
            gyroConsumerThread = null;
        }
    }

    private synchronized DelegatingConsumer createConsumer() {
        if (scriptConsumer == null) {
            scriptConsumer = new DelegatingConsumer(ahrsConsumer);
            gyroConsumerThread = new Thread(scriptConsumer, "Script gyro consumer");
            gyroConsumerThread.start();
        }
        return scriptConsumer;
    }
}
