package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Service for managing Todo items.
 *
 * ✅ CORRECTED VERSION - All CLAUDE.md violations fixed
 *
 * Changes made:
 * 1. Added 'final' keyword to class (CLAUDE.md Section 2)
 * 2. Replaced field injection with constructor injection (CLAUDE.md Section 1)
 * 3. Added @Transactional to all write operations (CLAUDE.md Section 2)
 * 4. Changed return types from entities to DTOs (CLAUDE.md Section 3)
 * 5. Replaced generic exceptions with specific exceptions
 */
@Service
public final class TodoService {  // ✅ FIX 1: Added 'final' keyword

    // ✅ FIX 2: Removed @Autowired annotations
    private final TodoRepository todoRepository;
    private final TodoMapper todoMapper;

    // ✅ FIX 2: Constructor injection instead of field injection
    public TodoService(TodoRepository todoRepository, TodoMapper todoMapper) {
        this.todoRepository = todoRepository;
        this.todoMapper = todoMapper;
    }

    /**
     * Create a new todo item.
     */
    @Transactional  // ✅ FIX 3: Added @Transactional for write operation
    public TodoDTO createTodo(CreateTodoRequest request) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(false);

        Todo saved = todoRepository.save(todo);
        return todoMapper.toDTO(saved);
    }

    /**
     * Update an existing todo item.
     */
    @Transactional  // ✅ FIX 3: Added @Transactional for write operation
    public TodoDTO updateTodo(Long id, UpdateTodoRequest request) {
        Todo todo = todoRepository.findById(id)
            .orElseThrow(() -> new TodoNotFoundException(id));  // ✅ FIX 5: Specific exception

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.isCompleted());

        Todo updated = todoRepository.save(todo);
        return todoMapper.toDTO(updated);
    }

    /**
     * Delete a todo item.
     */
    @Transactional  // ✅ FIX 3: Added @Transactional for write operation
    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }

    /**
     * Get todo by ID.
     */
    public TodoDTO getTodoById(Long id) {  // ✅ FIX 4: Returns DTO instead of entity
        return todoRepository.findById(id)
            .map(todoMapper::toDTO)
            .orElseThrow(() -> new TodoNotFoundException(id));  // ✅ FIX 5: Specific exception
    }

    /**
     * Get all todos.
     */
    public List<TodoDTO> getAllTodos() {  // ✅ FIX 4: Returns List<TodoDTO> instead of List<Todo>
        return todoRepository.findAll().stream()
            .map(todoMapper::toDTO)
            .toList();
    }

    /**
     * Toggle completion status.
     */
    @Transactional  // ✅ FIX 3: Added @Transactional for write operation
    public TodoDTO toggleCompletion(Long id) {
        Todo todo = todoRepository.findById(id)
            .orElseThrow(() -> new TodoNotFoundException(id));  // ✅ FIX 5: Specific exception

        todo.setCompleted(!todo.isCompleted());

        Todo updated = todoRepository.save(todo);
        return todoMapper.toDTO(updated);
    }
}

// Custom exception class (would normally be in separate file)
class TodoNotFoundException extends RuntimeException {
    public TodoNotFoundException(Long id) {
        super("Todo not found with id: " + id);
    }
}

// Stub classes for compilation (these would normally be in separate files)
class TodoRepository {
    public Todo save(Todo todo) { return todo; }
    public java.util.Optional<Todo> findById(Long id) { return java.util.Optional.empty(); }
    public void deleteById(Long id) {}
    public List<Todo> findAll() { return List.of(); }
}

class TodoMapper {
    public TodoDTO toDTO(Todo todo) { return new TodoDTO(1L, "test", false); }
}

class Todo {
    private String title;
    private String description;
    private boolean completed;

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public boolean isCompleted() { return completed; }
}

record TodoDTO(Long id, String title, boolean completed) {}
record CreateTodoRequest(String title, String description) {}
record UpdateTodoRequest(String title, String description, boolean completed) {}
