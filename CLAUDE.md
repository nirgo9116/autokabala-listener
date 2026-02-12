# CLAUDE.md — autokabala-listener

This file provides guidance for AI assistants (and developers) working in this repository.

## Project Overview

**autokabala-listener** is a listener service for AutoKabala (automated receipt/invoice processing). The project is currently in its initial setup phase with no source code yet.

## Repository Status

This repository was newly initialized and does not yet contain application code. This CLAUDE.md should be updated as the project takes shape.

## Development Conventions

### Branch Strategy

- Feature branches should follow the pattern `claude/<descriptor>` or `feature/<descriptor>`.
- The default development branch is determined by the repository settings.
- Always push with `git push -u origin <branch-name>`.

### Commit Messages

- Use clear, descriptive commit messages.
- Prefer imperative mood (e.g., "Add listener endpoint" not "Added listener endpoint").

### Code Style

- To be determined once the tech stack is chosen and linting/formatting tools are configured.

## Getting Started

> **Note:** No build or run instructions are available yet. Update this section once the project scaffolding is in place.

## Testing

> **Note:** No test framework has been configured yet. Update this section when tests are added.

## Project Structure

```
autokabala-listener/
├── CLAUDE.md          # This file — AI assistant guidance
└── (no other files yet)
```

> Update this tree as the project grows.

## Key Reminders for AI Assistants

1. **Read before writing.** Always read existing files before proposing changes.
2. **Minimal changes.** Only make changes that are directly requested or clearly necessary.
3. **No over-engineering.** Avoid adding features, abstractions, or "improvements" beyond what is asked.
4. **Security first.** Do not introduce command injection, XSS, SQL injection, or other OWASP Top 10 vulnerabilities.
5. **Update this file.** When significant project structure, tooling, or conventions change, update CLAUDE.md to reflect the current state.
