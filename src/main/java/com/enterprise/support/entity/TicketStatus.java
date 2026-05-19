package com.enterprise.support.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;

public enum TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    @JsonCreator
    public static TicketStatus fromValue(String value) {
        if (value == null) {
            return null;
        }

        return Arrays.stream(values())
                .filter(status -> status.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid ticket status: " + value + ". Valid values are: " + validValues()
                ));
    }

    public static String validValues() {
        return String.join(", ", Arrays.stream(values()).map(Enum::name).toList());
    }
}
