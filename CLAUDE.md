# CLAUDE.md — autokabala-listener

This file provides guidance for AI assistants (and developers) working in this repository.

## Project Overview

**autokabala-listener** is a listener service for AutoKabala (automated receipt/invoice processing).

- **Repository owner:** nirgo9116
- **Status:** Initial setup — no application source code exists yet
- **Last updated:** 2026-03-01

## Repository Status

This repository was initialized on 2026-02-12 and contains only this CLAUDE.md file. There is no tech stack, no source code, no test framework, and no linting configuration in place yet. This file should be updated as the project takes shape.

## Repository Structure

```
autokabala-listener/
└── CLAUDE.md          # This file — AI assistant and developer guidance
```

> Update this tree as the project grows.

## Git Conventions

### Branch Strategy

- Default branch: `master`
- AI/automated branches follow the pattern: `claude/<descriptor>-<session-id>`
  - Example: `claude/claude-md-mm7u9qgo46a0aiw2-7OCwH`
- Human feature branches should follow: `feature/<descriptor>`
- Always push with `git push -u origin <branch-name>`
- Never push to `master` directly — use feature or `claude/` branches

### Commit Messages

- Use imperative mood: "Add listener endpoint", not "Added listener endpoint"
- Be descriptive and explain *why*, not just *what*
- Reference relevant issue/task context when applicable

### Code Style

- To be determined once the tech stack is chosen and linting/formatting tools are configured.
- Update this section when a linter, formatter, or style guide is adopted.

## Getting Started

> **Note:** No build or run instructions are available yet. Update this section once the project scaffolding is in place.

## Testing

> **Note:** No test framework has been configured yet. Update this section when tests are added.

## Key Reminders for AI Assistants

1. **Read before writing.** Always read existing files before proposing changes.
2. **Minimal changes.** Only make changes that are directly requested or clearly necessary.
3. **No over-engineering.** Avoid adding features, abstractions, or "improvements" beyond what is asked.
4. **Security first.** Do not introduce command injection, XSS, SQL injection, or other OWASP Top 10 vulnerabilities.
5. **Branch discipline.** Develop on `claude/<descriptor>` branches; never push to `master` without explicit permission.
6. **Update this file.** When significant project structure, tooling, or conventions change, update CLAUDE.md to reflect the current state.
