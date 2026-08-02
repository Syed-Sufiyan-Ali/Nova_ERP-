package app.repositories;

import app.models.BaseEntity;

import java.util.List;
import java.util.Optional;

/**
 * BaseRepository
 *
 * Generic CRUD contract implemented by every repository in NovaERP.
 *
 * Type parameters:
 *   T  — the entity type (must extend BaseEntity)
 *   ID — the primary key type (Long for all current entities)
 *
 * Responsibility: define the persistence contract without leaking
 * Hibernate or SQL into callers. Services depend on this interface,
 * never on the concrete implementation.
 */
public interface BaseRepository<T extends BaseEntity, ID> {

    /**
     * Persists a new entity.
     *
     * @param entity the entity to save; must not be null, must not have an id
     * @return the saved entity with its generated id populated
     */
    T save(T entity);

    /**
     * Updates an existing entity.
     *
     * @param entity the entity to update; must have a non-null id
     * @return the merged (updated) entity
     */
    T update(T entity);

    /**
     * Finds an entity by its primary key.
     *
     * @param id the primary key
     * @return an Optional containing the entity, or empty if not found
     */
    Optional<T> findById(ID id);

    /**
     * Returns all entities of this type.
     * Use with caution on large tables — prefer paginated queries in services.
     *
     * @return unmodifiable list; empty if no records exist
     */
    List<T> findAll();

    /**
     * Deletes an entity by its primary key.
     *
     * @param id the primary key of the entity to delete
     */
    void deleteById(ID id);

    /**
     * Checks whether an entity with the given id exists.
     *
     * @param id the primary key to check
     * @return true if an entity with this id exists in the database
     */
    boolean existsById(ID id);

    /**
     * Returns the total number of entities.
     *
     * @return count of records
     */
    long count();
}
