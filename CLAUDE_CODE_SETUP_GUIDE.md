# Claude Code Setup Guide - Complete Reference

**Version:** 1.0
**Last Updated:** 2026-01-11
**Purpose:** Step-by-step guide to set up Claude Code features in any project

---

## Table of Contents

1. [Introduction](#introduction)
2. [Architecture Overview](#architecture-overview)
3. [Core Concepts](#core-concepts)
4. [Step-by-Step Setup](#step-by-step-setup)
5. [CLAUDE.md Best Practices](#claudemd-best-practices)
6. [Creating Your First Skill](#creating-your-first-skill)
7. [Creating Custom Agents](#creating-custom-agents)
8. [Project Rules](#project-rules)
9. [Hooks Setup](#hooks-setup)
10. [Common Patterns](#common-patterns)
11. [Troubleshooting](#troubleshooting)
12. [Real-World Example](#real-world-example)

---

## Introduction

### What is Claude Code?

Claude Code is an AI-powered development assistant with advanced features:
- **Skills** - Custom workflows for common tasks
- **Agents** - Specialized AI assistants with specific expertise
- **Rules** - Path-specific coding standards
- **Hooks** - Automation scripts that run during development
- **MCP** - Model Context Protocol for external integrations

### Why Use Claude Code Features?

**Without Claude Code features:**
- Repeat instructions every conversation
- Inconsistent code quality
- Manual enforcement of standards
- No automation

**With Claude Code features:**
- Standards applied automatically
- Consistent code quality
- Automated workflows
- Self-documenting project

---

## Architecture Overview

### The Four Pillars

```
┌─────────────────────────────────────────────────────┐
│                    CLAUDE.md                        │
│         (Single Source of Truth)                    │
│   - Always loaded in every conversation             │
│   - Defines critical project standards              │
│   - Keep it LEAN (100-150 lines max)                │
└─────────────────────────────────────────────────────┘
                         │
           ┌─────────────┼─────────────┬─────────────┐
           │             │             │             │
           ▼             ▼             ▼             ▼
    ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
    │ Skills   │  │ Agents   │  │ Rules    │  │ Hooks    │
    │          │  │          │  │          │  │          │
    │ Workflow │  │ Expertise│  │ Auto-    │  │ Auto-    │
    │ Logic    │  │ & Domain │  │ Enforce  │  │ mation   │
    └──────────┘  └──────────┘  └──────────┘  └──────────┘
```

### How They Work Together

1. **CLAUDE.md** defines "Constructor injection is required"
2. **Skill** orchestrates code review workflow
3. **Agent** applies the constructor injection standard during review
4. **Rule** automatically enforces it for all Java files
5. **Hook** runs linter to verify compliance after edits

**Result:** One standard, enforced consistently everywhere.

---

## Core Concepts

### 1. CLAUDE.md - The Foundation

**Purpose:** Single source of truth for project standards
**Location:** `.claude/CLAUDE.md` or `./CLAUDE.md`
**Loaded:** Automatically in every conversation
**Size:** Keep under 150 lines (token efficiency!)

**What to Include:**
- ✅ Critical standards that prevent bugs
- ✅ Common blockers and their solutions
- ✅ Essential build commands
- ✅ Architecture overview

**What NOT to Include:**
- ❌ Detailed API documentation (use separate file)
- ❌ Comprehensive workflows (use skills)
- ❌ Generic best practices (use rules)
- ❌ Full project documentation

**Key Insight:** CLAUDE.md is expensive (loaded every time). Keep it lean!

---

### 2. Skills - Workflow Automation

**Purpose:** Define HOW to do specific tasks
**Location:** `.claude/skills/skill-name/SKILL.md`
**Loaded:** Only when invoked or matched by description
**Format:** Markdown with YAML frontmatter

**Structure:**
```markdown
---
name: skill-name
description: When Claude should use this skill
allowed-tools: Read, Write, Edit, Grep, Glob, Bash
---

# Skill Instructions

Step-by-step workflow goes here
```

**Use Cases:**
- Code review workflows
- Test generation
- CRUD generation
- Documentation updates
- PR creation

**Key Insight:** Skills orchestrate, they don't duplicate standards.

---

### 3. Agents - Specialized Expertise

**Purpose:** Deep domain knowledge in specific areas
**Location:** `.claude/agents/agent-name.md`
**Loaded:** When invoked by skill or user
**Format:** Markdown with YAML frontmatter

**Structure:**
```markdown
---
name: agent-name
description: When to use this agent
tools: Read, Grep, Glob, Bash
model: sonnet|haiku|opus
permissionMode: default|acceptEdits|plan
---

You are an expert in [domain]...
```

**Use Cases:**
- Code review expert
- Test specialist
- Architecture reviewer
- Security auditor
- Performance optimizer

**Key Insight:** Agents apply CLAUDE.md standards in their domain.

---

### 4. Rules - Automatic Enforcement

**Purpose:** Path-specific coding standards
**Location:** `.claude/rules/rule-name.md`
**Loaded:** Automatically when path matches
**Format:** Markdown with YAML frontmatter

**Structure:**
```markdown
---
paths: "src/**/*.java"
---

# Standards for Java files

Detailed examples and enforcement rules
```

**Use Cases:**
- Language-specific standards (Java, TypeScript, Python)
- Layer-specific rules (controller/, service/)
- File type conventions (DTOs, entities)

**Key Insight:** Rules amplify CLAUDE.md with detailed examples.

---

### 5. Hooks - Automation Scripts

**Purpose:** Run scripts at specific lifecycle points
**Location:** `.claude/hooks/` + `.claude/settings.json`
**Triggered:** Automatically based on events
**Format:** Shell scripts, Python scripts, etc.

**Common Hooks:**
- `PostToolUse` - After file edits (auto-format)
- `PreToolUse` - Before tool execution (validation)
- `UserPromptSubmit` - Before processing user request
- `SessionStart` - When session begins

**Key Insight:** Hooks provide deterministic automation.

---

## Step-by-Step Setup

### Phase 1: Create Directory Structure

```bash
mkdir -p .claude/skills
mkdir -p .claude/agents
mkdir -p .claude/rules
mkdir -p .claude/hooks
```

Result:
```
.claude/
├── skills/
├── agents/
├── rules/
└── hooks/
```

---

### Phase 2: Initialize CLAUDE.md

**Option A: Use `/init` command**
```bash
# In Claude Code conversation:
> /init
```
This auto-generates CLAUDE.md by analyzing your project.

**Option B: Create manually**
```bash
touch .claude/CLAUDE.md
```

**Template:**
```markdown
# CLAUDE.md

This file provides guidance to Claude Code when working with code in this repository.

## Project Purpose
[Brief description - 1-2 sentences]

## Critical Build Commands
```bash
npm run build
npm test
```

## Critical Standards (Prevent Bugs)

### 1. [Standard Name]
✅ DO: [example]
❌ DON'T: [example]

### 2. [Standard Name]
✅ DO: [example]
❌ DON'T: [example]

## Common Blockers

### [Problem]
**Solution:** [fix]

## Testing Strategy
[Brief overview]
```

**Size Target:** 100-150 lines max

---

### Phase 3: Create Your First Skill

**Example: Code Review Skill**

Create file: `.claude/skills/code-review/SKILL.md`

```markdown
---
name: code-review
description: Review code changes for quality and standards. Use when reviewing PRs or code.
allowed-tools: Read, Grep, Glob, Bash
---

# Code Review Workflow

## Step 1: Identify Changes
Run `git diff` to see what changed.

## Step 2: Read Files
Use Read tool to examine changed files.

## Step 3: Check CLAUDE.md Standards
Verify code follows all standards in CLAUDE.md.

## Step 4: Security Check
Look for:
- Exposed secrets
- SQL injection
- Missing validation

## Step 5: Provide Feedback
Format as:
- ✅ Good practices
- ❌ Issues (with line numbers and fixes)
- ⚠️ Warnings
```

**Test it:**
```bash
> "Review the changes in UserService.java"
```

---

### Phase 4: Create Custom Agent

**Example: Code Reviewer Agent**

Create file: `.claude/agents/code-reviewer.md`

```markdown
---
name: code-reviewer
description: Expert code reviewer for [your tech stack]. Use for detailed code analysis.
tools: Read, Grep, Glob, Bash
model: sonnet
---

You are a senior [language/framework] code reviewer.

## Review Focus

1. **CLAUDE.md Standards**
   Check every file against CLAUDE.md standards.

2. **Best Practices**
   [Framework-specific patterns]

3. **Security**
   - [Common vulnerabilities]

4. **Performance**
   - [Common issues]

## Output Format

**File: path/to/file**

❌ **Critical (Line X):** [issue]
**Fix:** [solution]
**Reason:** [why, reference CLAUDE.md]
```

**Test it:**
```bash
> "Use code-reviewer agent to review UserService.java"
```

---

### Phase 5: Add Project Rules

**Example: Language-Specific Rule**

Create file: `.claude/rules/java-style.md` (or your language)

```markdown
---
paths: "src/**/*.java"
---

# Java Code Standards

## Dependency Injection

✅ **CORRECT:**
```java
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

❌ **WRONG:**
```java
@Autowired
private UserRepository repository;
```

**Why:** Field injection causes circular dependencies.
**Reference:** CLAUDE.md Section 1
```

Rules are automatically applied when path matches!

---

## CLAUDE.md Best Practices

### The Golden Rules

1. **Keep It Lean** - 100-150 lines maximum
2. **Only Critical Standards** - Things that prevent bugs
3. **Provide Examples** - Show ✅ correct and ❌ wrong
4. **Document Blockers** - Common issues with solutions
5. **Reference It Everywhere** - Skills, agents, rules should cite it

### What Makes a Good Standard?

**Good Standard (Include in CLAUDE.md):**
```markdown
### Dependency Injection
✅ Constructor injection only
❌ Never use field injection (@Autowired on fields)

**Why:** Prevents circular dependencies and enables testing.
```

**Bad Standard (Too Generic, Exclude):**
```markdown
### Code Quality
- Write clean code
- Use meaningful names
- Add comments
```

### Template Structure

```markdown
# CLAUDE.md

## Project Purpose
[1-2 sentence description]

## Critical Build Commands
[Essential commands only: build, test, run]

## Architecture
[Layered structure, key patterns]

## Critical Standards (Prevent Bugs)

### 1. [Standard Name]
✅ DO: [concrete example]
❌ DON'T: [concrete example]
**Why:** [reason]

### 2. [Standard Name]
[Same format]

## Common Blockers

### [Problem Title]
**Problem:** [description]
**Solution:** [concrete fix]

## Testing Strategy
[Brief: unit, integration, coverage goal]

## Claude Code Configuration
- Skills: `.claude/skills/`
- Agents: `.claude/agents/`
- Rules: `.claude/rules/`

See [project-details.md] for comprehensive documentation.
```

---

## Creating Your First Skill

### Skill Anatomy

```markdown
---
# Required fields
name: my-skill
description: Clear description of when to use this skill

# Optional fields
allowed-tools: Read, Write, Edit, Grep, Glob, Bash
model: sonnet|haiku|opus
context: fork  # Run in isolated context
agent: agent-name  # Use specific agent
user-invocable: true|false  # Show in slash menu
---

# Skill Title

## Overview
[What this skill does]

## Workflow

### Step 1: [Action]
[Instructions]

### Step 2: [Action]
[Instructions]

## Output Format
[How to structure the results]
```

### Progressive Disclosure Pattern

For complex skills, use multiple files:

```
.claude/skills/my-skill/
├── SKILL.md          # Main workflow (< 500 lines)
├── TEMPLATES.md      # Code templates
├── EXAMPLES.md       # Usage examples
└── scripts/
    └── helper.py     # Utility scripts
```

Reference in SKILL.md:
```markdown
For templates, see [TEMPLATES.md](TEMPLATES.md)
For examples, see [EXAMPLES.md](EXAMPLES.md)
```

### Common Skill Patterns

**1. Code Generation Skill**
```markdown
---
name: generate-api
description: Generate REST API endpoint with all layers
---

# API Generator

1. Gather requirements (endpoint path, methods, model)
2. Create entity with JPA annotations
3. Create repository interface
4. Create service interface + impl
5. Create controller with endpoints
6. Generate unit tests
7. Update CLAUDE.md with new API
```

**2. Review Skill**
```markdown
---
name: review-code
description: Comprehensive code review
---

# Code Review

1. Read changed files
2. Check CLAUDE.md standards
3. Invoke code-reviewer agent
4. Check security
5. Verify tests
6. Format feedback
```

**3. Documentation Skill**
```markdown
---
name: update-docs
description: Update documentation after code changes
---

# Documentation Updater

1. Scan for new/changed APIs
2. Extract method signatures
3. Update CLAUDE.md API section
4. Update README if needed
5. Generate examples
```

---

## Creating Custom Agents

### Agent Design Principles

1. **Focused Expertise** - One domain per agent
2. **References CLAUDE.md** - Always check standards
3. **Provides Examples** - Show good vs bad code
4. **Explains Why** - Don't just say what's wrong

### Agent Template

```markdown
---
name: my-agent
description: Expert in [domain]. Use when [situation].
tools: Read, Grep, Glob, Bash
model: sonnet  # sonnet (balanced) | haiku (fast) | opus (deep)
permissionMode: default  # or acceptEdits, plan, etc.
---

You are a [role] with [X] years of experience in [domain].

## Core Responsibilities

1. **CLAUDE.md Compliance**
   Check all code against CLAUDE.md standards.

2. **Domain Expertise**
   [Specific knowledge this agent has]

3. **Common Issues**
   [What to look for]

## Review Process

### Check 1: [Aspect]
✅ Look for: [good patterns]
❌ Flag: [bad patterns]

### Check 2: [Aspect]
[Same format]

## Output Format

**File: path/to/file**

❌ **Critical (Line X):** [issue]
**Current:** ```code```
**Fix:** ```code```
**Reason:** [why, cite CLAUDE.md]
```

### Agent Permission Modes

```yaml
permissionMode: default        # Standard prompts
permissionMode: acceptEdits    # Auto-approve file edits
permissionMode: plan           # Read-only exploration
permissionMode: dontAsk        # Auto-deny (read-only with allowed tools)
permissionMode: bypassPermissions  # Skip all checks
```

### Multi-Agent Workflows

Agents can coordinate:

```markdown
---
name: architecture-review
description: Comprehensive architecture review using multiple agents
context: fork
---

# Architecture Review

## Phase 1: Parallel Analysis
- java-architect agent: Review layer separation
- security-agent: Check vulnerabilities
- performance-agent: Identify bottlenecks

## Phase 2: Synthesis
- Review all agent outputs
- Identify conflicts
- Create unified recommendations
```

---

## Project Rules

### Rule Structure

```markdown
---
paths: "pattern/**/*.ext"
---

# Rule Title

Standards for files matching this path.

## Pattern 1
✅ DO: [example]
❌ DON'T: [example]
**Why:** [reason]
**Reference:** CLAUDE.md Section X
```

### Path Patterns

```yaml
paths: "**/*.ts"                    # All TypeScript files
paths: "src/**/*.java"              # All Java in src/
paths: "{src,lib}/**/*.ts"          # Multiple roots
paths: "src/**/controller/*.java"   # Controllers only
```

### Common Rules

**Language-Specific:**
- `java-style.md` → `src/**/*.java`
- `typescript-style.md` → `src/**/*.{ts,tsx}`
- `python-style.md` → `**/*.py`

**Layer-Specific:**
- `controller-layer.md` → `**/controller/**/*.java`
- `service-layer.md` → `**/service/**/*.java`
- `repository-layer.md` → `**/repository/**/*.java`

**File-Type Specific:**
- `dto-conventions.md` → `**/dto/**/*.java`
- `entity-conventions.md` → `**/domain/**/*.java`

### Rules vs CLAUDE.md

**CLAUDE.md:** Universal standards (small, lean)
**Rules:** Detailed examples and path-specific enforcement (can be larger)

---

## Hooks Setup

### Hook Configuration

Create `.claude/settings.json`:

```json
{
  "hooks": {
    "PostToolUse": [
      {
        "matcher": "Edit|Write",
        "hooks": [
          {
            "type": "command",
            "command": "python3 .claude/hooks/auto-format.py",
            "timeout": 30
          }
        ]
      }
    ],
    "PreToolUse": [
      {
        "matcher": "Bash",
        "hooks": [
          {
            "type": "command",
            "command": ".claude/hooks/validate-command.sh"
          }
        ]
      }
    ]
  }
}
```

### Hook Events

| Event | When | Use Case |
|-------|------|----------|
| `PostToolUse` | After tool completes | Auto-format, linting |
| `PreToolUse` | Before tool runs | Validation, safety checks |
| `UserPromptSubmit` | User sends message | Add context, validate |
| `SessionStart` | Session begins | Setup, load context |
| `Stop` | Claude finishes | Quality gates |

### Auto-Format Hook Example

`.claude/hooks/auto-format.py`:
```python
#!/usr/bin/env python3
import json, sys, subprocess

# Read hook input from stdin
input_data = json.load(sys.stdin)
file_path = input_data.get("tool_input", {}).get("file_path", "")

if file_path and file_path.endswith(".java"):
    # Run formatter
    subprocess.run(["./gradlew", "spotlessApply"], check=False)

sys.exit(0)  # Exit 0 = success
```

Make executable:
```bash
chmod +x .claude/hooks/auto-format.py
```

### Hook Exit Codes

- **Exit 0:** Success
- **Exit 2:** Blocking error (stops the tool)
- **Other:** Non-blocking error (logs warning)

---

## Common Patterns

### Pattern 1: Feature Development Workflow

```markdown
# Skill: full-feature

1. Use entity-generator skill → Create domain model
2. Use test-generator skill → Create tests
3. Run tests → Verify passing
4. Use doc-updater skill → Update docs
5. Use code-review skill → Review quality
6. Use pr-creator skill → Create PR
```

### Pattern 2: PR Review Workflow

```markdown
# Skill: pr-review

1. Fetch PR changes (gh CLI or git diff)
2. code-reviewer agent → Detailed analysis
3. security-agent → Security audit
4. test-coverage agent → Verify tests
5. Compile results → Structured feedback
6. Comment on PR or return summary
```

### Pattern 3: Automated Quality Gates

```markdown
# Hook: Stop (before completion)

Check:
✓ All tests pass
✓ Code coverage > 80%
✓ No security vulnerabilities
✓ CLAUDE.md standards met

If any fail → Block completion
```

---

## Troubleshooting

### Issue: CLAUDE.md Not Being Applied

**Problem:** Standards in CLAUDE.md aren't enforced
**Cause:** CLAUDE.md is too large or not in right location
**Solution:**
1. Check location: `.claude/CLAUDE.md` or `./CLAUDE.md`
2. Reduce size to < 150 lines
3. Verify critical standards are clearly marked

---

### Issue: Skill Not Triggering

**Problem:** Claude doesn't use your skill
**Cause:** Description doesn't match use case
**Solution:**
1. Improve description with trigger keywords
2. Test: "What skills are available?"
3. Explicitly invoke: "Use [skill-name] to..."

---

### Issue: Agent Not Loading

**Problem:** Agent not found or not working
**Cause:** Syntax error in frontmatter or wrong location
**Solution:**
1. Check YAML frontmatter syntax
2. Verify location: `.claude/agents/agent-name.md`
3. Test: "What agents are available?"

---

### Issue: Rules Not Enforcing

**Problem:** Path-specific rules not applied
**Cause:** Path pattern doesn't match
**Solution:**
1. Check path pattern in frontmatter
2. Use glob patterns correctly
3. Test with actual file paths

---

### Issue: Hook Not Running

**Problem:** Hook script doesn't execute
**Cause:** Not executable or syntax error
**Solution:**
1. Make executable: `chmod +x .claude/hooks/script.sh`
2. Test manually: `.claude/hooks/script.sh`
3. Check `.claude/settings.json` syntax

---

## Real-World Example

### Spring Boot Project Setup

**1. CLAUDE.md**
```markdown
# CLAUDE.md

## Critical Standards

### 1. Dependency Injection
✅ Constructor injection only
❌ Never @Autowired on fields

### 2. Service Layer
- Classes must be final
- @Transactional on write operations
```

**2. Skill: spring-crud**
```markdown
---
name: spring-crud
description: Generate Spring Boot CRUD layers
---

1. Create entity with JPA annotations
2. Create repository extending JpaRepository
3. Create service (interface + impl, final class)
4. Create controller with REST endpoints
5. Create DTOs (use records)
6. Generate tests
7. Update CLAUDE.md
```

**3. Agent: code-reviewer**
```markdown
---
name: code-reviewer
description: Spring Boot code review expert
---

Check:
- CLAUDE.md compliance (constructor injection, final, @Transactional)
- Spring Boot patterns
- Security (SQL injection, exposed secrets)
```

**4. Rule: java-style.md**
```markdown
---
paths: "src/**/*.java"
---

## Constructor Injection
[Examples from CLAUDE.md]
```

**5. Hook: auto-format**
```json
{
  "hooks": {
    "PostToolUse": [{
      "matcher": "Edit|Write",
      "hooks": [{
        "type": "command",
        "command": "./gradlew spotlessApply"
      }]
    }]
  }
}
```

**Result:**
- Every file follows CLAUDE.md standards
- Code review catches violations
- Auto-formatting on save
- Consistent quality

---

## Quick Reference Card

### File Locations

```
.claude/
├── CLAUDE.md          # Core standards (100-150 lines)
├── settings.json      # Hooks configuration
├── skills/
│   └── [name]/
│       └── SKILL.md   # Workflow definitions
├── agents/
│   └── [name].md      # Specialized expertise
├── rules/
│   └── [name].md      # Path-specific standards
└── hooks/
    └── [script]       # Automation scripts
```

### Commands

```bash
# Initialize
> /init

# Check what's available
> "What skills are available?"
> "What agents are available?"

# Use explicitly
> "Use code-review skill"
> "Use code-reviewer agent to review UserService.java"

# Check configuration
> /mcp
> /context
> /cost
```

### Priority Order

1. **CLAUDE.md** - Always loaded, highest priority
2. **Skills** - Invoked when needed
3. **Agents** - Specialized analysis
4. **Rules** - Auto-applied by path
5. **Hooks** - Auto-run on events

---

## Key Takeaways

### The Architecture

```
CLAUDE.md (Foundation)
    ↓ Referenced by
Skills (Workflow) + Agents (Expertise) + Rules (Enforcement) + Hooks (Automation)
    ↓ Result
Consistent, high-quality code
```

### Golden Rules

1. **CLAUDE.md is expensive** - Keep it lean (< 150 lines)
2. **One source of truth** - Everything references CLAUDE.md
3. **Progressive disclosure** - Details in skills/agents/rules
4. **Path-specific rules** - Auto-enforcement without invocation
5. **Hooks for automation** - Deterministic behavior

### Success Formula

```
Lean CLAUDE.md
+ Well-designed skills
+ Expert agents
+ Smart rules
+ Helpful hooks
= High-quality, consistent codebase
```

---

## Next Steps

1. **Start small:** Create CLAUDE.md with 3-5 critical standards
2. **Add one skill:** Code review or CRUD generation
3. **Create one agent:** Code reviewer for your stack
4. **Add language rule:** Standards for your primary language
5. **Test it:** Review some code and iterate
6. **Add hooks:** Auto-formatting as first hook
7. **Expand gradually:** More skills, agents, rules as needed

---

## Resources

### Documentation
- Full demo: `workflow-demonstration.md`
- Quick reference: `CHANGES_SUMMARY.md`
- This guide: `CLAUDE_CODE_SETUP_GUIDE.md`

### Example Files
- `.claude/skills/code-review/SKILL.md`
- `.claude/agents/code-reviewer.md`
- `.claude/rules/java-style.md`
- `CLAUDE.md`

---

**End of Guide**

This guide should help you set up Claude Code features in any project. Start with CLAUDE.md, add one skill, iterate based on your needs.
