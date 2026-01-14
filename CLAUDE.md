# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Purpose

Spring Boot 4.0.1 todo application for learning Claude CLI features (Skills, Hooks, Agents, MCP).
Focus is on mastering Claude Code development process, not application complexity.

## Critical Build Commands

```bash
./gradlew build              # Build and test
./gradlew bootRun            # Run application (http://localhost:8080)
./gradlew test               # Run all tests
./gradlew test --tests "ClassName"  # Single test class
./gradlew clean              # Clean build artifacts
```

## Architecture

**Layered Architecture:**
- `controller/` → REST endpoints, validation
- `service/` → Business logic, @Transactional
- `repository/` → Data access (Spring Data JPA)
- `domain/` → JPA entities
- `dto/` → Request/response objects (use records)

**Technology Stack:**
- Spring Boot 4.0.1, Java 17
- H2 in-memory database
- Lombok, MapStruct
- JUnit 5

## Critical Standards (Prevent Bugs)

### 1. Dependency Injection

**✅ ALWAYS use constructor injection:**
```java
public class TodoService {
    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }
}
```

**❌ NEVER use field injection:**
```java
@Autowired
private TodoRepository repository;  // WRONG - causes circular dependencies
```

### 2. Service Layer

- **Classes must be `final`**
- **Use `@Transactional` on all write operations** (create, update, delete)
- Never expose entities directly (always use DTOs)

Example:
```java
@Service
public final class TodoService {  // ✅ final

    @Transactional  // ✅ Required for writes
    public TodoDTO createTodo(CreateTodoRequest request) {
        // ...
    }
}
```

### 3. DTOs

**✅ Use Java `record` types for immutable DTOs:**
```java
public record TodoDTO(Long id, String title, boolean completed) {}
```

**❌ Never expose entities in REST controllers:**
```java
@GetMapping("/{id}")
public Todo getTodo(@PathVariable Long id) {  // WRONG - exposes entity
    return todoService.findById(id);
}
```

### 4. Repositories

- Extend `JpaRepository<Entity, ID>`
- Keep custom queries in repository interfaces using `@Query`
- No business logic in repositories

## Common Blockers

### MapStruct Not Generating Code?

**Problem:** MapStruct mapper interfaces not generating implementation classes

**Solution:**
1. Ensure `annotationProcessor` is in build.gradle dependencies:
   ```gradle
   annotationProcessor 'org.mapstruct:mapstruct-processor:1.5.5.Final'
   ```
2. Run `./gradlew clean build`
3. Check `build/generated/sources/annotationProcessor/` for generated classes

### H2 Console Not Accessible?

**Setup:**
- Enable in `application.properties`: `spring.h2.console.enabled=true`
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

### Tests Failing After Adding JPA Entities?

**Solution:** Use appropriate test slices:
- `@DataJpaTest` for repository tests (lightweight, H2 only)
- `@WebMvcTest` for controller tests (no database)
- `@SpringBootTest` only for integration tests (full context, slower)

## Testing Strategy

- **Service:** Unit tests with Mockito
- **Controller:** `@WebMvcTest` with MockMvc
- **Repository:** `@DataJpaTest` with H2
- **Integration:** `@SpringBootTest` sparingly
- **Coverage Goal:** 80%+

## Claude Code Configuration

This project uses Claude Code features:

- **Skills** (`.claude/skills/`) - Custom automation workflows
- **Agents** (`.claude/agents/`) - Specialized review agents
- **Rules** (`.claude/rules/`) - Path-specific coding standards
- **Hooks** (`.claude/hooks/`) - Auto-formatting, validation

See `project-specific-details.md` for comprehensive documentation.