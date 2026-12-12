package br.com.dpoe.parser.adapter;

import br.com.dpoe.domain.ProtectedRequirement;
import java.util.List;

public interface PromptParser {
    List<ProtectedRequirement> parseProtectedRequirements(String prompt);
}
