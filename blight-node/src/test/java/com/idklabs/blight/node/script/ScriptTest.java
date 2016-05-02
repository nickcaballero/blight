package com.idklabs.blight.node.script;

import static com.idklabs.blight.shared.TestUtil.lockingTest;
import static com.idklabs.blight.shared.TestUtil.unlockAnswer;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.idklabs.blight.node.AbstractNodeTest;
import com.idklabs.blight.node.LedController;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.shared.proto.Led;
import com.idklabs.blight.shared.proto.Script;
import org.junit.Test;
import org.mockito.InOrder;

/**
 * @author nick.caballero
 */
public class ScriptTest extends AbstractNodeTest {

    private TestNodeApi testBoxApi;

    @Test
    public void testLedInvocation() throws Exception {
        String script = "node.led('red', 23);";

        lockingTest(consumer -> {
            doAnswer(unlockAnswer(consumer)).when(ledController).setPwm(Led.Color.RED, 23);
            scriptController.executeScript(mockExec(script));
        }).assertTrue();
    }

    @Test
    public void testTimeout() throws Exception {
        String script = "" +
                "setTimeout(function() {" +
                "  node.test(2);" +
                "}, 10);" +
                "node.test(1);";

        lockingTest(consumer -> {
            doAnswer(unlockAnswer(consumer)).when(testBoxApi).test(2);
            scriptController.executeScript(mockExec(script));
        }).assertTrue();

        InOrder inOrder = inOrder(testBoxApi);
        inOrder.verify(testBoxApi).test(1);
        inOrder.verify(testBoxApi).test(2);
    }

    @Test
    public void testInterval() throws Exception {
        String script = "" +
                "var c = 0;" +
                "var interval = setInterval(function() {" +
                "  if(c++ == 3) {" +
                "    clearInterval(interval);" +
                "    node.test(2);" +
                "  } else {" +
                "    node.test(1);" +
                "  }" +
                "}, 100);";

        lockingTest(consumer -> {
            doAnswer(unlockAnswer(consumer)).when(testBoxApi).test(2);
            scriptController.executeScript(mockExec(script));
        }).assertTrue();

        verify(testBoxApi, times(3)).test(1);
    }

    @Test
    public void testConsole() throws Exception {
        String script = "console.log('test', 23);";
        Script.ScriptExec exec = mockExec(script);

        ScriptConsole console = spy(new ScriptConsole(client));
        ScriptRunner runner = new ScriptRunner(scriptController, script, console);
        doReturn(runner).when(scriptController).buildRunner(exec);

        lockingTest(consumer -> {
            doAnswer(unlockAnswer(consumer)).when(console).log("test", "23");
            scriptController.executeScript(exec);
        }).assertTrue();
    }

    private Script.ScriptExec mockExec(String script) {
        return Script.ScriptExec.newBuilder().setScript(script).setLatch("test").build();
    }

    @Override
    protected NodeScriptApi mockBoxScriptApi() {
        testBoxApi = spy(new TestNodeApi(ahrsConsumer, ledController));
        return testBoxApi;
    }

    public static class TestNodeApi extends NodeScriptApi {
        public TestNodeApi(AhrsConsumer ahrsConsumer, LedController ledController) {
            super(ahrsConsumer, ledController);
        }

        public void test(Object value) {
        }
    }
}
