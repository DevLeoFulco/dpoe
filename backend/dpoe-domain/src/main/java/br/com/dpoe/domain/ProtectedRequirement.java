package br.com.dpoe.domain;

import br.com.dpoe.common.RequirementType;

import java.util.Objects;

public record ProtectedRequirement(
        RequirementType type,
        String rawValue,
        int startIndex,
        int endIndex
) {
    public ProtectedRequirement {
        Objects.requireNonNull(type, "Requirement type must not be null");
        Objects.requireNonNull(rawValue, "Raw value must not be null");
        if (rawValue.isBlank()) {
            throw new IllegalArgumentException("Raw value must not be blank");
        }
        if (startIndex < 0 || endIndex < startIndex) {
            throw new IllegalArgumentException("Invalid character span");
        }
    }
}
