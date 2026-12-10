package com.ai.learn;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * PHASE 1 - LESSON 1: Your first raw LLM API call.
 *
 * No SDK. Just HTTP + JSON. This is intentional — you need to see
 * what an LLM API actually looks like under the hood before using
 * any framework that hides it from you.
 *
 * The OpenAI-compatible API format is the industry standard.
 * Ollama, Groq, OpenAI, OpenRouter all use this same structure.
 * Learn it once, use it everywhere.
 *
 * Switch models in LLMConfig.java — no need to touch this file.
 * BEFORE RUNNING: `ollama serve` in a separate terminal.
 */
public class Lesson1_RawApiCall {

    public static void main(String[] args) throws Exception {
        LLMConfig.validate();

        // --- CONCEPT: The OpenAI message format ---
        // Every message has:
        //   role    : "system" | "user" | "assistant"
        //   content : the text
        // "system" sets behavior. "user" is you. "assistant" is the model's reply.
        String requestBody = """
            {
              "model": "%s",
              "messages": [
                {
                  "role": "user",
                  "content": "Explain what a large language model is in 3 sentences."
                }
              ],
              "temperature": 0.7,
              "max_tokens": 256
            }
            """.formatted(LLMConfig.MODEL);

        // --- CONCEPT: temperature ---
        // 0.0 = deterministic/focused, 1.0 = creative/random
        // For factual tasks use 0.1-0.3, for creative use 0.7-1.0

        // --- CONCEPT: max_tokens ---
        // Tokens ≠ words. ~1 token = ~0.75 words in English.
        // You pay (or hit rate limits) per token — both input and output.

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(LLMConfig.URL))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + LLMConfig.KEY)
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("=== RAW RESPONSE (read this carefully) ===");
        System.out.println(response.body());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        if (root.has("error")) {
            System.err.println("\n=== API ERROR ===");
            System.err.println(root.path("error").path("message").asText());
            return;
        }

        // --- CONCEPT: Response structure ---
        // choices[0].message.content  — the model's reply text
        // choices[0].finish_reason    — why it stopped: "stop" | "length" | "tool_calls"
        String text       = root.path("choices").get(0).path("message").path("content").asText();
        String finishReason = root.path("choices").get(0).path("finish_reason").asText();

        System.out.println("\n=== EXTRACTED TEXT ===");
        System.out.println(text);
        System.out.println("\nFinish reason: " + finishReason);
        // "stop"   = model finished naturally
        // "length" = hit max_tokens, response was cut off — increase max_tokens if you see this

        // --- CONCEPT: usage — your cost/rate-limit meter ---
        JsonNode usage = root.path("usage");
        System.out.println("\n=== TOKEN USAGE ===");
        System.out.println("Input tokens : " + usage.path("prompt_tokens").asInt());
        System.out.println("Output tokens: " + usage.path("completion_tokens").asInt());
        System.out.println("Total tokens : " + usage.path("total_tokens").asInt());
    }
}
