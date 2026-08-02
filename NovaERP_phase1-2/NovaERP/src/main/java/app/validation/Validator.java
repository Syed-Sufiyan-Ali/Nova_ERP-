package app.validation;

/**
 * Validator
 *
 * Contract for all domain validators.
 * Validators are stateless and reusable.
 *
 * Usage:
 *   {@code ValidationResult result = productValidator.validate(product);
 *   if (result.hasErrors()) throw new ValidationException(result.getErrors());}
 *
 * @param <T> the type to validate
 */
public interface Validator<T> {

    /**
     * Validates the given object.
     *
     * @param target the object to validate; must not be null
     * @return a {@link ValidationResult} — never null
     */
    ValidationResult validate(T target);
}
