package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VersionRequirementExtractor implements RequirementExtractor {

    private static final Pattern VERSION_PATTERN = Pattern.compile(
            "(?iu)\\b(?:Java|Spring Boot|Spring|PostgreSQL|Postgres|MySQL|Kafka|Node|Python|React|Angular|JDK|v)\\s*\\d+(?:\\.\\d+)*\\b"
    );

    @Override
    public List<ProtectedRequirement> extract(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        List<ProtectedRequirement> results = new ArrayList<>();
        Matcher matcher = VERSION_PATTERN.matcher(prompt);

        while (matcher.find()) {
            results.add(new ProtectedRequirement(
                    RequirementType.VERSION,
                    matcher.group(),
                    matcher.start(),
                    matcher.end()
            ));
        }
        return results;
    }
}
