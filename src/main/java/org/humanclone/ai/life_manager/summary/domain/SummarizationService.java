package org.humanclone.ai.life_manager.summary.domain;

import java.util.List;

import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Domain service that orchestrates thought summarization.
 * Builds an LLM prompt from the list of thoughts, sends it via the
 * outbound {@link SummarizationPort}, and parses the response into
 * a {@link ThoughtSummary}.
 */
@Service
public class SummarizationService implements SummarizeThoughtsPort {

    private static final Logger logger = LoggerFactory.getLogger(SummarizationService.class);

    private final SummarizationPort summarizationPort;

    public SummarizationService(SummarizationPort summarizationPort) {
        this.summarizationPort = summarizationPort;
    }

    @Override
    public ThoughtSummary summarize(List<Thought> thoughts) {
        String prompt = buildPrompt(thoughts);
        logger.debug("Sending summarization prompt to LLM ({} thoughts)", thoughts.size());

        String response = summarizationPort.chat(prompt);
        logger.debug("Received LLM response, parsing into ThoughtSummary");

        return SummaryResponseFormatter.parse(response);
    }

    /**
     * Builds the LLM prompt containing all thought contents, numbered sequentially.
     * Package-private for testability.
     */
    String buildPrompt(List<Thought> thoughts) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a thought organizer. Given the following list of thoughts, ");
        sb.append("group them into meaningful categories and provide summarized points for each category.");
        sb.append("\n\nThoughts:\n");

        for (int i = 0; i < thoughts.size(); i++) {
            sb.append(i + 1).append(". ").append(thoughts.get(i).getContent()).append("\n");
        }

        sb.append("\nRespond ONLY with valid JSON in this exact format:\n");
        sb.append("{\n");
        sb.append("  \"categories\": [\n");
        sb.append("    {\n");
        sb.append("      \"category\": \"Category Name\",\n");
        sb.append("      \"points\": [\"Summarized point 1\", \"Summarized point 2\"]\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n");
        sb.append("\nRules:\n");
        sb.append("- Every thought must appear in at least one category\n");
        sb.append("- Category names should be concise and descriptive\n");
        sb.append("- Points should be brief summaries, not verbatim copies\n");
        sb.append("- Return ONLY the JSON, no other text\n");

        return sb.toString();
    }
}
