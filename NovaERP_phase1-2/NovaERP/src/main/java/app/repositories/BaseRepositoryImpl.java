package app.repositories;

import app.database.ConnectionManager;
import app.exceptions.DatabaseException;
import app.models.BaseEntity;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * BaseRepositoryImpl
 *
 * Abstract Hibernate implementation of {@link BaseRepository}.
 * All concrete repositories extend this class — they get CRUD
 * for free and add only their own query methods.
 *
 * Uses {@link ConnectionManager} for all session/transaction handling.
 * No repository ever opens a session directly.
 *
 * Type parameters:
 *   T  — entity type
 *   ID — primary key type
 *
 * Usage:
 *   {@code public class ProductRepository extends BaseRepositoryImpl<Product, Long> {
 *       public ProductRepository() { super(Product.class); }
 *   }}
 */
public abstract class BaseRepositoryImpl<T extends BaseEntity, ID>
        implements BaseRepository<T, ID> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final Class<T> entityClass;

    protected BaseRepositoryImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    // ── BaseRepository implementation ─────────────────────────────────

    @Override
    public T save(T entity) {
        return ConnectionManager.inTransactionWithResult(session -> {
            session.persist(entity);
            log.debug("Saved new {}: id={}", entityClass.getSimpleName(), entity.getId());
            return entity;
        });
    }

    @Override
    public T update(T entity) {
        return ConnectionManager.inTransactionWithResult(session -> {
            T merged = session.merge(entity);
            log.debug("Updated {}: id={}", entityClass.getSimpleName(), entity.getId());
            return merged;
        });
    }

    @Override
    public Optional<T> findById(ID id) {
        return ConnectionManager.inSession(session -> {
            T entity = session.find(entityClass, id);
            return Optional.ofNullable(entity);
        });
    }

    @Override
    public List<T> findAll() {
        return ConnectionManager.inSession(session -> {
            String hql = "FROM " + entityClass.getSimpleName();
            return session.createQuery(hql, entityClass).getResultList();
        });
    }

    @Override
    public void deleteById(ID id) {
        ConnectionManager.inTransaction(session -> {
            T entity = session.find(entityClass, id);
            if (entity == null) {
                throw new DatabaseException(
                        entityClass.getSimpleName() + " with id=" + id + " not found for deletion.");
            }
            session.remove(entity);
            log.debug("Deleted {}: id={}", entityClass.getSimpleName(), id);
        });
    }

    @Override
    public boolean existsById(ID id) {
        return ConnectionManager.inSession(session -> {
            String hql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e WHERE e.id = :id";
            Long count = session.createQuery(hql, Long.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return count != null && count > 0;
        });
    }

    @Override
    public long count() {
        return ConnectionManager.inSession(session -> {
            String hql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
            Long result = session.createQuery(hql, Long.class).uniqueResult();
            return result != null ? result : 0L;
        });
    }

    // ── Protected helpers for subclasses ──────────────────────────────

    /**
     * Provides the entity class to subclasses for building custom HQL queries.
     */
    protected Class<T> getEntityClass() {
        return entityClass;
    }

    /**
     * Convenience: open a read-only session for custom queries in subclasses.
     */
    protected <R> R query(java.util.function.Function<Session, R> action) {
        return ConnectionManager.inSession(action);
    }

    /**
     * Convenience: open a transactional session for custom write operations.
     */
    protected <R> R transact(java.util.function.Function<Session, R> action) {
        return ConnectionManager.inTransactionWithResult(action);
    }
}
