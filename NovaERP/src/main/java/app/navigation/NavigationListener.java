package app.navigation;

/**
 * NavigationListener
 *
 * Observer interface for components that need to react to navigation
 * transitions managed by {@link NavigationService}.
 *
 * <p>Register via {@link NavigationService#addListener(NavigationListener)}.
 * Deregister via {@link NavigationService#removeListener(NavigationListener)}
 * when the component is destroyed to avoid memory leaks.</p>
 *
 * <h3>Callback contract</h3>
 * <ol>
 *   <li>{@link #beforeNavigation} is called <em>before</em> the new screen
 *       is loaded. Returning normally allows the navigation to proceed.
 *       Throwing an unchecked exception cancels the navigation and the
 *       exception is propagated to the caller of
 *       {@link NavigationService#navigateTo}.</li>
 *   <li>{@link #afterNavigation} is called <em>after</em> the new screen
 *       has been loaded and made visible.</li>
 * </ol>
 *
 * <h3>Threading</h3>
 * Both callbacks are invoked on the JavaFX Application Thread.
 * Do not perform long-running work inside them.
 *
 * <h3>Typical uses</h3>
 * <ul>
 *   <li>Update the active sidebar nav item when the route changes.</li>
 *   <li>Update the breadcrumb / page-title label in the header.</li>
 *   <li>Log navigation analytics.</li>
 *   <li>Guard navigation with unsaved-changes prompts.</li>
 * </ul>
 */
public interface NavigationListener {

    /**
     * Called immediately before a navigation transition begins.
     *
     * <p>The current screen is still visible when this method runs.
     * Implementations may show confirmation dialogs or save state here.</p>
     *
     * <p>Throwing any unchecked exception from this method cancels the
     * navigation transition. The exception is propagated to the
     * {@link NavigationService#navigateTo} caller.</p>
     *
     * @param event the navigation event describing the pending transition;
     *              {@link NavigationEvent#fromRoute()} is the currently active
     *              route (may be {@code null} on first navigation),
     *              {@link NavigationEvent#toRoute()} is the intended target
     */
    void beforeNavigation(NavigationEvent event);

    /**
     * Called after a navigation transition has completed successfully.
     *
     * <p>The new screen is visible and its controller's
     * {@link app.controllers.BaseController#onLoad()} has already been
     * invoked when this method runs.</p>
     *
     * @param event the navigation event describing the completed transition;
     *              {@link NavigationEvent#fromRoute()} is the route that was
     *              active before, {@link NavigationEvent#toRoute()} is the
     *              now-active route
     */
    void afterNavigation(NavigationEvent event);
}
