import json
import re
from datetime import date
from pathlib import Path

CONTEXT_DIR = Path("/Users/saurabh/ai-context/")


def read_context_file(path: str) -> str:
    """Reads a context file. path is relative to CONTEXT_DIR."""
    file_path = CONTEXT_DIR / path
    if not file_path.exists():
        return f"Error: {path} not found in {CONTEXT_DIR}"
    return file_path.read_text()


def update_skills(updates: dict) -> str:
    """
    Updates specific keys in SKILLS_GRAPH.json.

    Args:
        updates: flat dict of skill paths to new values.
                 e.g. {"ai_specializations.llm_api_calls": "Completed",
                        "phase_progress.phase1_llm_basics": "Completed"}
    Returns:
        Confirmation message.
    """
    file_path = CONTEXT_DIR / "SKILLS_GRAPH.json"
    graph = json.loads(file_path.read_text())
    graph["last_updated"] = str(date.today())

    changed = []
    for key_path, value in updates.items():
        keys = key_path.split(".")
        node = graph
        for k in keys[:-1]:
            node = node.setdefault(k, {})
        old = node.get(keys[-1], "N/A")
        node[keys[-1]] = value
        changed.append(f"  {key_path}: {old} → {value}")

    file_path.write_text(json.dumps(graph, indent=2))
    _log_changelog(f"Updated SKILLS_GRAPH.json:\n" + "\n".join(changed))
    return "Skills updated:\n" + "\n".join(changed)


def update_profile_section(section_header: str, new_content: str) -> str:
    """
    Replaces the content of a ## section in PROFILE.md.

    Args:
        section_header: exact header text without ##, e.g. "AI Learning Progress"
        new_content: the new markdown content for that section (no header line)
    Returns:
        Confirmation message.
    """
    file_path = CONTEXT_DIR / "PROFILE.md"
    content = file_path.read_text()

    # Match from ## section_header to the next ## or end of file
    pattern = rf"(## {re.escape(section_header)}\n).*?(?=\n## |\Z)"
    replacement = rf"\g<1>{new_content.strip()}"
    new_content_full, count = re.subn(pattern, replacement, content, flags=re.DOTALL)

    if count == 0:
        return f"Error: section '## {section_header}' not found in PROFILE.md"

    file_path.write_text(new_content_full)
    _log_changelog(f"Updated '## {section_header}' in PROFILE.md")
    return f"Updated '## {section_header}' in PROFILE.md"


def log_session(summary: str) -> str:
    """Appends a dated session summary to CHANGELOG.md."""
    _log_changelog(summary)
    return f"Session logged to CHANGELOG.md"


def load_full_context() -> str:
    """
    Returns the full context as a single string suitable for use as a system prompt.
    Use this to inject context into any LLM call.
    """
    parts = []
    for filename in ["PROFILE.md", "SKILLS_GRAPH.json", "MODES.md"]:
        content = read_context_file(filename)
        parts.append(f"=== {filename} ===\n{content}")
    return "\n\n".join(parts)


def _log_changelog(entry: str):
    log_path = CONTEXT_DIR / "CHANGELOG.md"
    with open(log_path, "a") as f:
        f.write(f"\n## [{date.today()}]\n{entry}\n")


if __name__ == "__main__":
    # Smoke test
    print(load_full_context())
