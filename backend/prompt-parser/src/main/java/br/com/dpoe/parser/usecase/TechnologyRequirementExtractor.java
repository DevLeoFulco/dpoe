package br.com.dpoe.parser.usecase;

import br.com.dpoe.domain.ProtectedRequirement;
import br.com.dpoe.common.RequirementType;
import br.com.dpoe.parser.adapter.RequirementExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TechnologyRequirementExtractor implements RequirementExtractor {

    private static final List<String> KNOWN_TECHNOLOGIES = List.of(
            "Spring Boot", "Spring Security", "Virtual Threads", "PostgreSQL",
            "Kafka", "JPA", "REST", "HTTP", "SQL", "JWT", "CTE", "JOIN",
            "LazyInitializationException", "DataIntegrityViolationException", "TimeoutException"
    );

    private static final List<Pattern> PATTERNS = buildPatterns();

    private static List<Pattern> buildPatterns() {
        return KNOWN_TECHNOLOGIES.stream()
                .map(term -> Pattern.compile("(?iu)(?<![\\p{L}\\d_])" + Pattern.quote(term) + "(?![\\p{L}\\d_])"))
                .toList();
    }

    @Override
    public List<ProtectedRequirement> extract(String prompt) {
        Objects.requireNonNull(prompt, "Prompt must not be null");
        List<ProtectedRequirement> results = new ArrayList<>();

        for (Pattern pattern : PATTERNS) {
            Matcher matcher = pattern.matcher(prompt);
            while (matcher.find()) {
                results.add(new ProtectedRequirement(
                        RequirementType.TECHNOLOGY,
                        matcher.group(),
                        matcher.start(),
                        matcher.end()
                ));
            }
        }
        return results;
    }
}
