package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OutputFormatAndConditionExtractor implements RequirementExtractor {

    private static final Pattern FORMAT_PATTERN = Pattern.compile(
            "(?iu)\\b(?:apenas em|somente em|retorne(?: apenas)? em|responda(?: apenas)? em|em formato)\\s+(?:json|yaml|xml|csv|markdown|t[oó]picos|tabela|diff)\\b"
    );

    private static final Pattern CONDITION_PATTERN = Pattern.compile(
            "(?iu)\\b(?:quando|caso|apenas se|somente se|desde que)\\b[^.!?;\\n]{1,60}"
    );

    @Override
    public List<ProtectedRequirement> extract(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        List<ProtectedRequirement> results = new ArrayList<>();

        collectMatches(prompt, FORMAT_PATTERN, RequirementType.OUTPUT_FORMAT, results);
        collectMatches(prompt, CONDITION_PATTERN, RequirementType.EXPLICIT_CONDITION, results);

        return results;
    }

    private void collectMatches(
            String prompt,
            Pattern pattern,
            RequirementType type,
            List<ProtectedRequirement> results
    ) {
        Matcher matcher = pattern.matcher(prompt);
        while (matcher.find()) {
            String value = matcher.group().trim();
            int start = Math.max(0, matcher.start());
            int end = Math.min(prompt.length(), start + value.length());
            results.add(new ProtectedRequirement(type, value, start, end));
        }
    }
}
