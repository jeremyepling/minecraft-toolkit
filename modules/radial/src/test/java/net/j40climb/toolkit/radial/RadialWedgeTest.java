package net.j40climb.toolkit.radial;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RadialWedgeTest {
    private static RadialWedge wedge(int index, int count) {
        return new RadialWheel(160, 120, 90).wedge(index, count);
    }

    @ParameterizedTest
    @CsvSource({"0,false", "29.99,false", "30,true", "89.99,true", "90,false", "91,false"})
    void innerEdgeBelongsToRingAndOuterEdgeDoesNot(double radius, boolean inside) {
        assertEquals(inside, wedge(0, 10).contains(160, 120 - radius));
    }

    @ParameterizedTest
    @CsvSource({"0,120,80", "1,200,80", "2,200,160", "3,120,160"})
    void exactDiagonalBelongsToClockwiseWedge(int expected, int x, int y) {
        for (int i = 0; i < 4; i++) assertEquals(i == expected, wedge(i, 4).contains(x, y));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 6, 8, 10})
    void eachSlotOwnsItsLabelAndHalfThePaintedGapIncludingWraparound(int count) {
        assertEquals(160, wedge(0, count).labelX());
        assertEquals(60, wedge(0, count).labelY());
        for (int i = 0; i < count; i++) {
            var current = wedge(i, count);
            var next = wedge((i + 1) % count, count);
            assertTrue(current.contains(current.labelX(), current.labelY()));
            double edge = Math.toRadians(-90 + (i + 0.5) * 360 / count);
            assertTrue(current.end() < edge - 0.001);
            assertTrue(inside(current, edge - 0.001));
            assertFalse(inside(next, edge - 0.001));
            assertFalse(inside(current, edge + 0.001));
            assertTrue(inside(next, edge + 0.001));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 6, 8, 10})
    void spansCoverExactlyThePaintedAreaIncludingTheTwoPixelRim(int count) {
        var slot = wedge(count - 1, count);
        boolean[][] covered = new boolean[180][180];
        for (var span : slot.spans()) {
            for (int x = span.x(); x < span.end(); x++) {
                assertFalse(covered[x - 70][span.y() - 30]);
                covered[x - 70][span.y() - 30] = true;
                assertEquals(Math.hypot(x + 0.5 - 160, span.y() + 0.5 - 120) >= 88, span.rim());
            }
        }
        for (int x = 70; x < 250; x++) {
            for (int y = 30; y < 210; y++) {
                assertEquals(slot.painted(x + 0.5, y + 0.5), covered[x - 70][y - 30]);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"320,240,120", "192,360,96", "512,512,138"})
    void hubAndRingShareTheInnerEdgeWithoutOverlapping(int width, int height, int radius) {
        var wheel = new RadialWheel(160, 120, RadialWheel.fitRadius(width, height));
        assertEquals(radius, wheel.outer());
        assertTrue(wheel.containsHub(160, 120 - wheel.inner() + 0.01));
        assertFalse(wheel.containsHub(160, 120 - wheel.inner()));
        assertTrue(wheel.wedge(0, 8).contains(160, 120 - wheel.inner()));
    }

    private static boolean inside(RadialWedge wedge, double angle) {
        return wedge.contains(160 + 60 * Math.cos(angle), 120 + 60 * Math.sin(angle));
    }
}
