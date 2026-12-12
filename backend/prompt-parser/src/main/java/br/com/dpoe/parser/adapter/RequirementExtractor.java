package br.com.dpoe.parser.adapter;

import br.com.dpoe.domain.ProtectedRequirement;
import java.util.List;

@FunctionalInterface
public interface RequirementExtractor {
    List<ProtectedRequirement> extract(String prompt);
}
