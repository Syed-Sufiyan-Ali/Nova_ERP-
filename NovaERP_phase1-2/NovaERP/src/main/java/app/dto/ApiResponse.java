package app.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ApiResponse
 *
 * Generic result wrapper returned by service methods to controllers.
 * Ensures controllers always have a structured, predictable response
 * regardless of whether the operation succeeded or failed.
 *
 * Usage:
 *   {@code return ApiResponse.success(savedProduct);}
 *   {@code return ApiResponse.failure("SKU already exists");}
 *
 * @param <T> the payload type on success
 */
public final class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String message;
    private final List<String> errors;
    private final LocalDateTime timestamp;

    private ApiResponse(boolean success, T data, String message, List<String> errors) {
        this.success   = success;
        this.data      = data;
        this.message   = message;
        this.errors    = errors != null ? List.copyOf(errors) : List.of();
        this.timestamp = LocalDateTime.now();
    }

    // ── Static factory methods ────────────────────────────────────────

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, null);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message, null);
    }

    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(false, null, message, List.of(message));
    }

    public static <T> ApiResponse<T> failure(List<String> errors) {
        String joined = String.join("; ", errors);
        return new ApiResponse<>(false, null, joined, errors);
    }

    public static <T> ApiResponse<T> empty() {
        return new ApiResponse<>(true, null, null, null);
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public boolean isSuccess()     { return success; }
    public boolean isFailure()     { return !success; }
    public T getData()             { return data; }
    public String getMessage()     { return message; }
    public List<String> getErrors(){ return errors; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("ApiResponse{success=%b, message='%s', timestamp=%s}",
                success, message, timestamp);
    }
}
