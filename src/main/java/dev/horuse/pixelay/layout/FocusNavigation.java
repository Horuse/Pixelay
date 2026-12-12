package dev.horuse.pixelay.layout;

import dev.horuse.pixelay.data.Rect;
import java.util.List;

/**
 * Picks the box that keyboard focus moves to, like spatial navigation in a browser or on a TV: the nearest box
 * that lies on the side of the direction. Boxes in the line of travel (they overlap the current one across the
 * movement axis) come first; the others are chosen only when no such box exists.
 */
final class FocusNavigation {

    private static final double EPSILON = 1.0e-6;
    /** Added to a box that is not in the line of travel, so any box that is in it wins. */
    private static final double OFF_LINE_PENALTY = 1.0e6;
    /** Among boxes not in the line of travel: how much one pixel of misalignment costs. */
    private static final double MISALIGNMENT_WEIGHT = 2;
    /** Tie-breaker: how much the offset between the centers across the movement axis costs, per pixel. */
    private static final double CENTER_WEIGHT = 0.1;

    private FocusNavigation() {}

    /**
     * @return the index of the candidate to focus next, or -1 if no candidate lies in the direction
     */
    static int next(Rect from, List<Rect> candidates, FocusDirection direction) {
        int best = -1;
        double bestScore = Double.POSITIVE_INFINITY;
        for (int i = 0; i < candidates.size(); i++) {
            double score = score(from, candidates.get(i), direction);
            if (score < bestScore) {
                best = i;
                bestScore = score;
            }
        }
        return best;
    }

    /** Lower is better; infinite if {@code to} is not on the side of the direction. */
    private static double score(Rect from, Rect to, FocusDirection direction) {
        boolean horizontal = direction == FocusDirection.LEFT || direction == FocusDirection.RIGHT;
        boolean positive = direction == FocusDirection.RIGHT || direction == FocusDirection.DOWN;

        double fromStart = horizontal ? from.x() : from.y();
        double fromEnd = horizontal ? from.right() : from.bottom();
        double toStart = horizontal ? to.x() : to.y();
        double toEnd = horizontal ? to.right() : to.bottom();
        double fromCenter = (fromStart + fromEnd) / 2;
        double toCenter = (toStart + toEnd) / 2;

        // The box must be centered past the current one, and must not end before it does.
        boolean ahead = positive ? toCenter > fromCenter + EPSILON : toCenter < fromCenter - EPSILON;
        boolean beyond = positive ? toEnd > fromEnd + EPSILON : toStart < fromStart - EPSILON;
        if (!ahead || !beyond) {
            return Double.POSITIVE_INFINITY;
        }
        double gap = Math.max(0, positive ? toStart - fromEnd : fromStart - toEnd);

        double fromCrossStart = horizontal ? from.y() : from.x();
        double fromCrossEnd = horizontal ? from.bottom() : from.right();
        double toCrossStart = horizontal ? to.y() : to.x();
        double toCrossEnd = horizontal ? to.bottom() : to.right();
        double misalignment = Math.max(0, Math.max(fromCrossStart, toCrossStart) - Math.min(fromCrossEnd, toCrossEnd));
        double centers = Math.abs((fromCrossStart + fromCrossEnd) / 2 - (toCrossStart + toCrossEnd) / 2);

        double penalty = misalignment > 0 ? OFF_LINE_PENALTY : 0;
        return penalty + gap + MISALIGNMENT_WEIGHT * misalignment + CENTER_WEIGHT * centers;
    }
}
