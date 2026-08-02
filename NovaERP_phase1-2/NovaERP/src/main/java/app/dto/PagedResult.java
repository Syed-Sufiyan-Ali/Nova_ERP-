package app.dto;

import java.util.Collections;
import java.util.List;

/**
 * PagedResult
 *
 * Generic paginated result wrapper for list queries.
 * Used by service methods that return a subset of records.
 *
 * @param <T> the type of items in the page
 */
public final class PagedResult<T> {

    private final List<T> items;
    private final int page;          // 0-based page index
    private final int pageSize;
    private final long totalItems;

    private PagedResult(List<T> items, int page, int pageSize, long totalItems) {
        this.items      = Collections.unmodifiableList(items);
        this.page       = page;
        this.pageSize   = pageSize;
        this.totalItems = totalItems;
    }

    // ── Static factory ────────────────────────────────────────────────

    public static <T> PagedResult<T> of(List<T> items, int page, int pageSize, long totalItems) {
        return new PagedResult<>(items, page, pageSize, totalItems);
    }

    public static <T> PagedResult<T> empty(int pageSize) {
        return new PagedResult<>(List.of(), 0, pageSize, 0);
    }

    // ── Accessors ─────────────────────────────────────────────────────

    public List<T> getItems()      { return items; }
    public int getPage()           { return page; }
    public int getPageSize()       { return pageSize; }
    public long getTotalItems()    { return totalItems; }

    public int getTotalPages() {
        if (pageSize == 0) return 0;
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    public boolean hasNextPage()   { return page < getTotalPages() - 1; }
    public boolean hasPreviousPage(){ return page > 0; }
    public boolean isEmpty()       { return items.isEmpty(); }

    @Override
    public String toString() {
        return String.format("PagedResult{page=%d/%d, items=%d, total=%d}",
                page + 1, getTotalPages(), items.size(), totalItems);
    }
}
