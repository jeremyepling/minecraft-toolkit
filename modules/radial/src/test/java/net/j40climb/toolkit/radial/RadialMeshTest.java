package net.j40climb.toolkit.radial;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RadialMeshTest {
    private record Vertex(float x, float y, int color) {}
    private static final int FACE = 0xc0112233, RIM = 0xff998877;

    @Test void solidHubClosesAndPreservesFaceAndRimWinding() {
        var vertices = new ArrayList<Vertex>();
        RadialMesh.solid(100, 80, 0, 30, 0, Math.TAU, FACE, RIM,
                (x,y,c) -> vertices.add(new Vertex(x,y,c)));
        assertEquals(8 * (int) Math.ceil(Math.TAU * 30 / 5), vertices.size());
        assertEquals(new Vertex(100,80,FACE), vertices.getFirst());
        assertEquals(new Vertex(128,80,FACE), vertices.get(3));
        assertEquals(new Vertex(128,80,RIM), vertices.get(4));
        assertEquals(new Vertex(130,80,RIM), vertices.get(7));
        assertEquals(vertices.get(7), vertices.get(vertices.size()-2));
        for (int i = 0; i < vertices.size(); i += 8) {
            assertEquals(vertices.getFirst(), vertices.get(i));
            assertEquals(vertices.getFirst(), vertices.get(i+1));
        }
    }

    @Test void featherWidthStaysOnePixelAtDifferentScales() {
        var wedge = new RadialWheel(160,120,90).wedge(0,8);
        for (int scale : new int[]{1,2,4}) {
            var vertices = new ArrayList<Vertex>();
            RadialMesh.feathered(wedge,FACE,RIM,scale,(x,y,c) -> vertices.add(new Vertex(x,y,c)));
            Vertex a = vertices.get(3), b = vertices.get(2);
            assertEquals(FACE & 0xffffff, a.color());
            assertEquals(FACE, b.color());
            assertTrue(Math.abs(scale * Math.hypot(a.x()-b.x(),a.y()-b.y()) - 1) < 0.0001);
            assertEquals(0, vertices.size() % 20);
        }
        assertThrows(IllegalArgumentException.class, () -> RadialMesh.feathered(wedge,FACE,RIM,0,(x,y,c) -> {}));
    }
}
