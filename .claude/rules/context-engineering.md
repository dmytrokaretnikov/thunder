---
paths:
  - "CLAUDE.md"
---

# Context Engineering for CLAUDE.md

CLAUDE.md loads into context on every turn. Keep it lean — bloat gets actively discounted by the harness, and it burns tokens repeating things Claude already knows.

**Tar get: keep CLAUDE.md under ~60 real lines** (excluding blank lines).

## Include only
- Bash/build/test commands specific to this repo that Claude can't guess
- Code style or conventions that differ from language/framework defaults
- Repo etiquette: branch naming, PR conventions, commit format (once they exist)
- Architecture decisions specific to this project (once they exist)
- Dev environment quirks, required env vars, non-obvious setup steps
- Genuine gotchas — things that would surprise a competent Android/Kotlin developer

## Exclude
- Anything Claude can figure out by reading the code
- Standard Kotlin/Android/Compose conventions — Claude already knows these
- Pasted API docs — link to them instead
- Information that changes frequently (e.g. exact dependency versions — point at `gradle/libs.versions.toml` instead of restating numbers)
- "Write clean code" style platitudes

## When something feels CLAUDE.md-worthy but is procedural
If it's a multi-step workflow that only applies to specific tasks (not something needed on every turn), it belongs in a Skill under `.claude/skills/`, not in CLAUDE.md. CLAUDE.md is for always-relevant facts; Skills are for on-demand procedures, loaded only when Claude decides they're relevant.

Before adding anything to CLAUDE.md: would a senior Android engineer already know this, or figure it out by reading the code? If yes, don't add it.

Source: https://newsletter.thedigitalcreator.co/p/claude-skills-vs-claude-md-context-engineering
