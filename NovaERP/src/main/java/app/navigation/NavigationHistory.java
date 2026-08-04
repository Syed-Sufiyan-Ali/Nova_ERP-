package app.navigation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.Collections;
import java.util.List;

/**
 * NavigationHistory
 *
 * Tracks the stack of visited routes to support back/forward navigation.
 * Managed by {@link SceneManager} — external code does not call this directly.
 *
 * Responsibility: navigation state only — no scene loading, no UI.
 */
final class NavigationHistory {

    private static final Logger log = LoggerFactory.getLogger(NavigationHistory.class);
    public static final int MAX_HISTORY = 50;

    private final Deque<Route> backStack    = new ArrayDeque<>();
    private final Deque<Route> forwardStack = new ArrayDeque<>();
    private Route current;

    /**
     * Records a navigation to the given route.
     * Clears the forward stack (same behaviour as a web browser).
     */
    void push(Route route) {
        if (current != null) {
            if (backStack.size() >= MAX_HISTORY) {
                backStack.removeLast();
            }
            backStack.push(current);
        }
        forwardStack.clear();
        current = route;
        log.debug("Navigated to: {}. History size: {}", route, backStack.size());
    }

    /**
     * Goes back one step.
     *
     * @return the previous route, or empty if there is no history
     */
    Optional<Route> back() {
        if (backStack.isEmpty()) return Optional.empty();
        forwardStack.push(current);
        current = backStack.pop();
        log.debug("Back to: {}", current);
        return Optional.of(current);
    }

    /**
     * Goes forward one step.
     *
     * @return the next route, or empty if there is no forward history
     */
    Optional<Route> forward() {
        if (forwardStack.isEmpty()) return Optional.empty();
        backStack.push(current);
        current = forwardStack.pop();
        log.debug("Forward to: {}", current);
        return Optional.of(current);
    }

    Route getCurrent()        { return current; }
    boolean canGoBack()       { return !backStack.isEmpty(); }
    boolean canGoForward()    { return !forwardStack.isEmpty(); }

    void clear() {
        backStack.clear();
        forwardStack.clear();
        current = null;
    }

public int backStackSize() {
    return backStack.size();
}

public int forwardStackSize() {
    return forwardStack.size();
}

public List<Route> backStackSnapshot() {
    return Collections.unmodifiableList(backStack.stream().toList());
}
Optional<Route> peekBack() {
    return backStack.isEmpty()
            ? Optional.empty()
            : Optional.of(backStack.peek());
}

Optional<Route> peekForward() {
    return forwardStack.isEmpty()
            ? Optional.empty()
            : Optional.of(forwardStack.peek());
}
}