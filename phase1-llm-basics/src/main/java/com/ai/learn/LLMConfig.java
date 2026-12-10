package com.ai.learn;

/**
 * Central LLM configuration for all lessons.
 *
 * Change PROVIDER here to switch between local Ollama models or Groq.
 * Lessons never need to be touched.
 *
 * YOUR LOCAL MODELS (ollama list):
 *   qwen2.5:0.5b  — 400MB  — fast, minimal RAM, good for API pattern learning
 *   qwen3.5:4b    — 4GB    — better reasoning, good for Phase 1-2
 *   gemma4:12b    — 7.7GB  — near-frontier quality, use for Phase 3-4
 *   bge-m3        — 1.2GB  — embeddings ONLY, not a chat model (Phase 2 RAG)
 *
 * BEFORE RUNNING: start Ollama with `ollama serve` in a separate terminal.
 */
public class LLMConfig {

    public enum Provider {
        OLLAMA_FAST,      // qwen2.5:0.5b  — minimal RAM, fastest response
        OLLAMA_BALANCED,  // qwen2.5:4b    — better quality, still light
        OLLAMA_BEST,      // gemma4:12b    — best local quality
        GROQ              // llama-3.1-8b-instant via Groq cloud (needs GROQ_API_KEY)
    }

    // ─── CHANGE THIS LINE TO SWITCH PROVIDERS ───────────────────────────────
    public static final Provider ACTIVE = Provider.OLLAMA_BALANCED;
    // ────────────────────────────────────────────────────────────────────────

    public static final String URL;
    public static final String MODEL;
    public static final String KEY;

    static {
        switch (ACTIVE) {
            case OLLAMA_FAST -> {
                URL   = "http://localhost:11434/v1/chat/completions";
                MODEL = "qwen2.5:0.5b";
                KEY   = "ollama";
            }
            case OLLAMA_BALANCED -> {
                URL   = "http://localhost:11434/v1/chat/completions";
                MODEL = "qwen3.5:4b";
                KEY   = "ollama";
            }
            case OLLAMA_BEST -> {
                URL   = "http://localhost:11434/v1/chat/completions";
                MODEL = "gemma4:12b";
                KEY   = "ollama";
            }
            case GROQ -> {
                URL   = "https://api.groq.com/openai/v1/chat/completions";
                MODEL = "llama-3.1-8b-instant";
                KEY   = System.getenv("GROQ_API_KEY");
            }
            default -> throw new IllegalStateException("Unknown provider: " + ACTIVE);
        }
    }

    public static void validate() {
        if (KEY == null) throw new IllegalStateException("GROQ_API_KEY env variable not set");
        System.out.printf("[LLMConfig] Provider: %s | Model: %s%n", ACTIVE, MODEL);
    }
}
