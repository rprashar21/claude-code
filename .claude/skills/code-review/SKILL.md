---
name: code-review
description: Review code changes for quality, security, and Spring Boot best practices. Use when reviewing PRs or code changes.
allowed-tools: Read, Grep, Glob, Bash
---

# Code Review Workflow

This skill orchestrates a comprehensive code review process, checking against CLAUDE.md standards and Spring Boot best practices.

## Step 1: Identify Changes

Run `git diff` or `git diff <branch>` to see what changed.

For staged changes: `git diff --cached`
For specific branch: `git diff main...feature-branch`

## Step 2: Read Modified Files

Use the Read tool to examine all changed files.
Focus on:
- New files (completely new functionality)
- Modified files (changes to existing code)
- Deleted files (ensure no breaking changes)

## Step 3: Check Against CLAUDE.md Standards

Verify all code follows critical standards defined in CLAUDE.md:

### ✅ Dependency Injection
- Constructor injection only
- No `@Autowired` on fields

### ✅ Service Layer
- Classes are `final`
- `@Transactional` on all write operations
- No entities exposed (use DTOs)

### ✅ DTOs
- Use Java `record` types
- Never expose entities in controllers

### ✅ Repositories
- Extend `JpaRepository<Entity, ID>`
- Custom queries use `@Query`
- No business logic

## Step 4: Invoke code-reviewer Agent

Use the code-reviewer agent for deep Spring Boot analysis:
- Security vulnerabilities
- Performance issues
- Testing coverage
- Spring Boot best practices

The agent has access to CLAUDE.md and will apply all standards automatically.

## Step 5: Security Check

Look for these critical security issues:

**Exposed Secrets:**
- API keys, passwords, tokens in code
- Sensitive data in logs
- Hardcoded credentials

**Injection Vulnerabilities:**
- SQL injection (use parameterized queries)
- Command injection
- Path traversal

**Input Validation:**
- Missing `@Valid` annotations
- No sanitization of user input
- Missing size/range constraints

## Step 6: Test Coverage Check

Verify:
- **Unit tests** exist for new business logic
- **Controller tests** use `@WebMvcTest` + MockMvc
- **Repository tests** use `@DataJpaTest`
- **Edge cases** are covered
- **Error paths** are tested

## Step 7: Performance Check

Common Spring Boot performance issues:
- N+1 query problems (missing `@BatchSize`, `JOIN FETCH`)
- Missing database indexes
- Lazy loading issues
- Missing `@Transactional` boundaries

## Step 8: Provide Structured Feedback

Format the review as:

### ✅ Good Practices Found
List what was done well (reinforces good patterns)

### ❌ Critical Issues (Must Fix)
- Issue with file path and line number
- Code snippet showing the problem
- Explanation of why it's wrong (reference CLAUDE.md)
- Code snippet showing the fix

### ⚠️ Warnings (Should Fix)
- Non-critical issues
- Suggestions for improvement

### 💡 Enhancement Opportunities
- Optional improvements
- Best practices that could be applied

## Example Review Output

```markdown
## Code Review Results

### File: src/main/java/com/example/demo/service/TodoService.java

❌ **Critical (Line 15-18):** Field injection violates CLAUDE.md standards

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

**Reason:** Field injection causes circular dependencies and makes testing difficult.

---

❌ **Critical (Line 10):** Service class not final

**Fix:** Add `final` keyword:
```java
public final class TodoService {
```

**Reason:** CLAUDE.md requires service classes to be final.

---

⚠️ **Warning (Line 25):** Missing @Transactional on write operation

**Current code:**
```java
public TodoDTO updateTodo(Long id, TodoDTO dto) {
    // updates database
}
```

**Fix:**
```java
@Transactional
public TodoDTO updateTodo(Long id, TodoDTO dto) {
    // updates database
}
```

---

✅ **Good (Line 30-35):** Proper DTO usage - not exposing entities directly
```

## When to Use This Skill

- Reviewing Pull Requests
- Code quality checks before commit
- Architecture reviews
- Security audits
- Pre-merge validation

## Notes

- Always reference CLAUDE.md standards explicitly
- Provide specific line numbers
- Include code examples for fixes
- Explain WHY, not just WHAT
- Balance criticism with recognition of good practices
