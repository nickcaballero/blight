package com.idklabs.blight.node.script;

import com.idklabs.blight.node.AbstractNodeTest;
import com.idklabs.blight.shared.proto.Led;
import com.idklabs.blight.shared.proto.Script;
import org.junit.Test;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.idklabs.blight.shared.TestUtil.lockingTest;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doAnswer;

/**
 * @author nick.caballero
 */
public class ScriptTest extends AbstractNodeTest {

    @Test
    public void testLedInvocation() throws Exception {
        String script = "box.led('red', 23);";

        assertTrue(lockingTest(booleanConsumer -> {
            doAnswer(invocation -> {
                booleanConsumer.accept(true);
                return null;
            }).when(ledController).setPwm(Led.Color.RED, 23);
            scriptController.executeScript(Script.ScriptExec.newBuilder().setScript(script).build());
        }).get());
    }

    @Test
    public void testScheduling() throws Exception {
        String script = "var level = 0;\n" +
                "var change = 0;\n" +
                "setInterval(function() {\n" +
                "box.led('green', level);\n" +
                "if(level == 20) {\n" +
                "change = -1;\n" +
                "} else if(level == 0) {\n" +
                "change = 1;\n" +
                "}\n" +
                "level += change;\n" +
                "}, 100);";

        assertTrue(lockingTest(booleanConsumer -> {
            AtomicInteger count = new AtomicInteger(0);
            doAnswer(invocation -> {
                if (count.addAndGet(1) == 3) {
                    booleanConsumer.accept(true);
                }
                return null;
            }).when(scriptApi).stop();
            scriptController.executeScript(Script.ScriptExec.newBuilder().setScript(script).build());
        }).get(5, TimeUnit.SECONDS));
    }
}
