package net.j40climb.toolkit.input;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static net.j40climb.toolkit.input.TapHoldGesture.Action.*;
import static org.junit.jupiter.api.Assertions.*;

class TapHoldGestureTest {
    private final TapHoldGesture gesture = new TapHoldGesture();
    private final List<TapHoldGesture.Action> actions = new ArrayList<>();

    private void sample(long now, boolean down, int clicks) {
        gesture.update(down, clicks, now, actions::add);
        assertEquals(down, gesture.isDown());
    }

    @Test
    void firstTapIsDeferredUntilAfterTheInclusiveDeadline() {
        sample(0, true, 1);
        sample(30, false, 0);
        sample(280, false, 0);
        assertTrue(actions.isEmpty());
        sample(281, false, 0);
        sample(600, false, 0);
        assertEquals(List.of(TAP), actions);
    }

    @Test
    void secondPressAtDeadlineClaimsFirstTapEvenIfReleasedLater() {
        sample(0, true, 1);
        sample(30, false, 0);
        sample(280, true, 1);
        sample(350, true, 0);
        assertTrue(actions.isEmpty());
        sample(360, false, 0);
        sample(900, false, 0);
        assertEquals(List.of(DOUBLE_TAP), actions);
    }

    @Test
    void newPressAfterDeadlineFlushesPreviousTap() {
        sample(0, true, 1);
        sample(10, false, 0);
        sample(261, true, 1);
        assertEquals(List.of(TAP), actions);
        sample(270, false, 0);
        sample(521, false, 0);
        assertEquals(List.of(TAP, TAP), actions);
    }

    @Test
    void holdOpensOnceAndReleaseDoesNotCommit() {
        sample(0, true, 1);
        sample(299, true, 0);
        assertTrue(actions.isEmpty());
        sample(300, true, 0);
        assertEquals(List.of(HOLD), actions);
        sample(380, true, 1);
        sample(420, true, 0);
        sample(470, false, 0);
        sample(920, false, 0);
        assertEquals(List.of(HOLD), actions);
    }

    @Test
    void lateTickAfterSecondHoldReleaseCannotChooseDoubleTap() {
        sample(0, true, 1);
        sample(20, false, 0);
        sample(110, true, 1);
        sample(410, false, 0);
        sample(900, false, 0);
        assertTrue(actions.isEmpty());
    }

    @Test
    void changingContextCancelsPendingTapsAndHolds() {
        sample(0, false, 1);
        gesture.reset();
        sample(350, false, 0);
        sample(400, true, 1);
        gesture.reset();
        assertFalse(gesture.isDown());
        sample(720, false, 0);
        sample(1000, false, 0);
        assertTrue(actions.isEmpty());
    }

    @Test
    void multipleClicksBetweenSamplesAreDeliveredInOrder() {
        sample(0, false, 1);
        sample(251, false, 3);
        assertEquals(List.of(TAP, DOUBLE_TAP), actions);
        sample(502, false, 0);
        assertEquals(List.of(TAP, DOUBLE_TAP, TAP), actions);
    }
}
