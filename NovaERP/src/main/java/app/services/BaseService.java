package app.services;

import app.models.BaseEntity;

import java.util.List;
import java.util.Optional;

/**
 * BaseService
 *
 * Generic service contract for all business services in NovaERP.
 * Services sit between controllers and repositories, enforcing
 * business rules and transaction boundaries.
 *
 * Type parameters:
 *   T  — entity type
 *   ID — primary key type
 *
 * Responsibility: define the business operation contract.
 * Controllers depend on this interface, never on concrete services.
 */
public interface BaseService<T extends BaseEntity, ID> {

    T create(T entity);

    T update(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);

    boolean existsById(ID id);

    long count();
}
