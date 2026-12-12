package br.com.dpoe.validator.usecase;

import br.com.dpoe.common.OptimizationMode;
import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.domain.RequirementViolation;
import br.com.dpoe.domain.ValidationResult;
import br.com.dpoe.common.ViolationReason;
import br.com.dpoe.validator.adapter.ConstraintRule;
import br.com.dpoe.validator.adapter.ConstraintValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConservativeConstraintValidator implements ConstraintValidator {

    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern NUMBER_TOKEN_PATTERN = Pattern.compile("\\d+(?:[.,]\\d+)?");
    private static final Pattern NEGATION_WORD_PATTERN =
            Pattern.compile("\\b(nao|não|nunca|sem|jamais|evite|proibido|proibida)\\b");

    private final List<ConstraintRule> rules;

    public ConservativeConstraintValidator() {
        this.rules = List.of(
                this::validateNegation,
                this::validateVersion,
                this::validateNumericConstraint,
                this::validateOutputFormatOrCondition,
                this::validateTechnologyOrFallback
        );
    }

    public ConservativeConstraintValidator(List<ConstraintRule> rules) {
        Objects.requireNonNull(rules, "Rules list must not be null");
        this.rules = List.copyOf(rules);
    }

    @Override
    public ValidationResult validate(
            String originalPrompt,
            String candidatePrompt,
            List<ProtectedRequirement> requirements,
            OptimizationMode mode
    ) {
        Objects.requireNonNull(candidatePrompt, "Candidate prompt must not be null");
        Objects.requireNonNull(requirements, "Requirements list must not be null");
        Objects.requireNonNull(mode, "Optimization mode must not be null");

        if (requirements.isEmpty()) {
            return ValidationResult.approved();
        }

        List<RequirementViolation> violations = new ArrayList<>();

        for (ProtectedRequirement requirement : requirements) {
            for (ConstraintRule rule : rules) {
                Optional<RequirementViolation> violation =
                        rule.check(originalPrompt, candidatePrompt, requirement, mode);
                if (violation.isPresent()) {
                    violations.add(violation.get());
                    break;
                }
            }
        }

        return violations.isEmpty()
                ? ValidationResult.approved()
                : ValidationResult.rejected(violations);
    }

    private Optional<RequirementViolation> validateNegation(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    ) {
        if (requirement.type() != RequirementType.NEGATION) {
            return Optional.empty();
        }

        String normalizedCandidate = normalize(candidatePrompt);
        String normalizedValue = normalize(requirement.rawValue());

        boolean candidateHasNegation = NEGATION_WORD_PATTERN.matcher(normalizedCandidate).find();
        boolean exactOrEquivalentPresent = normalizedCandidate.contains(normalizedValue)
                || containsCoreTerms(normalizedCandidate, normalizedValue);

        if (!candidateHasNegation || !exactOrEquivalentPresent) {
            return Optional.of(new RequirementViolation(
                    requirement,
                    ViolationReason.NEGATION_LOST_OR_INVERTED,
                    "Negation requirement '%s' was lost, altered, or inverted in candidate"
                            .formatted(requirement.rawValue())
            ));
        }

        return Optional.empty();
    }

    private Optional<RequirementViolation> validateVersion(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    ) {
        if (requirement.type() != RequirementType.VERSION) {
            return Optional.empty();
        }

        String normalizedCandidate = normalize(candidatePrompt);
        String normalizedValue = normalize(requirement.rawValue());

        List<String> expectedVersions = extractNumbers(normalizedValue);
        List<String> actualVersions = extractNumbers(normalizedCandidate);

        boolean valueMissing = !normalizedCandidate.contains(normalizedValue);
        boolean numbersMismatch = !expectedVersions.isEmpty()
                && !actualVersions.containsAll(expectedVersions);

        if (valueMissing || numbersMismatch) {
            return Optional.of(new RequirementViolation(
                    requirement,
                    ViolationReason.VERSION_MISMATCH,
                    "Version requirement '%s' is missing or mismatched in candidate"
                            .formatted(requirement.rawValue())
            ));
        }

        return Optional.empty();
    }

    private Optional<RequirementViolation> validateNumericConstraint(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    ) {
        if (requirement.type() != RequirementType.NUMERIC_CONSTRAINT) {
            return Optional.empty();
        }

        String normalizedCandidate = normalize(candidatePrompt);
        String normalizedValue = normalize(requirement.rawValue());

        List<String> expectedNumbers = extractNumbers(normalizedValue);
        List<String> actualNumbers = extractNumbers(normalizedCandidate);

        boolean numbersLost = !expectedNumbers.isEmpty()
                && !actualNumbers.containsAll(expectedNumbers);
        boolean phraseMissing = !normalizedCandidate.contains(normalizedValue)
                && !containsCoreTerms(normalizedCandidate, normalizedValue);

        if (numbersLost || phraseMissing) {
            return Optional.of(new RequirementViolation(
                    requirement,
                    ViolationReason.NUMERIC_CONSTRAINT_CHANGED,
                    "Numeric constraint '%s' was changed or removed in candidate"
                            .formatted(requirement.rawValue())
            ));
        }

        return Optional.empty();
    }

    private Optional<RequirementViolation> validateOutputFormatOrCondition(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    ) {
        if (requirement.type() != RequirementType.OUTPUT_FORMAT
                && requirement.type() != RequirementType.EXPLICIT_CONDITION) {
            return Optional.empty();
        }

        String normalizedCandidate = normalize(candidatePrompt);
        String normalizedValue = normalize(requirement.rawValue());

        if (!normalizedCandidate.contains(normalizedValue)
                && !containsCoreTerms(normalizedCandidate, normalizedValue)) {
            return Optional.of(new RequirementViolation(
                    requirement,
                    ViolationReason.CONDITION_OR_FORMAT_ALTERED,
                    "Requirement '%s' (%s) was altered or omitted in candidate"
                            .formatted(requirement.rawValue(), requirement.type())
            ));
        }

        return Optional.empty();
    }

    private Optional<RequirementViolation> validateTechnologyOrFallback(
            String originalPrompt,
            String candidatePrompt,
            ProtectedRequirement requirement,
            OptimizationMode mode
    ) {
        if (requirement.type() != RequirementType.TECHNOLOGY) {
            return Optional.empty();
        }

        String normalizedCandidate = normalize(candidatePrompt);
        String normalizedValue = normalize(requirement.rawValue());

        if (!normalizedCandidate.contains(normalizedValue)) {
            return Optional.of(new RequirementViolation(
                    requirement,
                    ViolationReason.MISSING_PROTECTED_VALUE,
                    "Protected technology '%s' was not found in candidate"
                            .formatted(requirement.rawValue())
            ));
        }

        return Optional.empty();
    }

    private boolean containsCoreTerms(String candidate, String requirementText) {
        String[] tokens = requirementText.split(" ");
        int significantTokens = 0;
        int matchedTokens = 0;

        for (String token : tokens) {
            if (token.length() >= 3 && !isStopWord(token)) {
                significantTokens++;
                if (candidate.contains(token)) {
                    matchedTokens++;
                }
            }
        }

        if (significantTokens == 0) {
            return candidate.contains(requirementText);
        }

        return matchedTokens == significantTokens;
    }

    private boolean isStopWord(String token) {
        return switch (token) {
            case "de", "da", "do", "das", "dos", "em", "no", "na", "nos", "nas",
                 "por", "para", "com", "sem", "que", "uma", "um", "os", "as", "ao", "aos" -> true;
            default -> false;
        };
    }

    private List<String> extractNumbers(String text) {
        List<String> numbers = new ArrayList<>();
        Matcher matcher = NUMBER_TOKEN_PATTERN.matcher(text);
        while (matcher.find()) {
            numbers.add(matcher.group().replace(',', '.'));
        }
        return numbers;
    }

    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = WHITESPACE_PATTERN.matcher(text.trim()).replaceAll(" ");
        return trimmed.toLowerCase(Locale.ROOT);
    }
}
