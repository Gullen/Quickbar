package uk.co.gullen.quickbar;

import java.util.Objects;
import java.util.function.Predicate;

/** Identity-based, one-shot routing for one Quickbar-launched recipe viewer session. */
final class RecipeReturnRoute<S> {
    private S origin, parent, viewer;
    private Predicate<S> related;
    private boolean escapeRequested, transientParent;

    boolean active() { return viewer != null; }

    boolean isViewer(S screen) {
        return active() && !transientParent && screen == viewer;
    }

    void arm(S origin, S parent, S viewer, Predicate<S> related) {
        clear();
        if (origin == null || parent == null || viewer == null ||
                origin == parent || origin == viewer || parent == viewer) return;
        this.origin = origin;
        this.parent = parent;
        this.viewer = viewer;
        this.related = Objects.requireNonNull(related);
    }

    void noteKey(S current, boolean escape) {
        if (isViewer(current)) escapeRequested = escape;
    }

    S opening(S current, S next, boolean physicalEscapeDown) {
        if (!active()) return next;

        // JEI can temporarily restore its parent while refreshing the recipe screen.
        // Leave non-Escape returns alone; only keep the route for a synchronous reopen.
        if (transientParent) {
            if (current == parent && next != null && (next == viewer || related.test(next))) {
                viewer = next;
                transientParent = false;
                escapeRequested = false;
            } else clear();
            return next;
        }

        if (current != viewer) {
            clear();
            return next;
        }
        if (next == parent) {
            if (escapeRequested || physicalEscapeDown) {
                S destination = origin;
                clear();
                return destination;
            }
            transientParent = true;
            escapeRequested = false;
            return next;
        }
        if (next != null && (next == viewer || related.test(next))) {
            // Preserve normal navigation between recipe/uses/tree pages.
            viewer = next;
            escapeRequested = false;
        } else clear();
        return next;
    }

    void tick(S current) {
        if (active() && (transientParent || current != viewer)) clear();
        else escapeRequested = false;
    }

    void clear() {
        origin = parent = viewer = null;
        related = null;
        escapeRequested = transientParent = false;
    }
}
