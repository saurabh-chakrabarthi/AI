package com.ai.learn;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * PHASE 1 - LESSON 2: Multi-turn conversation (chat).
 *
 * KEY CONCEPT: LLMs are stateless. They don't remember previous messages.
 * YOU are responsible for sending the full conversation history every time.
 * This is what "context window" means — the total tokens the model can see.
 *
 * Watch the history size grow with each turn. That's your context window filling up.
 * Switch models in LLMConfig.java. BEFORE RUNNING: `ollama serve`.
 */
public class Lesson2_MultiTurnChat {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final HttpClient   client = HttpClient.newHttpClient();

    // Conversation history — built manually each turn
    // Each entry is a raw JSON snippet: {"role": "...", "content": "..."}
    private static final List<String> history = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        LLMConfig.validate();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Chat started. Type 'quit' to exit.\n");

        while (true) {
            System.out.print("You: ");
            String userInput = scanner.nextLine().trim();
            if ("quit".equalsIgnoreCase(userInput)) break;

            history.add("""
                {"role": "user", "content": "%s"}
                """.formatted(userInput.replace("\"", "\\\"")));

            String reply = sendWithHistory();

            // Add model reply to history — this is how the model "remembers"
            history.add("""
                {"role": "assistant", "content": "%s"}
                """.formatted(reply.replace("\"", "\\\"").replace("\n", "\\n")));

            System.out.println("Model: " + reply);
            System.out.println("(history size: " + history.size() + " messages)\n");
            // Watch this number grow — every request sends ALL of this to the API
        }
    }

    private static String sendWithHistory() throws Exception {
        String messages = String.join(",", history);
        String body = """
            {
              "model": "%s",
              "messages": [%s],
              "temperature": 0.7,
              "max_tokens": 512
            }
            """.formatted(LLMConfig.MODEL, messages);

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
