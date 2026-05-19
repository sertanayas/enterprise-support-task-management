package com.enterprise.support.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;

public enum TicketPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT;

    @JsonCreator
    public static TicketPriority fromValue(String value) {
        if (value == null) {
            return null;
        }

        return Arrays.stream(values())
                .filter(priority -> priority.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid ticket priority: " + value + ". Valid values are: " + validValues()
                ));
    }

    public static String validValues() {
        return String.join(", ", Arrays.stream(values()).map(Enum::name).toList());
    }
}
