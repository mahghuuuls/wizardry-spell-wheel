package com.mahghuuuls.wizardryspellwheel;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlotCooldownsTest {
    @Test void samplesAreIsolatedAndOnlyVisibleSecondsRequireNewValues() {
        SlotCooldowns original = new SlotCooldowns();
        int[] source = {0, 240, 40};
        original.reset(source);
        source[1] = 1800;
        assertEquals(240, original.remaining(1));
        assertTrue(original.sameDisplay(new int[]{0,221,21}));
        assertFalse(original.sameDisplay(new int[]{0,220,21}));
        assertFalse(original.sameDisplay(source));
        assertEquals(0, original.remaining(3));
        original.reset(new int[]{0,1});
        assertFalse(original.sameDisplay(new int[]{0,0}));
        assertEquals(0, original.remaining(2));
    }
}
