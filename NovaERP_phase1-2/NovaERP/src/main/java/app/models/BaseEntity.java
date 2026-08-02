package app.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * BaseEntity
 *
 * JPA mapped superclass inherited by every domain entity in NovaERP.
 *
 * Provides:
 *   - Auto-generated surrogate primary key (IDENTITY strategy)
 *   - createdAt / updatedAt audit timestamps (managed by JPA lifecycle hooks)
 *   - Optimistic locking via @Version to prevent lost updates
 *
 * Responsibility: common persistence infrastructure for all entities.
 * No business logic here.
 *
 * Usage:
 *   {@code @Entity @Table(name = "products") public class Product extends BaseEntity { ... }}
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Optimistic locking version.
     * Hibernate increments this automatically on each UPDATE.
     * If two transactions read the same version and both try to update,
     * the second one throws OptimisticLockException.
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // ── JPA Lifecycle ─────────────────────────────────────────────────

    @PrePersist
    protected void onPrePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onPreUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    /**
     * An entity is considered "persisted" (saved to DB) if its id is non-null.
     */
    public boolean isPersisted() {
        return id != null;
    }

    // ── equals / hashCode ─────────────────────────────────────────────
    // Based on id only — consistent with JPA entity identity semantics.
    // Entities with null id (not yet saved) are only equal to themselves.

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        if (this.id == null) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return String.format("%s{id=%d, version=%d}",
                getClass().getSimpleName(), id, version);
    }
}
