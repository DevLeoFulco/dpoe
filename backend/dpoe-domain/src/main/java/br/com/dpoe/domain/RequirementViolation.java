package br.com.dpoe.domain;

import br.com.dpoe.common.ViolationReason;

import java.util.Objects;

public record RequirementViolation(
        ProtectedRequirement requirement,
        ViolationReason reason,
        String details
) {
    public RequirementViolation {
        Objects.requireNonNull(requirement, "Requirement must not be null");
        Objects.requireNonNull(reason, "Violation reason must not be null");
        Objects.requireNonNull(details, "Details must not be null");
    }
}
