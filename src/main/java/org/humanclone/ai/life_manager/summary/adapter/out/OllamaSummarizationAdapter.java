package org.humanclone.ai.life_manager.summary.adapter.out;

import org.humanclone.ai.life_manager.summary.domain.SummarizationException;
import org.humanclone.ai.life_manager.summary.domain.SummarizationPort;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

@Component
public class OllamaSummarizationAdapter implements SummarizationPort {

    private final ChatModel chatModel;

    public OllamaSummarizationAdapter(@Qualifier("ollamaChatModel") ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String chat(String prompt) {
        try {
            return chatModel.call(prompt);
        } catch (ResourceAccessException e) {
            throw new SummarizationException(
                    "Summarization service is currently unavailable. Please ensure the Ollama server is running.",
                    e);
        }
    }
}
