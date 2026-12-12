package br.com.dpoe.validator.adapter;

import br.com.dpoe.common.OptimizationMode;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.domain.ValidationResult;
import java.util.List;

public interface ConstraintValidator {
    ValidationResult validate(
            String originalPrompt,
            String candidatePrompt,
            List<ProtectedRequirement> requirements,
            OptimizationMode mode
    );
}
