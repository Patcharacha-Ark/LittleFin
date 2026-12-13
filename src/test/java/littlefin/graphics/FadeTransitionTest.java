package littlefin.graphics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Tests the behavior and boundary conditions of FadeTransition. */
class FadeTransitionTest {

    /** Tests callback runs once at full opacity. */
    @Test
    void callbackRunsOnceAtFullOpacity() {
        var fade = new FadeTransition();
        var calls = new AtomicInteger();
        fade.start(calls::incrementAndGet);
        fade.update(0.175);
        assertEquals(0.5, fade.alpha(), 1e-8);
        assertEquals(0, calls.get());
        fade.update(0.175);
        assertEquals(1, calls.get());
        fade.update(0.35);
        assertFalse(fade.active());
        assertEquals(0, fade.alpha(), 1e-8);
        assertEquals(1, calls.get());
    }

    /** Tests ignores overlapping start. */
    @Test
    void ignoresOverlappingStart() {
        var fade = new FadeTransition();
        var calls = new AtomicInteger();
        fade.start(calls::incrementAndGet);
        fade.start(() -> calls.addAndGet(100));
        fade.update(1);
        assertEquals(1, calls.get());
    }

}
