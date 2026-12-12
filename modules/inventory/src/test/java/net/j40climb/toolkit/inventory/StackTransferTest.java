package net.j40climb.toolkit.inventory;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

class StackTransferTest {
    @Test
    void partialTransferAndRetryMoveEachNamedItemOnce() {
        var cargo = new ArrayList<>(List.of("named", "named", "named"));
        var destination = new ArrayList<String>();
        IntUnaryOperator deliver = capacity -> StackTransfer.move(cargo.size(), () -> {
            int accepted = Math.min(cargo.size(), capacity - destination.size());
            destination.addAll(cargo.subList(0, accepted));
            return accepted;
        }, n -> cargo.subList(0, n).clear());
        assertEquals(2, deliver.applyAsInt(2));
        assertEquals(0, deliver.applyAsInt(2));
        assertEquals(List.of("named"), cargo);
        assertEquals(List.of("named", "named"), destination);
        assertEquals(1, deliver.applyAsInt(3));
        assertEquals(List.of(), cargo);
        assertEquals(List.of("named", "named", "named"), destination);
        assertEquals(0, StackTransfer.move(cargo.size(), () -> fail(), n -> fail()));
    }

    @Test
    void rejectedOrInvalidAcceptanceNeverDebitsSource() {
        assertEquals(0, StackTransfer.move(3, () -> 0, n -> fail()));
        assertThrows(IllegalStateException.class, () -> StackTransfer.move(3, () -> -1, n -> fail()));
        assertThrows(IllegalStateException.class, () -> StackTransfer.move(3, () -> 4, n -> fail()));
        assertThrows(IllegalArgumentException.class, () -> StackTransfer.move(3, () -> {
            throw new IllegalArgumentException("Destination unavailable");
        }, n -> fail()));
    }
}
