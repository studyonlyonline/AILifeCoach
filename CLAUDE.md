# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Life Manager is a personal thought capture and summarization tool. It ingests thoughts from multiple channels (web audio recording, Telegram bot) and summarizes them on demand using a local LLM. Everything runs locally — no cloud dependencies.

## Build & Run Commands

```bash
# Build
./gradlew clean build

# Run tests (JUnit 5 + jqwik property-based tests)
./gradlew test

# Run a single test class
./gradlew test --tests "org.humanclone.ai.life_manager.summary.domain.SummarizationServiceTest"

# Run the application (requires local Ollama and Whisper servers)
./gradlew bootRun
```

The app runs on port 9000. External services needed at runtime:
- Ollama at `http://127.0.0.1:11434` (model: qwen3.5:9b-q8_0)
- Whisper at `http://127.0.0.1:5000/v1` (model: Systran/faster-whisper-large-v3)
- Telegram bot token via `TELEGRAM_BOT_TOKEN` env var

## Architecture

Hexagonal architecture (Ports & Adapters) with a central orchestrator.

```
┌─────────────────────────────────────────────────────┐
│  Inbound Adapters                                   │
│  LifeManagerController (web), TelegramPoller        │
└──────────────────────┬──────────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────────┐
│  LifeManager (application orchestrator)             │
│  Coordinates across modules, owns no business logic │
└──────────────────────┬──────────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────────┐
│  Domain Modules (each with inbound + outbound ports)│
│  thought / transcription / summary / telegram       │
└──────────────────────┬──────────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────────┐
│  Outbound Adapters                                  │
│  SQLite (JPA), Ollama (Spring AI), Whisper,         │
│  Telegram Bot API (RestClient)                      │
└─────────────────────────────────────────────────────┘
```

### Module Layout

Each feature module in `org.humanclone.ai.life_manager.{module}` follows:
- `domain/` — inbound ports (`{Verb}{Noun}Port`), outbound ports (`{Noun}Port`), services, domain models (pure POJOs), exceptions
- `adapter/out/` — outbound adapters, JPA entities, Spring Data repositories
- `adapter/in/` — inbound adapters (schedulers, controllers)

### Key Rule: Port Layering

Always interact through the outermost inbound port. Never bypass an inbound port to call persistence/outbound ports directly from outside the module. If the port lacks a needed method, add an overload.

### Domain Object Purity

Domain objects have zero framework annotations. JPA entities live exclusively in `adapter/out/` and map to/from domain objects. Domain services use `@Service` + constructor injection but import no other Spring/JPA types.

## Tech Stack

- Java 21, Spring Boot 4.1.x (snapshot), Gradle
- Spring AI 2.0.0-M5 (Ollama for chat, OpenAI-compatible for Whisper transcription)
- SQLite with Hibernate community dialect
- jqwik for property-based testing, JUnit 5 platform
- Telegram Bot API via RestClient long-polling

## Conventions

- DTOs live in `application/dto/` as Java records
- Domain exceptions extend `RuntimeException`; adapters wrap infrastructure exceptions
- Secrets use `${ENV_VAR}` placeholders in application.properties
- Telegram poller preserves original message timestamps for thought `createdAt`