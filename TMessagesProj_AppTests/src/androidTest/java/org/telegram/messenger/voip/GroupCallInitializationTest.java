package org.telegram.messenger.voip;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class GroupCallInitializationTest {
    @Test
    public void createsGroupAndConferenceOnNativeAudioThreads() throws Exception {
        // Both engines can be selected by the app's group call configuration.
        for (boolean referenceEngine : new boolean[]{true, false}) {
            for (boolean conference : new boolean[]{false, true}) {
                String engine = referenceEngine ? GroupCallEngine.NAME_REFERENCE : GroupCallEngine.NAME_CUSTOM;
                CountDownLatch ready = new CountDownLatch(1);
                AtomicReference<String> joinPayload = new AtomicReference<>();
                File log = new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir(),
                        "group-call-initialization-" + engine + "-" + conference + ".log");
                NativeInstance instance = NativeInstance.makeGroup(log.getAbsolutePath(), 0, false, true,
                        (ssrc, payload) -> {
                            joinPayload.set(payload);
                            ready.countDown();
                        },
                        (uids, levels, voice) -> {},
                        (task, ssrcs) -> {},
                        conference, CallAudioDevice.MODE_JAVA, referenceEngine, OpusDred.GroupSettings.NONE);
                try {
                    instance.resetGroupInstance(true, false);
                    String scenario = engine + ", conference=" + conference;
                    assertTrue("Native group call did not produce a join payload for " + scenario,
                            ready.await(30, TimeUnit.SECONDS));
                    JSONObject payload = new JSONObject(joinPayload.get());
                    assertNotEquals(scenario, 0, payload.getInt("ssrc"));
                    assertTrue(scenario, payload.getString("ufrag").length() > 0);
                    assertTrue(scenario, payload.getString("pwd").length() > 0);
                } finally {
                    instance.stopGroup();
                }
            }
        }
    }
}
