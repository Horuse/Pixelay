package dev.horuse.pixelay.screen;

/**
 * A key the player presses during a {@link ScreenSession}. The keys come from the movement input
 * (W, S, A, D and space), so the player does not need to ride anything for the server to see them.
 */
public enum ScreenKey {
    /** W. */
    UP,
    /** S. */
    DOWN,
    /** A. */
    LEFT,
    /** D. */
    RIGHT,
    /** Space. */
    CONFIRM,
}
