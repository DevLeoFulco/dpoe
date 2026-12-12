package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.parser.adapter.PromptParser;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DefaultPromptParser implements PromptParser {

    private final List<RequirementExtractor> extractors;

    public DefaultPromptParser() {
        this(List.of(
                new NegationRequirementExtractor(),
                new VersionRequirementExtractor(),
                new NumericConstraintRequirementExtractor(),
                new OutputFormatAndConditionExtractor(),
                new TechnologyRequirementExtractor()
        ));
    }

    public DefaultPromptParser(List<RequirementExtractor> extractors) {
        Objects.requireNonNull(extractors, "Extractors list must not be null");
        this.extractors = List.copyOf(extractors);
    }

    @Override
    public List<ProtectedRequirement> parseProtectedRequirements(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        if (prompt.isBlank()) {
            return List.of();
        }

        List<ProtectedRequirement> found = new ArrayList<>();
        for (RequirementExtractor extractor : extractors) {
            List<ProtectedRequirement> extracted = extractor.extract(prompt);
            if (extracted != null && !extracted.isEmpty()) {
                found.addAll(extracted);
            }
        }

        return found.stream()
                .distinct()
                .sorted(Comparator
                        .comparingInt(ProtectedRequirement::startIndex)
                        .thenComparingInt(ProtectedRequirement::endIndex))
                .toList();
    }
}
