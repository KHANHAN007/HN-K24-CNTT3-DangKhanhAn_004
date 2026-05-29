package com.hnk24cntt3dangkhanhan_004.entity;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public enum Genre {
    ACTION("Hành động"),
    COMEDY("hài hước"),
    HORROR("kinh dị"),
    SCIENCE_FICTION("khoa học viễn tưởng"),;

    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public static Optional<Genre> from(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String normalizedValue = normalize(value);
        return Arrays.stream(values())
                .filter(genre -> normalize(genre.name()).equals(normalizedValue)
                        || normalize(genre.displayName).equals(normalizedValue)
                        || isScienceFictionAlias(genre, normalizedValue))
                .findFirst();
    }

    public static String allowedValues() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }

    private static boolean isScienceFictionAlias(Genre genre, String normalizedValue) {
        return genre == SCIENCE_FICTION && "sci fi".equals(normalizedValue);
    }

    private static String normalize(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized)
                .replaceAll("")
                .trim()
                .toLowerCase(Locale.ROOT)
                .replace('_', ' ')
                .replace('-', ' ')
                .replaceAll("\\s+", " ");
    }
}
