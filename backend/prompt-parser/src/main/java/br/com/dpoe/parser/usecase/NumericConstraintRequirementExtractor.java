package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NumericConstraintRequirementExtractor implements RequirementExtractor {

    private static final Pattern NUMERIC_CONSTRAINT_PATTERN = Pattern.compile(
            "(?iu)\\b(?:m[aá]ximo(?: de)?|m[ií]nimo(?: de)?|at[eé]|top)\\s+\\d+(?:[.,]\\d+)?(?:\\s+[\\p{L}]+){0,3}|\\b\\d+(?:[.,]\\d+)?\\s*(?:ms|s|seg|segundos|minutos|min|%|mb|gb|kb)\\b"
    );

    @Override
    public List<ProtectedRequirement> extract(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        List<ProtectedRequirement> results = new ArrayList<>();
        Matcher matcher = NUMERIC_CONSTRAINT_PATTERN.matcher(prompt);

        while (matcher.find()) {
            String value = matcher.group().trim();
            int start = Math.max(0, matcher.start());
            int end = Math.min(prompt.length(), start + value.length());
            results.add(new ProtectedRequirement(
                    RequirementType.NUMERIC_CONSTRAINT,
                    value,
                    start,
                    end
            ));
        }
        return results;
    }
}
