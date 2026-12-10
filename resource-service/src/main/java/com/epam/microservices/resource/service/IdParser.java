package com.epam.microservices.resource.service;

import java.util.Arrays;
import java.util.List;

final class IdParser {

    private static final int MAX_CSV_LENGTH = 200;

    private IdParser() {
    }

    static int parseId(String value) {
        return parse(value, "Invalid value '%s' for ID. Must be a positive integer");
    }

    static List<Integer> parseCsv(String csv) {
        if (csv.length() > MAX_CSV_LENGTH) {
            throw new IllegalArgumentException(
                    "CSV string is too long: received %d characters, maximum allowed is %d"
                            .formatted(csv.length(), MAX_CSV_LENGTH)
            );
        }

        return Arrays.stream(csv.split(",", -1))
                .map(value -> parse(value, "Invalid ID format: '%s'. Only positive integers are allowed"))
                .toList();
    }

    private static int parse(String value, String errorTemplate) {
        if (value.matches("\\d+")) {
            try {
                int id = Integer.parseInt(value);
                if (id > 0) {
                    return id;
                }
            } catch (NumberFormatException ignored) {
                // out of int range, reported below
            }
        }
        throw new IllegalArgumentException(errorTemplate.formatted(value));
    }
}
