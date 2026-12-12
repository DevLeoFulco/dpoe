package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NegationRequirementExtractor implements RequirementExtractor {

    private static final Pattern NEGATION_CLAUSE_PATTERN = Pattern.compile(
            "(?iu)\\b(sem|n[aã]o|nunca|jamais|evite|proibid[oa])\\b[^.!?;\\n]{1,80}"
    );

    @Override
    public List<ProtectedRequirement> extract(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        List<ProtectedRequirement> results = new ArrayList<>();
        Matcher matcher = NEGATION_CLAUSE_PATTERN.matcher(prompt);

        while (matcher.find()) {
            String raw = matcher.group().trim();
            if (!raw.isEmpty()) {
                int start = prompt.indexOf(raw, matcher.start());
                int validStart = start >= 0 ? start : matcher.start();
                int validEnd = Math.min(prompt.length(), validStart + raw.length());
                results.add(new ProtectedRequirement(
                        RequirementType.NEGATION,
                        raw,
                        validStart,
                        validEnd
                ));
            }
        }
        return results;
    }
}
