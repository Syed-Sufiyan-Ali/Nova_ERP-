package app.security;

/**
 * Role
 *
 * Enumerates all user roles in NovaERP.
 * Used by {@link SecurityContext} to enforce access control.
 *
 * Roles are ordered from least to most privileged.
 * Future: map to database roles table when auth module is built.
 */
public enum Role {

    /**
     * Read-only access to reports and dashboards.
     */
    VIEWER("Viewer"),

    /**
     * Standard operator — can create and edit records but not delete.
     */
    OPERATOR("Operator"),

    /**
     * Manager — full CRUD plus access to financial reports.
     */
    MANAGER("Manager"),

    /**
     * System administrator — full access including user management and config.
     */
    ADMIN("Administrator"),

    /**
     * Super-admin — unrestricted access; intended for system owner only.
     */
    SUPER_ADMIN("Super Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns true if this role has at least the same privilege level as {@code required}.
     */
    public boolean hasAtLeast(Role required) {
        return this.ordinal() >= required.ordinal();
    }
}
