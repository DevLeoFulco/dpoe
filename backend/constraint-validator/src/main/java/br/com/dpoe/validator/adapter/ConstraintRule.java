package br.com.dpoe.validator.adapter;

import br.com.dpoe.common.OptimizationMode;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.domain.RequirementViolation;
import java.util.Optional;

@FunctionalInterface
public interface ConstraintRule {
    Optional<RequirementViolation> check(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    );
}
