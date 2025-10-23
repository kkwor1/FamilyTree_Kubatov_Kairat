import java.util.Objects;

final class Validation {
    private Validation() {}

    static void notBlank(String s, String field) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(field + " must be non-blank");
        }
    }

    static void yearPlausible(int year, String field) {
        if (year < -3000 || year > 9999) { // simple sanity window
            throw new IllegalArgumentException(field + " is not a plausible year: " + year);
        }
    }

    static void birthDeathOrder(int birthYear, Integer deathYear) {
        if (deathYear != null && deathYear < birthYear) {
            throw new IllegalArgumentException("deathYear < birthYear");
        }
    }
}
