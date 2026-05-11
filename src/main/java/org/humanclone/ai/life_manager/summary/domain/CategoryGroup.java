package org.humanclone.ai.life_manager.summary.domain;

import java.util.List;
import java.util.Objects;

/**
 * Domain object representing a single category within a thought summary.
 * Immutable — the points list is stored as an unmodifiable copy.
 * No framework-specific annotations or imports (pure domain object).
 */
public final class CategoryGroup {

    private final String category;
    private final List<String> points;

    public CategoryGroup(String category, List<String> points) {
        this.category = category;
        this.points = List.copyOf(points);
    }

    public String getCategory() {
        return category;
    }

    public List<String> getPoints() {
        return points;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoryGroup that)) return false;
        return Objects.equals(category, that.category) && Objects.equals(points, that.points);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, points);
    }

    @Override
    public String toString() {
        return "CategoryGroup{category=" + category + ", points=" + points + "}";
    }
}
