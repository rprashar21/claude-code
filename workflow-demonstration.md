# Code Review Workflow Demonstration

**Date:** 2026-01-11
**Purpose:** Document how CLAUDE.md, Skills, Agents, and Rules work together during code review

---

## Overview: How Everything Works Together

```
┌─────────────────────────────────────────────────────────────────┐
│                    CODE REVIEW REQUEST                          │
│          User: "Review TodoService.java"                        │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 1: CLAUDE.MD (Always Loaded - Foundation)                 │
├─────────────────────────────────────────────────────────────────┤
│ Location: /Users/rohitprashar/Downloads/demo/CLAUDE.md         │
│                                                                 │
│ Provides CRITICAL STANDARDS:                                   │
│ ✓ Constructor injection only (no @Autowired fields)            │
│ ✓ Service classes must be final                                │
│ ✓ @Transactional on write operations                           │
│ ✓ Use record types for DTOs                                    │
│ ✓ Never expose entities in controllers                         │
│                                                                 │
│ These are the "universal truths" for this project              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 2: CODE-REVIEW SKILL (Workflow Orchestrator)              │
├─────────────────────────────────────────────────────────────────┤
│ Location: .claude/skills/code-review/SKILL.md                  │
│                                                                 │
│ Orchestrates the review process:                               │
│ 1. Identify changes (git diff)                                 │
│ 2. Read modified files                                          │
│ 3. Check against CLAUDE.md standards ← USES CLAUDE.MD          │
│ 4. Invoke code-reviewer agent                                  │
│ 5. Security check                                              │
│ 6. Test coverage check                                         │
│ 7. Provide structured feedback                                 │
│                                                                 │
│ The skill knows to reference CLAUDE.md explicitly              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 3: CODE-REVIEWER AGENT (Expert Analysis)                  │
├─────────────────────────────────────────────────────────────────┤
│ Location: .claude/agents/code-reviewer.md                      │
│                                                                 │
│ Performs deep analysis:                                        │
│ • Reads TodoService.java                                       │
│ • Applies CLAUDE.md standards ← USES CLAUDE.MD                 │
│ • Checks Spring Boot best practices                            │
│ • Identifies security vulnerabilities                          │
│ • Reviews code quality                                         │
│ • Analyzes performance issues                                  │
│                                                                 │
│ Agent has instructions: "Check against CLAUDE.md standards"    │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ STEP 4: JAVA-STYLE.MD RULE (Automatic Enforcement)             │
├─────────────────────────────────────────────────────────────────┤
│ Location: .claude/rules/java-style.md                          │
│                                                                 │
│ Applies to: src/**/*.java (path match!)                        │
│                                                                 │
│ Automatically enforces:                                        │
│ ✓ Constructor injection pattern ← REFERENCES CLAUDE.MD         │
│ ✓ Final service classes ← REFERENCES CLAUDE.MD                 │
│ ✓ Record types for DTOs ← REFERENCES CLAUDE.MD                 │
│ ✓ @Transactional requirements ← REFERENCES CLAUDE.MD           │
│ ✓ Naming conventions                                           │
│                                                                 │
│ Rules amplify CLAUDE.md with specific examples                 │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│ RESULT: Comprehensive Code Review                              │
├─────────────────────────────────────────────────────────────────┤
│ All violations reference CLAUDE.md explicitly:                 │
│ • "Violates CLAUDE.md Section 1: Constructor injection"        │
│ • "Violates CLAUDE.md Section 2: Final service classes"        │
│ • "Violates CLAUDE.md Section 2: @Transactional required"      │
│                                                                 │
│ Every issue traced back to the source of truth                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Detailed Flow: How CLAUDE.md is Used

### 1. CLAUDE.md Defines the Standard

**File:** `/Users/rohitprashar/Downloads/demo/CLAUDE.md`

**Section 1: Dependency Injection**
```markdown
### 1. Dependency Injection

**✅ ALWAYS use constructor injection:**
```java
public TodoService(TodoRepository repository) { }
```

**❌ NEVER use field injection:**
```java
@Autowired
private TodoRepository repository;  // WRONG - causes circular dependencies
```
```

**Why this matters:**
- This is the **source of truth** for dependency injection
- Both skill and agent reference this
- Rules amplify this with more examples

---

### 2. Skill References CLAUDE.md

**File:** `.claude/skills/code-review/SKILL.md`

**Step 3 of the skill:**
```markdown
## Step 3: Check Against CLAUDE.md Standards

Verify all code follows critical standards defined in CLAUDE.md:

### ✅ Dependency Injection
- Constructor injection only
- No `@Autowired` on fields

### ✅ Service Layer
- Classes are `final`
- `@Transactional` on all write operations
```

**How it works:**
- Skill explicitly tells Claude to check CLAUDE.md
- Provides checklist of what to verify
- Ensures no standard is missed

---

### 3. Agent Applies CLAUDE.md Standards

**File:** `.claude/agents/code-reviewer.md`

**Agent instructions:**
```markdown
## 1. CLAUDE.md Standards Compliance

**Check EVERY file against critical standards in CLAUDE.md:**

### Dependency Injection
❌ **REJECT:** Field injection with `@Autowired`
✅ **REQUIRE:** Constructor injection only

**Bad:**
```java
@Autowired
private TodoRepository repository;
```

**Good:**
```java
public TodoService(TodoRepository repository) {
```
```

**How it works:**
- Agent has explicit instructions to check CLAUDE.md
- Knows what to reject vs what to require
- Provides examples matching CLAUDE.md

---

### 4. Rule Enforces CLAUDE.md Automatically

**File:** `.claude/rules/java-style.md`

**Frontmatter:**
```yaml
---
paths: "src/**/*.java"
---
```

**Rule content:**
```markdown
## Dependency Injection

### ✅ ALWAYS use constructor injection
[Same example as CLAUDE.md]

### ❌ NEVER use field injection
[Same example as CLAUDE.md]

**Why:** Field injection causes:
- Circular dependency issues
- Difficult testing
```

**How it works:**
- Automatically loaded when reviewing any `src/**/*.java` file
- Amplifies CLAUDE.md with detailed examples
- Path-specific enforcement

---

## The Chain of References

```
CLAUDE.md (Line 37-54)
    ↓ "Constructor injection only"
    │
    ├─→ code-review skill (Step 3)
    │   "Check against CLAUDE.md standards"
    │
    ├─→ code-reviewer agent (Section 1)
    │   "Check EVERY file against CLAUDE.md"
    │
    └─→ java-style.md rule (Section 1)
        "Following CLAUDE.md standard"
```

**Result:** One standard, enforced consistently across all mechanisms.

---

## Example: Finding a Violation

### Violation Found in TodoService.java

**Line 15-16:**
```java
@Autowired
private TodoRepository todoRepository;
```

### How Each Component Handles It

**1. CLAUDE.md says:**
```
❌ NEVER use field injection
```

**2. Skill checks:**
```
Step 3: Check Against CLAUDE.md Standards
✓ Dependency Injection: Constructor injection only
```

**3. Agent analyzes:**
```
❌ REJECT: Field injection with @Autowired
References CLAUDE.md Section 1
```

**4. Rule enforces:**
```
Applies to: src/**/*.java ✓ (path matches)
Violation: Field injection detected
Standard: CLAUDE.md dependency injection rule
```

### Final Output

```markdown
❌ **Critical (Line 15-16):** Field injection violates CLAUDE.md standards

**Current code:**
```java
@Autowired
private TodoRepository repository;
```

**Fix:** Use constructor injection per CLAUDE.md:
```java
private final TodoRepository repository;

public TodoService(TodoRepository repository) {
    this.repository = repository;
}
```

**Reason:** Field injection causes circular dependencies.
**Reference:** CLAUDE.md Section 1 - Dependency Injection
```

---

## Violations Found and How They Were Detected

### Issue 1: Missing 'final' keyword

**Detection Chain:**

1. **CLAUDE.md Section 2:** "Service classes must be `final`"
2. **Skill Step 3:** Checks "Classes are `final`"
3. **Agent Section 1:** "❌ REJECT: Non-final service classes"
4. **Rule:** "Service classes MUST be final"

**Result:** ❌ Violation at line 13

---

### Issue 2-3: Field Injection

**Detection Chain:**

1. **CLAUDE.md Section 1:** "NEVER use field injection"
2. **Skill Step 3:** Checks "Constructor injection only"
3. **Agent Section 1:** "❌ REJECT: Field injection with @Autowired"
4. **Rule:** "ALWAYS use constructor injection"

**Result:** ❌ Violations at lines 15, 18

---

### Issue 4-9: Missing @Transactional

**Detection Chain:**

1. **CLAUDE.md Section 2:** "@Transactional on all write operations"
2. **Skill Step 3:** Checks "@Transactional on all write operations"
3. **Agent Section 1:** "❌ REJECT: Missing @Transactional on write operations"
4. **Rule:** "ALWAYS use @Transactional on write operations"

**Result:** ❌ Violations at lines 24, 36, 51, 74

---

### Issue 7-8: Entity Exposure

**Detection Chain:**

1. **CLAUDE.md Section 3:** "Never expose entities in controllers"
2. **Skill Step 3:** Checks "No entities exposed (use DTOs)"
3. **Agent Section 1:** "❌ REJECT: Entities returned from controllers"
4. **Rule:** "NEVER expose entities in REST controllers"

**Result:** ❌ Violations at lines 59, 69

---

## Files Modified

### Created Files:

1. **CLAUDE.md** (replaced)
   - Location: `/Users/rohitprashar/Downloads/demo/CLAUDE.md`
   - Size: ~140 lines
   - Purpose: Lean, critical standards only

2. **code-review skill**
   - Location: `.claude/skills/code-review/SKILL.md`
   - Size: ~200 lines
   - Purpose: Orchestrate review workflow

3. **code-reviewer agent**
   - Location: `.claude/agents/code-reviewer.md`
   - Size: ~350 lines
   - Purpose: Expert Spring Boot reviewer

4. **java-style.md rule**
   - Location: `.claude/rules/java-style.md`
   - Size: ~450 lines
   - Purpose: Path-specific Java standards

5. **TodoService.java** (bad example)
   - Location: `src/main/java/com/example/demo/service/TodoService.java`
   - Purpose: Test case with 9 violations

6. **TodoService_CORRECTED.java** (fixed)
   - Location: `src/main/java/com/example/demo/service/TodoService_CORRECTED.java`
   - Purpose: Shows all fixes applied

---

## Key Insights

### 1. CLAUDE.md is the Foundation

**Always loaded** = Available to every skill, agent, and rule
- Keep it **lean** (only critical standards)
- Reference it **explicitly** in skills/agents
- Update it **rarely** (only project-wide changes)

### 2. Skills Orchestrate

**Workflow definition** = Step-by-step process
- Reference CLAUDE.md standards
- Invoke agents for specialized analysis
- Provide structured output format

### 3. Agents Specialize

**Deep expertise** = Domain-specific knowledge
- Apply CLAUDE.md standards in context
- Provide detailed analysis
- Reference standards explicitly in feedback

### 4. Rules Enforce Automatically

**Path-specific** = Triggered by file patterns
- Amplify CLAUDE.md with examples
- Enforce standards without manual invocation
- Provide immediate feedback

### 5. Everything References CLAUDE.md

**Single source of truth** = Consistency
- No conflicting standards
- Clear traceability
- Easy to update (change in one place)

---

## What Happens When You Update CLAUDE.md?

### Scenario: New Standard Added

**You add to CLAUDE.md:**
```markdown
### 5. Logging
- Never log passwords or API keys
- Use appropriate log levels
```

**Automatic propagation:**

1. **Next code review:**
   - ✅ Skill checks against new standard
   - ✅ Agent enforces new standard
   - ✅ Rules can reference new standard

2. **No other changes needed:**
   - Skills still reference "CLAUDE.md standards"
   - Agents still check "against CLAUDE.md"
   - New standard automatically applied

3. **Optionally enhance:**
   - Add specific examples to java-style.md rule
   - Update agent with common logging violations
   - Skill workflow already covers security checks

**This is the power of the architecture!**

---

## Summary: The Flow

```
User Request
    ↓
Load CLAUDE.md (always)
    ↓
Trigger code-review skill
    ↓
Skill orchestrates workflow
    ├─→ Read files
    ├─→ Check CLAUDE.md standards
    ├─→ Invoke code-reviewer agent
    │       ↓
    │   Agent applies CLAUDE.md standards
    │   Agent checks Spring Boot patterns
    │   Agent references java-style.md rule (auto-loaded)
    │       ↓
    │   Agent provides detailed feedback
    │
    └─→ Skill formats final output
            ↓
    Comprehensive review with CLAUDE.md references
```

**Every violation traces back to CLAUDE.md = Single source of truth**

---

## Next Steps

With this foundation, you can now:

1. **Add more skills** - test-generator, doc-updater, etc.
2. **Add more agents** - java-architect, test-specialist, etc.
3. **Add more rules** - controller-layer.md, repository-layer.md, etc.
4. **Expand CLAUDE.md** - As you discover project-wide standards

All will work together seamlessly because they all reference CLAUDE.md!

---

**End of Demonstration**
