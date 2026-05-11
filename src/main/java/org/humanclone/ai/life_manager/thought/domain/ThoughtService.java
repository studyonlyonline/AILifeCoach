package org.humanclone.ai.life_manager.thought.domain;

import java.time.Clock;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ThoughtService implements SaveThoughtPort {

    private static final Logger logger = LoggerFactory.getLogger(ThoughtService.class);

    private final ThoughtPersistencePort persistencePort;

    public ThoughtService(ThoughtPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Thought save(String content) {
        Thought thought = new Thought();
        thought.setContent(content);
        thought.setCreatedAt(LocalDateTime.now(Clock.systemUTC()));
        Thought saved = persistencePort.save(thought);
        logger.info("Thought saved with id: {}", saved.getId());
        return saved;
    }

    @Override
    public Thought save(String content, LocalDateTime createdAt) {
        Thought thought = new Thought();
        thought.setContent(content);
        thought.setCreatedAt(createdAt);
        Thought saved = persistencePort.save(thought);
        logger.info("Thought saved with id: {}", saved.getId());
        return saved;
    }
}
