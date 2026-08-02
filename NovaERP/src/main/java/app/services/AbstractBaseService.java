package app.services;

import app.exceptions.ValidationException;
import app.models.BaseEntity;
import app.repositories.BaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * AbstractBaseService
 *
 * Abstract base for all service implementations.
 * Wires a {@link BaseRepository}, adds pre/post hooks for validation,
 * and provides structured logging for every operation.
 *
 * Subclasses override {@code validateForCreate} and {@code validateForUpdate}
 * to enforce domain rules without duplicating the plumbing.
 *
 * Type parameters:
 *   T  — entity type
 *   ID — primary key type
 */
public abstract class AbstractBaseService<T extends BaseEntity, ID>
        implements BaseService<T, ID> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final BaseRepository<T, ID> repository;

    protected AbstractBaseService(BaseRepository<T, ID> repository) {
        this.repository = repository;
    }

    // ── BaseService implementation ────────────────────────────────────

    @Override
    public T create(T entity) {
        validateForCreate(entity);
        T saved = repository.save(entity);
        log.info("Created {}: id={}", entity.getClass().getSimpleName(), saved.getId());
        return saved;
    }

    @Override
    public T update(T entity) {
        validateForUpdate(entity);
        T updated = repository.update(entity);
        log.info("Updated {}: id={}", entity.getClass().getSimpleName(), updated.getId());
        return updated;
    }

    @Override
    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public void deleteById(ID id) {
        repository.deleteById(id);
        log.info("Deleted entity with id={}", id);
    }

    @Override
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }

    @Override
    public long count() {
        return repository.count();
    }

    // ── Validation hooks (override in subclasses) ─────────────────────

    /**
     * Override to validate an entity before it is created.
     * Throw {@link ValidationException} to reject the operation.
     *
     * @param entity the entity about to be persisted
     */
    protected void validateForCreate(T entity) {
        // Default: no validation — subclasses add domain rules
    }

    /**
     * Override to validate an entity before it is updated.
     * Throw {@link ValidationException} to reject the operation.
     *
     * @param entity the entity about to be updated
     */
    protected void validateForUpdate(T entity) {
        if (!entity.isPersisted()) {
            throw new ValidationException(
                    "Cannot update an entity that has not been persisted (id is null).");
        }
    }

    // ── Protected repository access for subclasses ────────────────────

    protected BaseRepository<T, ID> getRepository() {
        return repository;
    }
}
