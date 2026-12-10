package com.ai.learn;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * PHASE 1 - LESSON 3: Prompt Engineering patterns.
 *
 * CONCEPTS COVERED:
 * 1. System prompt — sets the model's persona/behavior for the whole conversation
 * 2. Zero-shot — just ask, no examples
 * 3. Few-shot — give examples before asking (improves accuracy significantly)
 * 4. Chain-of-thought — ask the model to reason step by step before answering
 *
 * Run it and compare the outputs. Notice how the same model behaves
 * very differently based purely on how you phrase the prompt.
 *
 * TIP: Try switching LLMConfig to OLLAMA_FAST vs OLLAMA_BEST and re-run.
 * The prompt engineering gap between zero-shot and few-shot is more visible
 * on smaller models — they need more guidance.
 *
 * Switch models in LLMConfig.java. BEFORE RUNNING: `ollama serve`.
 */
public class Lesson3_PromptEngineering {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final HttpClient   client = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        LLMConfig.validate();

        System.out.println("=== ZERO-SHOT ===");
        System.out.println(call(null,
            "Is the sentiment of this review positive or negative? 'The battery dies after 2 hours.'"));

        System.out.println("\n=== FEW-SHOT (same task, with examples) ===");
        System.out.println(call(null, """
            Classify sentiment as POSITIVE or NEGATIVE. Examples:
            "Great product, love it!" -> POSITIVE
            "Broke after one day." -> NEGATIVE
            "Arrived on time and works perfectly." -> POSITIVE

            Now classify: "The battery dies after 2 hours."
            Reply with only POSITIVE or NEGATIVE.
            """));

        System.out.println("\n=== CHAIN-OF-THOUGHT (complex reasoning) ===");
        System.out.println(call(null, """
            Think step by step before answering.

            A store sells apples for $1.20 each. Alice buys 5 apples and pays with a $10 bill.
            Bob then buys 3 apples and Alice gives him $1 from her change.
            How much money does Alice have left?
            """));

        System.out.println("\n=== SYSTEM PROMPT (persona control) ===");
        System.out.println(call(
            "You are a senior Java architect. Be concise and opinionated. No fluff.",
            "Should I use checked or unchecked exceptions in a REST API?"));
    }

    private static String call(String systemPrompt, String userMessage) throws Exception {
        String systemMsg = systemPrompt != null
            ? """
              {"role": "system", "content": "%s"},
              """.formatted(systemPrompt.replace("\"", "\\\""))
            : "";

        String body = """
            {
              "model": "%s",
              "messages": [
                %s
                {"role": "user", "content": "%s"}
              ],
              "temperature": 0.2,
              "max_tokens": 512
            }
            """.formatted(LLMConfig.MODEL, systemMsg,
                userMessage.replace("\"", "\\\"").replace("\n", "\\n"));

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(LLMConfig.URL))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + LLMConfig.KEY)
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode root = mapper.readTree(response.body());

        if (root.has("error")) return "ERROR: " + root.path("error").path("message").asText();

        return root.path("choices").get(0).path("message").path("content").asText();
    }
}
