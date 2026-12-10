# Phase 1 — LLM Basics

## What you're learning
How LLMs work at the API level, before any framework hides it from you.

## Lessons

### Lesson 1 — Raw API Call
Run it. Read the **full raw JSON response** before looking at the extracted text.
Things to notice:
- `candidates` array — the model can return multiple completions (we use index 0)
- `finishReason` — why did the model stop? (`STOP` = natural end, `MAX_TOKENS` = cut off)
- `usageMetadata` — input + output token counts. This is your cost/rate-limit meter.
- Try changing `temperature` to 0.0 and 1.0, run multiple times, compare outputs

### Lesson 2 — Multi-turn Chat
Watch the `history size` counter grow. Key insight:
- The model has NO memory. You send everything every time.
- Ask it "what was my first question?" — it knows, because you sent it in the history
- Context window limit = when history gets too long, you must truncate or summarize it

### Lesson 3 — Prompt Engineering
Compare zero-shot vs few-shot outputs for the sentiment task.
- Few-shot almost always wins on classification tasks
- Chain-of-thought helps on math/logic — the model "thinks out loud"
- System prompts control tone and behavior globally

## Key Concepts Summary

| Concept | What it means |
|---|---|
| Token | ~0.75 words. LLMs think in tokens, not words |
| Context window | Max tokens the model can see at once (input + output) |
| Temperature | Randomness: 0 = deterministic, 1 = creative |
| System prompt | Instructions that apply to the whole conversation |
| Few-shot | Giving examples in the prompt to guide the model |
| Chain-of-thought | Asking the model to reason before answering |

## Next: Phase 2
Once you're comfortable with these, move to Phase 2 — agents and tool calling.
The key question to answer before moving on:
> "If LLMs are stateless and just predict next tokens, how do agents work?"
