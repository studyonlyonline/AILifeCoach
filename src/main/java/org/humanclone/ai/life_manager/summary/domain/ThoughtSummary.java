package org.humanclone.ai.life_manager.summary.domain;

import java.util.List;
import java.util.Objects;

/**
 * Domain object representing the structured summary output.
 * Immutable — the categories list is stored as an unmodifiable copy.
 * No framework-specific annotations or imports (pure domain object).
 */
public final class ThoughtSummary {

    private final List<CategoryGroup> categories;
    private final String message; // nullable

    public ThoughtSummary(List<CategoryGroup> categories, String message) {
        this.categories = List.copyOf(categories);
        this.message = message;
    }

    public List<CategoryGroup> getCategories() {
        return categories;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ThoughtSummary that)) return false;
        return Objects.equals(categories, that.categories) && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categories, message);
    }

    @Override
    public String toString() {
        return "ThoughtSummary{categories=" + categories + ", message=" + message + "}";
    }
}
