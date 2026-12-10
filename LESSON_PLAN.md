# AI Engineering Learning Plan
> Living document. Update status fields as phases complete.
> Any agent reading this file has full context on who the learner is, what has been built, what comes next, and how to assist.

---

## Learner Profile

| Attribute | Value |
|---|---|
| Engineering experience | 15+ years Java backend, distributed systems, cloud (AWS/GCP) |
| AI concept level | 4/10 — improving actively |
| AI implementation level | 7/10 — strong with agentic code generators |
| Learning style | Fundamentals-first. Build manually before using frameworks. Relate everything to backend engineering analogies. |
| Primary language | Java. Python acceptable with guidance. |
| At work | Unlimited access to frontier models (Codex Enterprise, Claude, Gemini) |
| At home | Free tier only. Primary stack is fully local via Ollama. |
| Hardware | MacBook M4 Pro, 24GB RAM, 1TB SSD |
| Goal | Transition from AI consumer → AI engineer. Understand and contribute hands-on, not just direct agents. |

---

## Local LLM Stack

| Model | Size | Role |
|---|---|---|
| `qwen2.5:0.5b` | 400MB | Fast experiments, API pattern learning, token counting exercises |
| `qwen3.5:4b` | 4GB | Default for Phase 1-2 lessons, balanced quality/speed |
| `gemma4:12b` | 7.7GB | Near-frontier quality, use for Phase 3-4 where reasoning matters |
| `bge-m3` | 1.2GB | Embeddings ONLY — not a chat model. Foundation of Phase 2 RAG work |

**Config:** All lessons use `LLMConfig.java` (phase1-llm-basics). Change `ACTIVE` provider in one place.
**Groq fallback:** `llama-3.1-8b-instant` via `GROQ_API_KEY` env variable for when cloud access is needed.

---

## Repository Structure

```
/AI
  /phase1-llm-basics          ← Java Maven project. Raw HTTP calls, no SDK.
    /src/main/java/com/ai/learn/
      LLMConfig.java           ← Central model/provider config. Change here only.
      Lesson1_RawApiCall.java  ← Raw API call, response structure, token usage
      Lesson2_MultiTurnChat.java ← Stateless LLM, manual history, context window
      Lesson3_PromptEngineering.java ← Zero-shot, few-shot, CoT, system prompts
  /phase2-agents              ← Java. ReAct agent, tool calling, memory. (Not started)
  /phase3-mcp-server          ← Python. MCP server exposing tools/resources. (Not started)
  /phase3-mcp-client          ← Java. MCP client consuming the server. (Not started)
  /phase4-knowledge-agent     ← Capstone. RAG + MCP + agents combined. (Not started)
  /tools
    context_tools.py          ← Python utils: read/update living context files
  /notes
    phase1-notes.md           ← Observations and key concepts from Phase 1
  Modelfile.buddy             ← Ollama persona: loads context, enforces dev/review modes
  agents.md                   ← Agentic dev framework: spec-driven development loop
  LESSON_PLAN.md              ← This file
  .env.example                ← Safe template. Real keys in ~/.zshrc, never committed.
  .gitignore
```

**Living context** (outside repo, at `/Users/saurabh/ai-context/`):
- `PROFILE.md` — identity, learning progress, quick commands
- `SKILLS_GRAPH.json` — granular skill levels, updated each session
- `MODES.md` — `/dev` and `/review` mode instructions for any LLM
- `CHANGELOG.md` — session-by-session log of what was learned/built

---

## Engineering Principles (enforce these in all phases)

1. **No framework before manual implementation** — build the thing by hand first, then introduce the abstraction
2. **Read raw responses** — always print and read the full JSON before parsing. Errors live there.
3. **One concept per lesson** — each lesson file teaches exactly one thing
4. **Groq for speed, Ollama for depth** — use cloud when iterating fast, local when you want to observe behavior without rate limits
5. **Update living context after every session** — `SKILLS_GRAPH.json` and `CHANGELOG.md` are the memory of this project
6. **Spec-driven development** — for every new lesson: define what it teaches → plan the code → implement → verify

---

## Phase 1 — LLM Fundamentals
**Goal:** Understand what an LLM API actually is at the HTTP level before any framework hides it.
**Stack:** Java, raw `java.net.http.HttpClient`, Jackson for JSON, Ollama local models.
**Status:** 🟡 In Progress

### Lessons

#### Lesson 1 — Raw API Call `Lesson1_RawApiCall.java`
**Status:** ✅ Complete
**Teaches:**
- OpenAI-compatible API format (the industry standard — Ollama, Groq, OpenAI, OpenRouter all use this)
- Request structure: `model`, `messages`, `temperature`, `max_tokens`
- Response structure: `choices[0].message.content`, `finish_reason`, `usage`
- Token counting: `prompt_tokens`, `completion_tokens`, `total_tokens`
- Error handling: always check for `error` key before parsing `choices`

**Key observations made:**
- `temperature=0.0` → more focused but not guaranteed identical (provider-dependent)
- `temperature=2.0` → Groq clamps internally, still coherent
- `max_tokens=20` → `finish_reason: length`, output cut mid-sentence
- `limit: 0` on Gemini → geographic restriction, not account issue
- Tokens ≠ words. "A large" = 2 tokens. ~0.75 words per token rule of thumb.

**Experiments to run (if not done):**
- [ ] Run same prompt with `OLLAMA_FAST` vs `OLLAMA_BEST`, compare response quality
- [ ] Set `max_tokens=5`, observe `finish_reason: length`
- [ ] Set `temperature=0.0`, run 5 times, check if output is truly identical

---

#### Lesson 2 — Multi-turn Chat `Lesson2_MultiTurnChat.java`
**Status:** ⚪ Not Started
**Teaches:**
- LLMs are stateless — no memory between calls
- You send the full conversation history on every request
- Context window = the total token budget for input + output combined
- History management: what happens when history grows too large

**Key concept to internalize:**
> The model doesn't "remember" — you are the memory. Every turn you reconstruct the full conversation and send it again.

**Experiments to run:**
- [ ] Have a 5-turn conversation, ask "what was my first question?" — it knows because you sent it
- [ ] Watch history size counter grow each turn
- [ ] Ask it to "summarize our conversation in one sentence" — this is the real technique used to compress context (conversation summarization)
- [ ] Try with `OLLAMA_FAST` (0.5b) — notice it may lose track of context faster than larger models

---

#### Lesson 3 — Prompt Engineering `Lesson3_PromptEngineering.java`
**Status:** ⚪ Not Started
**Teaches:**
- Zero-shot prompting: just ask
- Few-shot prompting: give examples before asking
- Chain-of-thought: ask the model to reason step by step
- System prompts: control persona and behavior globally

**Key concept to internalize:**
> Prompt engineering is not magic. It's structured communication. The model predicts the most likely next token — your prompt shapes what "likely" means.

**Experiments to run:**
- [ ] Run with `OLLAMA_FAST` first, then `OLLAMA_BEST` — the zero-shot vs few-shot gap is more dramatic on smaller models
- [ ] Modify the system prompt to be a "pirate" or "5-year-old explainer" — observe how completely behavior changes
- [ ] Remove chain-of-thought instruction from the math problem — compare answer accuracy

---

### Phase 1 Exit Criteria
Before moving to Phase 2, be able to answer these without looking:
1. Why do you send the full history on every LLM call?
2. What does `finish_reason: length` mean and how do you fix it?
3. What is the difference between zero-shot and few-shot prompting?
4. What is a token? Why does it matter for cost and rate limits?
5. What does `temperature` actually control at a mathematical level (probability distribution)?

---

## Phase 2 — Agents & Tool Calling
**Goal:** Understand how agents work — the ReAct loop, tool calling, and memory patterns.
**Stack:** Java, LangChain4j (introduced here for the first time after manual Phase 1).
**Status:** ⚪ Not Started
**Prerequisite:** Phase 1 exit criteria answered.

### Lessons

#### Lesson 4 — Tool Calling (Raw) `Lesson4_ToolCalling.java`
**Teaches:**
- How function/tool calling works at the API level
- The model doesn't execute tools — it returns a JSON blob saying "call this function with these args"
- YOU execute the tool and send the result back
- This is the foundation of every agent framework

**What to build:**
- Define 2 tools: `get_current_time()` and `calculate(expression: String)`
- Send them in the request as `tools` array
- Parse `finish_reason: tool_calls` from the response
- Execute the tool, send result back as `role: tool` message
- Observe the full ReAct loop in raw JSON

**Key concept:**
> The LLM is not running your code. It's outputting structured JSON that describes what it wants called. You are the executor.

---

#### Lesson 5 — ReAct Agent Loop `Lesson5_ReActAgent.java`
**Teaches:**
- ReAct = Reason + Act pattern
- The agent loop: Think → Tool call → Observe → Think → Tool call → ... → Final answer
- How to detect when the agent is "done" vs still reasoning
- Token cost of multi-step reasoning

**What to build:**
- Agent with 3 tools: file reader, simple calculator, current date
- Give it a multi-step task that requires using multiple tools
- Log each reasoning step explicitly
- Count total tokens used across the full loop

---

#### Lesson 6 — Memory Patterns `Lesson6_Memory.java`
**Teaches:**
- In-context memory: just the conversation history (what you built in Lesson 2)
- Summarization memory: compress old history to save tokens
- External memory: store facts outside the context window, retrieve when needed
- Why vector search is needed for external memory (preview of Phase 3)

**What to build:**
- Extend Lesson 2's chat with a summarization step when history exceeds N tokens
- Implement a simple key-value "fact store" the agent can write to and read from
- Observe how the agent behaves differently with and without external memory

---

### Phase 2 Exit Criteria
1. Explain the ReAct loop in your own words
2. What does the LLM actually return when it wants to call a tool?
3. Why does in-context memory have a hard limit?
4. What is the difference between summarization memory and external memory?

---

## Phase 3 — MCP (Model Context Protocol)
**Goal:** Understand MCP deeply — build a server and a client from scratch.
**Stack:** Python (MCP server, ecosystem is more mature), Java (MCP client).
**Status:** ⚪ Not Started
**Prerequisite:** Phase 2 exit criteria answered.

### Background
MCP is a standard protocol (like LSP but for AI) that defines how LLMs interact with external systems. It separates the AI host from the tools/data it uses. Claude Desktop, Cursor, and most modern AI IDEs use MCP.

**Architecture:**
```
[MCP Host: Claude/your app]
        ↕ MCP protocol (JSON-RPC over stdio or SSE)
[MCP Server: your Python server]
        ↕
[External systems: files, DBs, APIs]
```

**Three primitives to learn:**
- `Tools` — functions the LLM can call (like Phase 2 tool calling, but standardized)
- `Resources` — data the LLM can read (files, DB rows, API responses)
- `Prompts` — reusable prompt templates the server exposes

### Lessons

#### Lesson 7 — MCP Server (Python) `/phase3-mcp-server/`
**Teaches:**
- MCP server anatomy: tools, resources, prompts
- JSON-RPC protocol: how requests/responses are structured
- stdio transport: the simplest MCP transport (just stdin/stdout)
- How to test an MCP server without a client

**What to build:**
- MCP server with 3 tools: `read_file`, `list_directory`, `get_current_time`
- 1 resource: exposes `/Users/saurabh/ai-context/PROFILE.md` as a readable resource
- Test it manually by sending raw JSON-RPC to stdin

---

#### Lesson 8 — MCP Client (Java) `/phase3-mcp-client/`
**Teaches:**
- MCP client lifecycle: initialize → list tools → call tool → handle result
- How the client discovers what tools a server exposes
- Connecting an LLM to an MCP server (the host role)

**What to build:**
- Java MCP client using the MCP Java SDK
- Connect to the Python server from Lesson 7
- List available tools programmatically
- Build a simple chat loop where the LLM can use the MCP tools

---

### Phase 3 Exit Criteria
1. What is the difference between MCP Tools and MCP Resources?
2. What transport does stdio MCP use and why is it the simplest?
3. How does an MCP client discover what tools a server exposes?
4. How is MCP different from just implementing tool calling yourself (Phase 2)?

---

## Phase 4 — Capstone: Personal Knowledge Agent
**Goal:** Combine everything into one working system.
**Stack:** Java (orchestrator), Python (MCP server), Ollama `gemma4:12b` + `bge-m3`.
**Status:** ⚪ Not Started
**Prerequisite:** Phases 1-3 complete.

### What to build
A local agent that:
1. Reads your notes and documents via MCP Resources
2. Embeds them using `bge-m3` into a local vector store
3. Answers questions about your notes using RAG (retrieve relevant chunks → send to LLM)
4. Can create/update notes via MCP Tools
5. Maintains conversation memory using the summarization pattern from Phase 2
6. Loads your `PROFILE.md` and `SKILLS_GRAPH.json` as context on startup

### Architecture
```
[Java Orchestrator — Spring AI or plain Java]
    ↕ MCP client
[Python MCP Server]
    ├── Tools: read_note, write_note, search_notes
    ├── Resources: /ai-context/PROFILE.md, /notes/*.md
    └── Embeddings: bge-m3 via Ollama
         ↕
    [Local vector store — ChromaDB or in-memory FAISS]
```

### Why this is a good capstone
- Uses every concept from Phases 1-3
- Fully local — no cloud dependency, no cost
- Genuinely useful — you'll actually use this agent
- Demonstrates RAG, agents, MCP, embeddings, memory all working together

---

## Agent Instructions
> For any AI agent reading this file:

1. **Check `SKILLS_GRAPH.json`** at `/Users/saurabh/ai-context/SKILLS_GRAPH.json` before answering — don't explain things the learner already knows
2. **Check lesson status** in this file — don't re-teach completed lessons
3. **Follow dev/review modes** defined in `/Users/saurabh/ai-context/MODES.md`
4. **Never skip to frameworks** — if a phase hasn't been completed manually, don't introduce LangChain4j, Spring AI, or MCP SDK yet
5. **Use backend analogies** — this learner has 15 years of Java backend experience. Map AI concepts to things they already know (e.g. "context window is like a request scope", "embeddings are like a hash but for meaning")
6. **End every session** by proposing updates to `SKILLS_GRAPH.json` and `CHANGELOG.md`
7. **Preferred model for lessons:** `qwen2.5:4b` via Ollama unless the lesson specifically needs better reasoning, then `gemma4:12b`
8. **Code style:** minimal, no verbose implementations, comments only where they teach a concept

---

## Analogies Reference (use these when explaining concepts)

| AI Concept | Backend Analogy |
|---|---|
| Context window | HTTP request scope — exists only for the duration of the call |
| Token | A byte in a character encoding — not a character, not a word, a unit of the model's alphabet |
| Temperature | Jitter in a retry strategy — 0 is deterministic backoff, 1+ is randomized |
| Embeddings | A hash function that preserves semantic similarity instead of just uniqueness |
| Vector search | An index scan where the comparison operator is cosine similarity instead of `=` |
| RAG | A query that JOINs your prompt with a relevant document retrieved from a vector index |
| Agent tool call | An RPC — the LLM is the caller, your code is the server, JSON is the wire format |
| ReAct loop | A state machine: THINK → ACT → OBSERVE → repeat until terminal state |
| MCP | LSP (Language Server Protocol) but for AI tool integration |
| MCP Tools | REST endpoints the LLM can call, with a schema it can introspect |
| MCP Resources | Read-only data sources the LLM can fetch, like GET endpoints |
| Fine-tuning | Recompiling the model with new training data — expensive, permanent |
| RAG vs Fine-tuning | Runtime data injection (RAG) vs compile-time knowledge baking (fine-tuning) |

---

*Last updated: 2025-07-26 | Current phase: Phase 1 — LLM Fundamentals*
