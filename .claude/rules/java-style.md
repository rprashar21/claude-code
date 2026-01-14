---
paths: "src/**/*.java"
---

# Java Code Style Standards

These standards apply to all Java files in the project.
Violations of these rules will be caught during code review.

## Dependency Injection

### ✅ ALWAYS use constructor injection

**Correct:**
```java
@Service
public final class TodoService {
    private final TodoRepository repository;
    private final TodoMapper mapper;

    public TodoService(TodoRepository repository, TodoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
}
```

### ❌ NEVER use field injection

**Wrong:**
```java
@Service
public class TodoService {
    @Autowired  // WRONG - causes circular dependencies
    private TodoRepository repository;

    @Autowired  // WRONG - hard to test
    private TodoMapper mapper;
}
```

**Why:** Field injection causes:
- Circular dependency issues
- Difficult testing (can't inject mocks)
- Hidden dependencies
- Null pointer exceptions if not properly initialized

---

## Service Classes

### ✅ MUST be final

**Correct:**
```java
@Service
public final class TodoService {  // ✅ final keyword
    // ...
}
```

**Wrong:**
```java
@Service
public class TodoService {  // ❌ Missing final
    // ...
}
```

**Why:** Final classes prevent accidental inheritance and make code more maintainable.

---

## Transaction Management

### ✅ ALWAYS use @Transactional on write operations

**Correct:**
```java
@Service
public final class TodoService {

    @Transactional  // ✅ Required for database writes
    public TodoDTO createTodo(CreateTodoRequest request) {
        // ...
    }

    @Transactional  // ✅ Required for updates
    public TodoDTO updateTodo(Long id, UpdateTodoRequest request) {
        // ...
    }

    @Transactional  // ✅ Required for deletes
    public void deleteTodo(Long id) {
        // ...
    }

    // Read operations don't need @Transactional
    public TodoDTO findById(Long id) {
        // ...
    }
}
```

**Wrong:**
```java
public TodoDTO createTodo(CreateTodoRequest request) {  // ❌ Missing @Transactional
    // Database writes without transaction = data inconsistency
}
```

**Why:** Without @Transactional:
- No rollback on errors
- Data inconsistency possible
- Lost updates in concurrent scenarios

---

## DTOs (Data Transfer Objects)

### ✅ ALWAYS use record types

**Correct:**
```java
public record TodoDTO(
    Long id,
    String title,
    String description,
    boolean completed,
    Priority priority
) {}

public record CreateTodoRequest(
    @NotBlank String title,
    String description,
    Priority priority
) {}
```

**Wrong:**
```java
public class TodoDTO {  // ❌ Use record instead
    private Long id;
    private String title;
    // getters/setters...
}
```

**Why:** Records provide:
- Immutability by default
- Less boilerplate
- Clear intent (data carrier)
- Built-in equals/hashCode/toString

---

## Entity Exposure

### ❌ NEVER expose entities in REST controllers

**Wrong:**
```java
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @GetMapping("/{id}")
    public Todo getTodo(@PathVariable Long id) {  // ❌ Exposes JPA entity
        return todoService.findEntityById(id);
    }
}
```

**Correct:**
```java
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @GetMapping("/{id}")
    public TodoDTO getTodo(@PathVariable Long id) {  // ✅ Returns DTO
        return todoService.findById(id);
    }
}
```

**Why:** Exposing entities:
- Leaks database structure to API
- Can cause lazy loading exceptions
- Makes API changes difficult
- Security risk (exposes internal data)

---

## Naming Conventions

### Classes
- **PascalCase:** `TodoService`, `TodoController`, `CreateTodoRequest`
- Meaningful names: Avoid abbreviations except common ones (DTO, ID, URL, API)

### Methods
- **camelCase:** `findAllTodos()`, `createTodo()`, `updateTodoStatus()`
- Start with verb: `get`, `find`, `create`, `update`, `delete`, `validate`
- Boolean methods: `is`, `has`, `can`: `isCompleted()`, `hasDeadline()`

### Variables
- **camelCase:** `todoRepository`, `createdTodo`, `maxRetries`
- No single letters except loop counters (`i`, `j`, `k`)
- Descriptive names: `todo` not `t`, `request` not `req`

### Constants
- **UPPER_SNAKE_CASE:** `MAX_TITLE_LENGTH`, `DEFAULT_PAGE_SIZE`
- Always `static final`

**Example:**
```java
public final class TodoService {
    private static final int MAX_TITLE_LENGTH = 200;  // ✅ Constant

    private final TodoRepository todoRepository;  // ✅ camelCase

    public TodoDTO findById(Long id) {  // ✅ Method starts with verb
        return todoRepository.findById(id)  // ✅ Descriptive variable
            .map(todoMapper::toDTO)
            .orElseThrow(() -> new TodoNotFoundException(id));
    }
}
```

---

## Repository Interfaces

### ✅ Extend JpaRepository

**Correct:**
```java
public interface TodoRepository extends JpaRepository<Todo, Long> {

    @Query("SELECT t FROM Todo t WHERE t.completed = :completed")
    List<Todo> findByCompleted(boolean completed);

    @Query("SELECT t FROM Todo t WHERE t.priority = :priority ORDER BY t.dueDate")
    List<Todo> findByPriorityOrderedByDueDate(Priority priority);
}
```

**Wrong:**
```java
public class TodoRepository {  // ❌ Not an interface, not extending JpaRepository
    // Manual JDBC code...
}
```

### ✅ Custom queries use @Query

**Correct:**
```java
@Query("SELECT t FROM Todo t WHERE t.title LIKE %:keyword%")
List<Todo> searchByTitle(@Param("keyword") String keyword);
```

**Wrong:**
```java
// ❌ String concatenation = SQL injection risk
@Query("SELECT t FROM Todo t WHERE t.title LIKE %" + keyword + "%")
List<Todo> searchByTitle(String keyword);
```

### ❌ NO business logic in repositories

**Wrong:**
```java
public interface TodoRepository extends JpaRepository<Todo, Long> {
    default TodoDTO createAndReturnDTO(Todo todo) {  // ❌ Business logic in repo
        Todo saved = save(todo);
        return new TodoDTO(saved.getId(), saved.getTitle());
    }
}
```

**Why:** Repositories should only handle data access. Business logic belongs in services.

---

## Validation

### ✅ Use Bean Validation annotations

**Correct:**
```java
public record CreateTodoRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    String title,

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    String description,

    @NotNull(message = "Priority is required")
    Priority priority
) {}
```

### ✅ Validate in controllers with @Valid

**Correct:**
```java
@PostMapping
public ResponseEntity<TodoDTO> create(@Valid @RequestBody CreateTodoRequest request) {
    // @Valid triggers validation
    TodoDTO created = todoService.createTodo(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

---

## Exception Handling

### ✅ Use specific exception types

**Correct:**
```java
public class TodoNotFoundException extends RuntimeException {
    public TodoNotFoundException(Long id) {
        super("Todo not found with id: " + id);
    }
}

@Service
public final class TodoService {
    public TodoDTO findById(Long id) {
        return todoRepository.findById(id)
            .map(todoMapper::toDTO)
            .orElseThrow(() -> new TodoNotFoundException(id));  // ✅ Specific exception
    }
}
```

**Wrong:**
```java
public TodoDTO findById(Long id) {
    return todoRepository.findById(id)
        .map(todoMapper::toDTO)
        .orElseThrow(() -> new RuntimeException("Not found"));  // ❌ Generic exception
}
```

---

## Code Organization

### Package Structure
```
com.example.demo/
├── domain/              # JPA entities
├── repository/          # Spring Data repositories
├── service/             # Business logic
├── controller/          # REST endpoints
├── dto/                 # Request/response objects
├── mapper/              # Entity <-> DTO mappers
├── exception/           # Custom exceptions
└── config/              # Configuration classes
```

### Class Size
- Keep classes focused (Single Responsibility)
- Max ~300 lines per class
- Extract complex logic into helper methods/classes

### Method Size
- Max ~30 lines per method
- One level of abstraction per method
- Extract complex logic into private methods

---

## Formatting

### Indentation
- Use **4 spaces** (not tabs)
- Consistent across all files

### Line Length
- Max **120 characters** per line
- Break long lines for readability

### Braces
```java
// ✅ Correct
if (condition) {
    doSomething();
}

// ❌ Wrong
if (condition)
    doSomething();  // Always use braces
```

---

## Summary

**Critical Rules (Violations block merge):**
1. Constructor injection only (no @Autowired fields)
2. Service classes must be final
3. @Transactional on write operations
4. DTOs are records
5. Never expose entities in controllers
6. Repositories extend JpaRepository

**Code Quality Rules:**
- Meaningful names (no abbreviations)
- Proper validation with @Valid
- Specific exception types
- No business logic in repositories
- Single Responsibility Principle
