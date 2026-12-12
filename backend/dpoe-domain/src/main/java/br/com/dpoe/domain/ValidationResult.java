package br.com.dpoe.domain;

import java.util.List;
import java.util.Objects;

public record ValidationResult(
        boolean valid,
        List<RequirementViolation> violations
) {
    public ValidationResult {
        Objects.requireNonNull(violations, "Violations list must not be null");
        violations = List.copyOf(violations);
    }

    public static ValidationResult approved() {
        return new ValidationResult(true, List.of());
    }

    public static ValidationResult rejected(List<RequirementViolation> violations) {
        if (violations == null || violations.isEmpty()) {
            throw new IllegalArgumentException("Rejected result must contain at least one violation");
        }
        return new ValidationResult(false, violations);
    }
}
