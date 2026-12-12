package br.com.dpoe.parser.usecase;

import br.com.dpoe.common.RequirementType;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.parser.adapter.PromptParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultPromptParserTest {

    private PromptParser parser;

    @BeforeEach
    void setUp() {
        parser = new DefaultPromptParser();
    }

    @Test
    void shouldExtractNegationsVersionsNumericConstraintsFormatConditionAndTechnologies() {
        String prompt = "Crie API REST com Java 21 e Spring Boot 3.3, máximo 50 itens, "
                + "respondendo apenas em JSON, quando o status for 200, sem usar Lombok.";

        List<ProtectedRequirement> requirements = parser.parseProtectedRequirements(prompt);

        assertThat(requirements)
                .extracting(ProtectedRequirement::type)
                .contains(
                        RequirementType.TECHNOLOGY,
                        RequirementType.VERSION,
                        RequirementType.NUMERIC_CONSTRAINT,
                        RequirementType.OUTPUT_FORMAT,
                        RequirementType.EXPLICIT_CONDITION,
                        RequirementType.NEGATION
                );

        assertThat(requirements)
                .filteredOn(r -> r.type() == RequirementType.VERSION)
                .extracting(ProtectedRequirement::rawValue)
                .containsExactlyInAnyOrder("Java 21", "Spring Boot 3.3");

        assertThat(requirements)
                .filteredOn(r -> r.type() == RequirementType.NEGATION)
                .extracting(ProtectedRequirement::rawValue)
                .anySatisfy(val -> assertThat(val.toLowerCase()).contains("sem usar lombok"));

        assertThat(requirements)
                .filteredOn(r -> r.type() == RequirementType.NUMERIC_CONSTRAINT)
                .extracting(ProtectedRequirement::rawValue)
                .anySatisfy(val -> assertThat(val.toLowerCase()).contains("50"));
    }

    @Test
    void shouldOrderExtractedRequirementsByStartIndexAndMaintainValidSpans() {
        String prompt = "Analise DataIntegrityViolationException em PostgreSQL 16 com timeout de 3000ms.";

        List<ProtectedRequirement> requirements = parser.parseProtectedRequirements(prompt);

        assertThat(requirements).isNotEmpty();
        assertThat(requirements)
                .isSortedAccordingTo((a, b) -> {
                    int byStart = Integer.compare(a.startIndex(), b.startIndex());
                    return byStart != 0 ? byStart : Integer.compare(a.endIndex(), b.endIndex());
                });

        assertThat(requirements).allSatisfy(req -> {
            assertThat(req.startIndex()).isGreaterThanOrEqualTo(0);
            assertThat(req.endIndex()).isGreaterThanOrEqualTo(req.startIndex());
            assertThat(req.endIndex()).isLessThanOrEqualTo(prompt.length());
            assertThat(req.rawValue()).isNotBlank();
        });
    }

    @Test
    void shouldReturnEmptyListForBlankPrompt() {
        assertThat(parser.parseProtectedRequirements("   ")).isEmpty();
    }

    @Test
    void shouldThrowNullPointerExceptionWhenPromptIsNull() {
        assertThatThrownBy(() -> parser.parseProtectedRequirements(null))
                .isInstanceOf(NullPointerException.class);
    }
}
