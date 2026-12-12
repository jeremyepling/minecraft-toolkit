package net.j40climb.toolkit.inventory;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class StackInsertionTest {
    private record Stack(String name, int count) {
        Stack withCount(int next) { return new Stack(name, next); }
    }

    private static final Stack EMPTY = new Stack("", 0);
    private static final Stack PLAIN = new Stack("", 1);
    private static final Stack NAMED = new Stack("Courier's copper", 1);
    private static final StackInsertion<Stack> INSERTION = new StackInsertion<>(
            s -> s.count() == 0, (a, b) -> a.name().equals(b.name()), Stack::count);

    private static long add(List<Stack> slots, Stack sample, long offered, int limit) {
        return INSERTION.mergeThenFill(slots, sample, offered, limit,
                (slot, amount) -> {
                    Stack current = slots.get(slot);
                    slots.set(slot, current.withCount(current.count() + amount));
                },
                (slot, amount) -> slots.set(slot, sample.withCount(amount)));
    }

    @Test
    void mergesBeforeEarlierEmptySlotsAndPreservesComponentsAndOriginalDraft() {
        var original = List.of(EMPTY, PLAIN, NAMED.withCount(13), EMPTY, NAMED.withCount(14));
        var draft = new ArrayList<>(original);
        assertEquals(17, add(draft, NAMED, 17, 16));
        assertEquals(List.of(NAMED.withCount(12), PLAIN, NAMED.withCount(16), EMPTY, NAMED.withCount(16)), draft);
        assertSame(original.get(1), draft.get(1));
        assertEquals(13, original.get(2).count());
        assertEquals(14, original.get(4).count());
    }

    @Test
    void reportsPartialAcceptanceAndLeavesFullOrOverfullSlotsAlone() {
        var slots = new ArrayList<>(List.of(PLAIN.withCount(65), NAMED, EMPTY, PLAIN.withCount(63), EMPTY));
        assertEquals(129, add(slots, PLAIN, Long.MAX_VALUE, 64));
        assertEquals(0, add(slots, PLAIN, 1, 64));
        assertEquals(List.of(PLAIN.withCount(65), NAMED, PLAIN.withCount(64),
                PLAIN.withCount(64), PLAIN.withCount(64)), slots);
    }

    @Test
    void emptyOffersAndZeroCapacityDoNotWrite() {
        var slots = List.of(EMPTY);
        assertEquals(0, add(slots, EMPTY, 1, 64));
        assertEquals(0, add(slots, NAMED, 0, 64));
        assertEquals(0, add(slots, NAMED, 1, 0));
    }
}
