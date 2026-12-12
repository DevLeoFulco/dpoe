package br.com.dpoe.validator.usecase;

import br.com.dpoe.common.OptimizationMode;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.domain.ValidationResult;
import br.com.dpoe.validator.adapter.ConstraintValidator;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DefaultConstraintValidator implements ConstraintValidator {

    private final Map<OptimizationMode, ConstraintValidator> validatorsByMode;

    public DefaultConstraintValidator() {
        this(new ConservativeConstraintValidator());
    }

    public DefaultConstraintValidator(ConstraintValidator conservativeValidator) {
        Objects.requireNonNull(conservativeValidator, "Conservative validator must not be null");
        Map<OptimizationMode, ConstraintValidator> map = new EnumMap<>(OptimizationMode.class);
        map.put(OptimizationMode.CONSERVATIVE, conservativeValidator);
        this.validatorsByMode = Map.copyOf(map);
    }

    public DefaultConstraintValidator(Map<OptimizationMode, ConstraintValidator> validatorsByMode) {
        Objects.requireNonNull(validatorsByMode, "Validators map must not be null");
        if (validatorsByMode.isEmpty()) {
            throw new IllegalArgumentException("Validators map must not be empty");
        }
        this.validatorsByMode = Map.copyOf(new EnumMap<>(validatorsByMode));
    }

    @Override
    public ValidationResult validate(
            String originalPrompt,
            String candidatePrompt,
            List<ProtectedRequirement> requirements,
            OptimizationMode mode
    ) {
        Objects.requireNonNull(mode, "Optimization mode must not be null");
        ConstraintValidator delegate = validatorsByMode.get(mode);
        if (delegate == null) {
            throw new UnsupportedOperationException(
                    "No constraint validator configured for mode: " + mode
            );
        }
        return delegate.validate(originalPrompt, candidatePrompt, requirements, mode);
    }
}
