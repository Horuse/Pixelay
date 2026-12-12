package dev.horuse.pixelay.layout;

/**
 * Defines interactive states for styling layout boxes.
 */
public enum State {
    /** Disabled state that ignores click interactions. */
    DISABLED,
    /** Hover state active when cursor is over the element. */
    HOVERED,
    /** Selected state for chosen items. */
    SELECTED,
    /** Keyboard focus, like CSS {@code :focus-visible}. */
    FOCUSED,
}
