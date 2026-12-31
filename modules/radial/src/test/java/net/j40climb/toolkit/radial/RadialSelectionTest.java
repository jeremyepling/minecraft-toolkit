package net.j40climb.toolkit.radial;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RadialSelectionTest {
    private static final class Slice implements RadialSelection.Target {
        final RadialWedge wedge;
        boolean enabled = true;
        int choices;

        Slice(int cx) {
            wedge = new RadialWheel(cx, 120, 90).wedge(0, 4);
        }

        public boolean isMouseOver(double x, double y) {
            return enabled && wedge.contains(x, y);
        }

        public void selectOnRelease() {
            choices++;
        }
    }

    @Test
    void releaseUsesTheHighlightedGuiPixelAndSelectsOnlyOnceAcrossRings() {
        var left = new Slice(100);
        var right = new Slice(300);
        var controls = List.of("hub", left, right);
        var selection = new RadialSelection();
        selection.release(controls, 300, 30.9); // GUI pixel 30 is outside the ring
        selection.release(controls, 100, 60);
        assertEquals(0, left.choices + right.choices);

        selection = new RadialSelection();
        selection.release(controls, 300, 60);
        selection.release(controls, 100, 60);
        assertEquals(1, right.choices);
        assertEquals(0, left.choices);
    }

    @Test
    void explicitChoiceSuppressesReleaseEvenAfterRebuildingTheWidgets() {
        var selection = new RadialSelection();
        selection.choseExplicitly();
        var replacement = new Slice(100);
        selection.release(List.of(replacement), 100, 60);
        assertTrue(selection.consumed());
        assertEquals(0, replacement.choices);
    }

    @Test
    void hubOutsideAndLockedSegmentsCancel() {
        var slice = new Slice(100);
        new RadialSelection().release(List.of(slice), 100, 120);
        new RadialSelection().release(List.of(slice), 100, 0);
        slice.enabled = false;
        new RadialSelection().release(List.of(slice), 100, 60);
        assertEquals(0, slice.choices);
    }
}
