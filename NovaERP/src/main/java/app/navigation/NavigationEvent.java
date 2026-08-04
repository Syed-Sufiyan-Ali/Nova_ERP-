package app.navigation;

import java.time.Instant;

/**
 * NavigationEvent
 *
 * Immutable value object describing a single navigation transition.
 *
 * <p>Created by {@link NavigationService} every time a navigation occurs
 * and passed to all registered {@link NavigationListener}s. Listeners
 * receive the event in both {@code beforeNavigation} and
 * {@code afterNavigation} callbacks, so the same object carries full
 * context for the entire lifecycle of one transition.</p>
 *
 * <p>Thread-safety: immutable after construction.</p>
 *
 * @param fromRoute  the route that was active before this transition;
 *                   {@code null} for the very first navigation
 * @param toRoute    the route being navigated to; never {@code null}
 * @param timestamp  instant at which this event was created
 * @param source     describes what triggered the navigation
 */
public record NavigationEvent(
        Route fromRoute,
        Route toRoute,
        Instant timestamp,
        NavigationSource source
) {

    /**
     * Canonical constructor — validates non-null constraints.
     *
     * @throws NullPointerException if {@code toRoute}, {@code timestamp},
     *                              or {@code source} is {@code null}
     */
    public NavigationEvent {
        if (toRoute   == null) throw new NullPointerException("toRoute must not be null");
        if (timestamp == null) throw new NullPointerException("timestamp must not be null");
        if (source    == null) throw new NullPointerException("source must not be null");
    }

    // ── Factory methods ───────────────────────────────────────────────

    /**
     * Creates a direct navigation event (e.g. user clicked a sidebar item).
     *
     * @param from the currently active route; may be {@code null}
     * @param to   the target route
     * @return a new {@code NavigationEvent} with source {@link NavigationSource#DIRECT}
     */
    public static NavigationEvent direct(Route from, Route to) {
        return new NavigationEvent(from, to, Instant.now(), NavigationSource.DIRECT);
    }

    /**
     * Creates a back-navigation event.
     *
     * @param from the currently active route
     * @param to   the route being restored from back-stack
     * @return a new {@code NavigationEvent} with source {@link NavigationSource#BACK}
     */
    public static NavigationEvent back(Route from, Route to) {
        return new NavigationEvent(from, to, Instant.now(), NavigationSource.BACK);
    }

    /**
     * Creates a forward-navigation event.
     *
     * @param from the currently active route
     * @param to   the route being restored from forward-stack
     * @return a new {@code NavigationEvent} with source {@link NavigationSource#FORWARD}
     */
    public static NavigationEvent forward(Route from, Route to) {
        return new NavigationEvent(from, to, Instant.now(), NavigationSource.FORWARD);
    }

    /**
     * Creates a programmatic navigation event (e.g. triggered by bootstrap
     * or a redirect after a failed permission check).
     *
     * @param from the currently active route; may be {@code null}
     * @param to   the target route
     * @return a new {@code NavigationEvent} with source {@link NavigationSource#PROGRAMMATIC}
     */
    public static NavigationEvent programmatic(Route from, Route to) {
        return new NavigationEvent(from, to, Instant.now(), NavigationSource.PROGRAMMATIC);
    }

    // ── Convenience accessors ─────────────────────────────────────────

    /**
     * Returns {@code true} if this is the application's very first navigation
     * (i.e. there was no previous route).
     *
     * @return {@code true} when {@code fromRoute} is {@code null}
     */
    public boolean isInitialNavigation() {
        return fromRoute == null;
    }

    /**
     * Returns {@code true} if the destination route is the same as the origin.
     * Callers may use this to skip unnecessary re-renders.
     *
     * @return {@code true} when {@code fromRoute} equals {@code toRoute}
     */
    public boolean isSameRoute() {
        return toRoute.equals(fromRoute);
    }

    @Override
    public String toString() {
        return String.format("NavigationEvent{%s → %s, source=%s, at=%s}",
                fromRoute, toRoute, source, timestamp);
    }


    // ── Nested enum ───────────────────────────────────────────────────

    /**
     * NavigationSource
     *
     * Describes what triggered a navigation transition.
     */
    public enum NavigationSource {

        /** User clicked a sidebar nav item or an in-screen link. */
        DIRECT,

        /** Back button or {@link NavigationService#back()} was called. */
        BACK,

        /** Forward button or {@link NavigationService#forward()} was called. */
        FORWARD,

        /**
         * Navigation was triggered by code (bootstrap, redirect after auth
         * failure, deep-link resolution, etc.).
         */
        PROGRAMMATIC
    }
}
