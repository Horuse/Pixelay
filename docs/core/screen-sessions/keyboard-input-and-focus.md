# Keyboard Input & Focus

A player can control a `ScreenSession` with the keyboard. The keys W, A, S, D and Space move a focus ring between buttons and press them. This is similar to the Tab key in a browser.

## Keys

Pixelay reads the keys from the movement input of the player. The player does not ride a vehicle, and the server does not need a client mod.

| Key | `ScreenKey` | Default action |
| :--- | :--- | :--- |
| W | `UP` | Moves focus up. |
| S | `DOWN` | Moves focus down. |
| A | `LEFT` | Moves focus left. |
| D | `RIGHT` | Moves focus right. |
| Space | `CONFIRM` | Presses the focused box, as a click does. |

Each key fires once for each press. A held key does not repeat.

The Enter key is not available. The Minecraft client does not send a packet for it during play.

## Focus Navigation

Focus moves to the nearest focusable box in the direction of the key. Boxes in the line of travel come first. Pixelay uses other boxes only when no box is in the line of travel.

A box is focusable when all of these conditions are true:
- The box is visible and inside the clip area of its parent.
- The box has a click handler (`.onClick(...)` or a button).
- The box and its ancestors are not disabled.

The first key press only puts the focus on a box. Pixelay chooses the box in this order:
1. A box with `State.SELECTED`.
2. The box under the cursor.
3. The top-left box.

A mouse click removes the focus ring. Hover and focus are separate states, so the cursor can hover one box while the keyboard focuses another.

## Focus Ring

A focused box gets `State.FOCUSED`. If the box has no outline of its own, Pixelay draws a white ring of 2 px around it. The ring does not change the layout.

To change the ring, set an outline in the `FOCUSED` state:

```java
Button play = new Button(32, () -> "Play", player -> start(player))
    .state(State.FOCUSED, s -> s.outline(3, "#FACC15").outlineOffset(2));
```

See [Box Model](../layout-engine/box-model.md) for `outline` and [Pseudo-States & Styles](../transitions-and-styling/pseudo-states-and-styles.md) for `State.FOCUSED`.

## Scrolling

W and S scroll the layout when it has a scrollable area. In this case W and S do not move the focus. A and D always move the focus.

Pixelay does not scroll a focused box into view. Keep the focusable boxes of a screen in the visible area.

## Custom Key Handling

Use `onKey` to handle the keys yourself. The callback returns `true` when it handled the key. If it returns `false`, Pixelay uses the default action.

```java
ScreenSession.builder(player)
    .camera(location)
    .content(canvas -> mount(player, root))
    .onKey((session, key) -> {
        if (key == ScreenKey.CONFIRM && ready) {
            confirm(player);
            return true;
        }
        return false;
    })
    .open();
```

The callback runs on the main server thread.
