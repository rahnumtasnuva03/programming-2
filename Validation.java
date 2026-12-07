package org.campuslibrary.domain;

import java.util.Locale;

public final class Validation {
    private Validation() {}

    public static String text(String value, String field) {
        if (value == null || value.isBlank() || value.chars().anyMatch(Character::isISOControl)) {
            throw new LibraryException(field + " must be nonblank and contain no control characters.");
        }
        return value.strip();
    }

    public static String id(String value) {
        String id = text(value, "ID").toUpperCase(Locale.ROOT);
        if (!id.matches("[A-Z0-9-]{1,30}")) {
            throw new LibraryException("ID must contain 1-30 letters, numbers or hyphens.");
        }
        return id;
    }
}
