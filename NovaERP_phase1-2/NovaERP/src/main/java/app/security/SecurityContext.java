package app.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * SecurityContext
 *
 * Holds the currently authenticated user for the duration of a session.
 * Implemented as a thread-local singleton to support future multi-threaded
 * background tasks without shared mutable state.
 *
 * Milestone 1.1: This is a stub.
 * No authentication is implemented yet — the context simply tracks
 * whether a principal has been set.
 *
 * Future: populated by the AuthService after successful login.
 */
public final class SecurityContext {

    private static final Logger log = LoggerFactory.getLogger(SecurityContext.class);

    /**
     * Lightweight representation of the current user.
     * Will be expanded when the auth module is built.
     */
    public record Principal(Long userId, String username, Role role) {
        public boolean hasRole(Role required) {
            return role.hasAtLeast(required);
        }
    }

    private static final ThreadLocal<Principal> currentPrincipal = new ThreadLocal<>();

    private SecurityContext() {}

    /**
     * Sets the current principal (called after successful login).
     */
    public static void setPrincipal(Principal principal) {
        currentPrincipal.set(principal);
        log.debug("SecurityContext: principal set for user '{}'", principal.username());
    }

    /**
     * Returns the current principal, if authenticated.
     */
    public static Optional<Principal> getCurrentPrincipal() {
        return Optional.ofNullable(currentPrincipal.get());
    }

    /**
     * Returns the current principal or throws if not authenticated.
     */
    public static Principal requirePrincipal() {
        Principal p = currentPrincipal.get();
        if (p == null) {
            throw new SecurityException("No authenticated user in SecurityContext.");
        }
        return p;
    }

    /**
     * Returns true if a user is currently authenticated.
     */
    public static boolean isAuthenticated() {
        return currentPrincipal.get() != null;
    }

    /**
     * Clears the current principal (called on logout or session end).
     */
    public static void clear() {
        currentPrincipal.remove();
        log.debug("SecurityContext: principal cleared.");
    }
}
