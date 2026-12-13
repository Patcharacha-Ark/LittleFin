package littlefin.aquatic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the behavior and boundary conditions of ActiveTime. */
class ActiveTimeTest {

    /** Tests matches day and night. */
    @Test
    void matchesDayAndNight() {
        assertTrue(ActiveTime.ALL_DAY.matches(ActiveTime.DAY));
        assertTrue(ActiveTime.ALL_DAY.matches(ActiveTime.NIGHT));
        assertTrue(ActiveTime.DAY.matches(ActiveTime.DAY));
        assertFalse(ActiveTime.DAY.matches(ActiveTime.NIGHT));
        assertFalse(ActiveTime.NIGHT.matches(ActiveTime.DAY));
    }

}
