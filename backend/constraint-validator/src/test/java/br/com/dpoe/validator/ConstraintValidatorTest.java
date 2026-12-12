package br.com.dpoe.validator;

import br.com.dpoe.common.OptimizationMode;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.domain.ValidationResult;
import br.com.dpoe.common.ViolationReason;
import br.com.dpoe.validator.adapter.ConstraintValidator;
import br.com.dpoe.validator.usecase.ConservativeConstraintValidator;
import br.com.dpoe.validator.usecase.DefaultConstraintValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConstraintValidatorTest {

    private ConstraintValidator conservativeValidator;
    private ConstraintValidator defaultValidator;

    @BeforeEach
    void setUp() {
        conservativeValidator = new ConservativeConstraintValidator();
        defaultValidator = new DefaultConstraintValidator(conservativeValidator);
    }

    @Test
    void shouldApproveCandidateWhenAllConservativeRequirementsArePreserved() {
        String original = "Crie API REST com Java 21 e Spring Boot 3.3, máximo 50 itens, sem usar Lombok.";
        String candidate = "API REST Java 21 Spring Boot 3.3, máximo 50 itens, sem usar Lombok.";

        List<ProtectedRequirement> requirements = List.of(
                new ProtectedRequirement(RequirementType.TECHNOLOGY, "REST", 10, 14),
                new ProtectedRequirement(RequirementType.VERSION, "Java 21", 19, 26),
                new ProtectedRequirement(RequirementType.VERSION, "Spring Boot 3.3", 29, 44),
                new ProtectedRequirement(RequirementType.NUMERIC_CONSTRAINT, "máximo 50 itens", 46, 63),
                new ProtectedRequirement(RequirementType.NEGATION, "sem usar Lombok", 65, 80)
        );

        ValidationResult result = conservativeValidator.validate(
                original,
                candidate,
                requirements,
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isTrue();
        assertThat(result.violations()).isEmpty();
    }

    @Test
    void shouldRejectWhenNegationIsLostOrInverted() {
        String original = "Desenvolva API REST com Spring Boot sem usar Lombok.";
        String candidate = "API REST Spring Boot usando Lombok.";

        ProtectedRequirement negationReq = new ProtectedRequirement(
                RequirementType.NEGATION,
                "sem usar Lombok",
                33,
                48
        );

        ValidationResult result = conservativeValidator.validate(
                original,
                candidate,
                List.of(negationReq),
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isFalse();
        assertThat(result.violations())
                .hasSize(1)
                .first()
                .satisfies(v -> {
                    assertThat(v.reason()).isEqualTo(ViolationReason.NEGATION_LOST_OR_INVERTED);
                    assertThat(v.requirement()).isEqualTo(negationReq);
                });
    }

    @Test
    void shouldRejectWhenVersionChanges() {
        String original = "Implemente serviço em Java 21 e PostgreSQL 16.";
        String candidate = "Serviço em Java 17 e PostgreSQL 16.";

        ProtectedRequirement javaVersion = new ProtectedRequirement(
                RequirementType.VERSION,
                "Java 21",
                22,
                29
        );

        ValidationResult result = conservativeValidator.validate(
                original,
                candidate,
                List.of(javaVersion),
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isFalse();
        assertThat(result.violations())
                .anySatisfy(v -> assertThat(v.reason()).isEqualTo(ViolationReason.VERSION_MISMATCH));
    }

    @Test
    void shouldRejectWhenNumericConstraintChanges() {
        String original = "Configure timeout de 3000ms para chamada externa.";
        String candidate = "Timeout de 1000ms para chamada externa.";

        ProtectedRequirement timeoutReq = new ProtectedRequirement(
                RequirementType.NUMERIC_CONSTRAINT,
                "3000ms",
                21,
                27
        );

        ValidationResult result = conservativeValidator.validate(
                original,
                candidate,
                List.of(timeoutReq),
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isFalse();
        assertThat(result.violations())
                .anySatisfy(v -> assertThat(v.reason()).isEqualTo(ViolationReason.NUMERIC_CONSTRAINT_CHANGED));
    }

    @Test
    void shouldRejectWhenTechnologyIsMissing() {
        String original = "Analise o comportamento do consumidor Kafka.";
        String candidate = "Analise o comportamento do consumidor.";

        ProtectedRequirement kafkaReq = new ProtectedRequirement(
                RequirementType.TECHNOLOGY,
                "Kafka",
                36,
                41
        );

        ValidationResult result = conservativeValidator.validate(
                original,
                candidate,
                List.of(kafkaReq),
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isFalse();
        assertThat(result.violations())
                .anySatisfy(v -> assertThat(v.reason()).isEqualTo(ViolationReason.MISSING_PROTECTED_VALUE));
    }

    @Test
    void shouldDelegateToConservativeValidatorInDefaultValidator() {
        String original = "Responda apenas em JSON.";
        String candidate = "Explique em texto livre.";

        ProtectedRequirement formatReq = new ProtectedRequirement(
                RequirementType.OUTPUT_FORMAT,
                "apenas em JSON",
                9,
                23
        );

        ValidationResult result = defaultValidator.validate(
                original,
                candidate,
                List.of(formatReq),
                OptimizationMode.CONSERVATIVE
        );

        assertThat(result.valid()).isFalse();
        assertThat(result.violations())
                .anySatisfy(v -> assertThat(v.reason()).isEqualTo(ViolationReason.CONDITION_OR_FORMAT_ALTERED));
    }

    @Test
    void shouldThrowUnsupportedOperationForUnconfiguredMode() {
        assertThatThrownBy(() -> defaultValidator.validate(
                "prompt",
                "candidate",
                List.of(),
                OptimizationMode.AGGRESSIVE
        )).isInstanceOf(UnsupportedOperationException.class);
    }
}
