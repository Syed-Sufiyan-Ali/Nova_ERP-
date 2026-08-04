package app.navigation;

import app.navigation.NavigationEvent.NavigationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * NavigationService
 *
 * Single authority for all navigation state in NovaERP.
 *
 * <h3>Responsibilities</h3>
 * <ul>
 *   <li>Maintain the current {@link Route}.</li>
 *   <li>Own the {@link NavigationHistory} (back/forward stacks).</li>
 *   <li>Fire {@link NavigationListener} callbacks before and after each
 *       transition.</li>
 *   <li>Delegate actual scene loading to {@link SceneManager}.</li>
 * </ul>
 *
 * <h3>What this class does NOT do</h3>
 * <ul>
 *   <li>Load FXML — that is {@link SceneManager}'s job.</li>
 *   <li>Manipulate the {@link javafx.stage.Stage} directly.</li>
 *   <li>Apply CSS.</li>
 * </ul>
 *
 * <h3>Lifecycle</h3>
 * <pre>{@code
 * // During AppBootstrap, after SceneManager is initialized:
 * NavigationService.initialize();
 *
 * // Navigate:
 * NavigationService.getInstance().navigateTo(Route.INVENTORY);
 *
 * // Go back:
 * NavigationService.getInstance().back();
 * }</pre>
 *
 * <h3>Listener registration</h3>
 * <pre>{@code
 * NavigationService nav = NavigationService.getInstance();
 * nav.addListener(myListener);
 * // later:
 * nav.removeListener(myListener);
 * }</pre>
 *
 * <p>This class is a singleton. All public methods must be called from
 * the JavaFX Application Thread.</p>
 */
public final class NavigationService {

    private static final Logger log = LoggerFactory.getLogger(NavigationService.class);

    private static volatile NavigationService instance;

    /** Owns back/forward stacks. */
    private final NavigationHistory history = new NavigationHistory();

    /**
     * CopyOnWriteArrayList makes add/remove safe even if a listener
     * registers or deregisters itself inside a callback.
     */
    private final List<NavigationListener> listeners = new CopyOnWriteArrayList<>();

    private NavigationService() {}

    // ── Singleton lifecycle ───────────────────────────────────────────

    /**
     * Initializes the singleton.
     *
     * <p>Must be called once during {@link app.views.AppBootstrap},
     * after {@link SceneManager#initialize(javafx.stage.Stage)}.</p>
     *
     * @throws IllegalStateException if called more than once
     */
    public static void initialize() {
        if (instance != null) {
            throw new IllegalStateException("NavigationService is already initialized.");
        }
        synchronized (NavigationService.class) {
            if (instance == null) {
                instance = new NavigationService();
                log.info("NavigationService initialized.");
            }
        }
    }

    /**
     * Returns the singleton instance.
     *
     * @return the {@code NavigationService}
     * @throws IllegalStateException if {@link #initialize()} has not been called
     */
    public static NavigationService getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "NavigationService is not initialized. Call NavigationService.initialize() first.");
        }
        return instance;
    }

    /**
     * Resets the singleton — for unit testing only.
     * Must not be called in production code.
     */
    static void reset() {
        instance = null;
    }

    // ── Navigation ────────────────────────────────────────────────────

    /**
     * Navigates to {@code target} as a direct user-initiated action.
     *
     * <p>If {@code target} is the same as the current route the call is
     * silently ignored — no listeners are fired and no scene is reloaded.</p>
     *
     * <p>Shell routes ({@link Route#isShell()} == {@code true}) are passed
     * directly to {@link SceneManager} without being recorded in history.</p>
     *
     * @param target the route to navigate to; must not be {@code null}
     * @throws NullPointerException  if {@code target} is {@code null}
     * @throws NavigationException   if a {@link NavigationListener#beforeNavigation}
     *                               callback throws
     */
    public void navigateTo(Route target) {
        Objects.requireNonNull(target, "target route must not be null");
        doNavigate(target, NavigationSource.DIRECT);
    }

    /**
     * Navigates backward one step in history.
     *
     * <p>Does nothing (no listeners fired) if there is no back-history.</p>
     */
    public void back() {
        if (!history.canGoBack()) {
            log.debug("back() called but back-stack is empty.");
            return;
        }
        Route from = history.getCurrent();
        Optional<Route> target = history.back();   // mutates stack
        target.ifPresent(to -> {
            NavigationEvent event = new NavigationEvent(from, to, java.time.Instant.now(), NavigationSource.BACK);
            fireBeforeNavigation(event);
            try {
                SceneManager.getInstance().loadScene(to);
            } catch (Exception ex) {
                // Rollback: undo the history mutation so state stays consistent
                history.forward();
                throw new NavigationException("Back-navigation failed for route " + to, ex);
            }
            fireAfterNavigation(event);
            log.info("Navigated back → {}", to);
        });
    }

    /**
     * Navigates forward one step in history.
     *
     * <p>Does nothing (no listeners fired) if there is no forward-history.</p>
     */
    public void forward() {
        if (!history.canGoForward()) {
            log.debug("forward() called but forward-stack is empty.");
            return;
        }
        Route from = history.getCurrent();
        Optional<Route> target = history.forward();  // mutates stack
        target.ifPresent(to -> {
            NavigationEvent event = new NavigationEvent(from, to, java.time.Instant.now(), NavigationSource.FORWARD);
            fireBeforeNavigation(event);
            try {
                SceneManager.getInstance().loadScene(to);
            } catch (Exception ex) {
                // Rollback: undo the history mutation so state stays consistent
                history.back();
                throw new NavigationException("Forward-navigation failed for route " + to, ex);
            }
            fireAfterNavigation(event);
            log.info("Navigated forward → {}", to);
        });
    }

    // ── State queries ─────────────────────────────────────────────────

    /**
     * Returns the currently active route.
     *
     * @return current route, or {@code null} before the first navigation
     */
    public Route getCurrentRoute() {
        return history.getCurrent();
    }

    /**
     * Returns {@code true} if backward navigation is possible.
     *
     * @return {@code true} when the back-stack is non-empty
     */
    public boolean canGoBack() {
        return history.canGoBack();
    }

    /**
     * Returns {@code true} if forward navigation is possible.
     *
     * @return {@code true} when the forward-stack is non-empty
     */
    public boolean canGoForward() {
        return history.canGoForward();
    }

    /**
     * Returns a snapshot of the back-stack for diagnostic purposes.
     *
     * @return unmodifiable list of back-stack routes, most recent first
     */
    public List<Route> getBackStack() {
        return history.backStackSnapshot();
    }

    /**
     * Resets all history state without navigating.
     * Useful when the user logs out and the history should be wiped.
     */
    public void clearHistory() {
        history.clear();
        log.info("Navigation history cleared.");
    }

    // ── Listener management ───────────────────────────────────────────

    /**
     * Registers a {@link NavigationListener} to receive navigation callbacks.
     *
     * <p>Adding the same listener instance twice has no effect — duplicates
     * are silently ignored.</p>
     *
     * @param listener the listener to register; must not be {@code null}
     */
    public void addListener(NavigationListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            log.debug("NavigationListener registered: {}", listener.getClass().getSimpleName());
        }
    }

    /**
     * Deregisters a previously registered {@link NavigationListener}.
     *
     * <p>If the listener was not registered this method does nothing.</p>
     *
     * @param listener the listener to remove; must not be {@code null}
     */
    public void removeListener(NavigationListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        boolean removed = listeners.remove(listener);
        if (removed) {
            log.debug("NavigationListener removed: {}", listener.getClass().getSimpleName());
        }
    }

    /**
     * Returns the number of currently registered listeners.
     * Intended for testing and diagnostics.
     *
     * @return listener count; never negative
     */
    public int listenerCount() {
        return listeners.size();
    }

    // ── Private helpers ───────────────────────────────────────────────

    /**
     * Core navigation logic shared by {@link #navigateTo} and future
     * programmatic-redirect paths.
     *
     * @param target the destination route
     * @param source what triggered this navigation
     */
    private void doNavigate(Route target, NavigationSource source) {
        Route current = history.getCurrent();

        // Suppress no-op navigations for non-shell routes
        if (!target.isShell() && target.equals(current)) {
            log.debug("Suppressed no-op navigation to: {}", target);
            return;
        }

        NavigationEvent event = new NavigationEvent(current, target, java.time.Instant.now(), source);
        log.info("Navigating: {} → {}  (source={})", current, target, source);

        fireBeforeNavigation(event);

        // Record in history only for non-shell routes
        if (!target.isShell()) {
            history.push(target);
        }

        SceneManager.getInstance().loadScene(target);

        fireAfterNavigation(event);
    }

    /**
     * Notifies all listeners that a navigation is about to begin.
     * If any listener throws, the exception is wrapped in a
     * {@link NavigationException} and the navigation is cancelled.
     *
     * @param event the pending navigation event
     * @throws NavigationException if a listener vetoes the navigation
     */
    private void fireBeforeNavigation(NavigationEvent event) {
        for (NavigationListener listener : listeners) {
            try {
                listener.beforeNavigation(event);
            } catch (Exception ex) {
                throw new NavigationException(
                        "Navigation cancelled by listener " +
                        listener.getClass().getSimpleName() + ": " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * Notifies all listeners that a navigation has completed.
     * Exceptions thrown by listeners are logged but do not propagate —
     * the navigation has already succeeded at this point.
     *
     * @param event the completed navigation event
     */
    private void fireAfterNavigation(NavigationEvent event) {
        for (NavigationListener listener : listeners) {
            try {
                listener.afterNavigation(event);
            } catch (Exception ex) {
                log.error("NavigationListener.afterNavigation threw from {}: {}",
                        listener.getClass().getSimpleName(), ex.getMessage(), ex);
            }
        }
    }


    // ── Inner exception type ──────────────────────────────────────────

    /**
     * NavigationException
     *
     * Thrown when a {@link NavigationListener} vetoes a navigation in its
     * {@link NavigationListener#beforeNavigation} callback, or when the
     * scene fails to load.
     */
    public static final class NavigationException extends app.exceptions.AppException {

        /**
         * Constructs a {@code NavigationException} with a detail message and cause.
         *
         * @param message human-readable description
         * @param cause   the underlying exception
         */
        public NavigationException(String message, Throwable cause) {
            super("NAV_ERROR", message, cause);
        }

        /**
         * Constructs a {@code NavigationException} with a detail message only.
         *
         * @param message human-readable description
         */
        public NavigationException(String message) {
            super("NAV_ERROR", message);
        }
    }
}
