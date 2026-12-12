package dev.horuse.pixelay.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.horuse.pixelay.data.Rect;
import java.util.List;
import org.junit.jupiter.api.Test;

class FocusNavigationTest {

    // Column 0: a tall card (rows 0-1) and a card (row 2). Column 1: three single cards. Canvas y points down.
    private static final Rect TALL = new Rect(0, 0, 100, 200);
    private static final Rect LOW = new Rect(0, 200, 100, 100);
    private static final Rect C1 = new Rect(100, 0, 100, 100);
    private static final Rect C2 = new Rect(100, 100, 100, 100);
    private static final Rect C3 = new Rect(100, 200, 100, 100);

    private static int next(Rect from, FocusDirection direction, Rect... others) {
        return FocusNavigation.next(from, List.of(others), direction);
    }

    @Test
    void movesToTheNeighbourInEachDirection() {
        assertEquals(0, next(C1, FocusDirection.DOWN, C2, C3));
        assertEquals(0, next(C3, FocusDirection.UP, C2, C1));
        assertEquals(0, next(TALL, FocusDirection.RIGHT, C1, C2, C3));
        assertEquals(0, next(C1, FocusDirection.LEFT, TALL, LOW));
    }

    @Test
    void staysWhenNothingLiesInTheDirection() {
        assertEquals(-1, next(C1, FocusDirection.UP, C2, C3, TALL, LOW));
        assertEquals(-1, next(C3, FocusDirection.DOWN, C1, C2, TALL, LOW));
        assertEquals(-1, next(TALL, FocusDirection.LEFT, LOW, C1, C2, C3));
        assertEquals(-1, next(C2, FocusDirection.RIGHT, C1, C3, TALL, LOW));
    }

    @Test
    void aTallCardIsReachedFromAnyRowItCovers() {
        assertEquals(0, next(C1, FocusDirection.LEFT, TALL, LOW));
        assertEquals(0, next(C2, FocusDirection.LEFT, TALL, LOW));
        assertEquals(1, next(C3, FocusDirection.LEFT, TALL, LOW));
    }

    @Test
    void leavingATallCardGoesToTheCardBelowOrBesideIt() {
        assertEquals(0, next(TALL, FocusDirection.DOWN, LOW, C3));
        assertEquals(0, next(LOW, FocusDirection.UP, TALL, C1));
        assertEquals(2, next(LOW, FocusDirection.RIGHT, TALL, C1, C3));
    }

    @Test
    void prefersTheBoxThatLinesUpOverACloserOneThatDoesNot() {
        Rect lined = new Rect(0, 300, 100, 100);
        Rect closerButOffside = new Rect(150, 110, 100, 100);
        assertEquals(0, next(new Rect(0, 0, 100, 100), FocusDirection.DOWN, lined, closerButOffside));
    }

    @Test
    void ignoresBoxesBehind() {
        assertEquals(-1, next(C2, FocusDirection.DOWN, C1, TALL));
    }
}
