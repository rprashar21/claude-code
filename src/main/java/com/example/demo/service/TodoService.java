package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service for managing Todo items.
 *
 * This is a SAMPLE file with intentional violations for testing code review workflow.
 */
@Service
public class TodoService {  // ❌ Violation 1: Missing 'final' keyword

    @Autowired  // ❌ Violation 2: Field injection instead of constructor injection
    private TodoRepository todoRepository;

    @Autowired  // ❌ Violation 3: Another field injection
    private TodoMapper todoMapper;

    /**
     * Create a new todo item.
     */
    public TodoDTO createTodo(CreateTodoRequest request) {  // ❌ Violation 4: Missing @Transactional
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
    public TodoDTO updateTodo(Long id, UpdateTodoRequest request) {  // ❌ Violation 5: Missing @Transactional
        Todo todo = todoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Todo not found"));  // ⚠️ Warning: Generic exception

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.isCompleted());

        Todo updated = todoRepository.save(todo);
        return todoMapper.toDTO(updated);
    }

    /**
     * Delete a todo item.
     */
    public void deleteTodo(Long id) {  // ❌ Violation 6: Missing @Transactional
        todoRepository.deleteById(id);
    }

    /**
     * Get todo by ID.
     */
    public Todo getTodoById(Long id) {  // ❌ Violation 7: Returning entity instead of DTO
        return todoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Not found"));  // ⚠️ Warning: Generic exception
    }

    /**
     * Get all todos.
     */
    public List<Todo> getAllTodos() {  // ❌ Violation 8: Returning entities instead of DTOs
        return todoRepository.findAll();
    }

    /**
     * Toggle completion status.
     */
    public TodoDTO toggleCompletion(Long id) {  // ❌ Violation 9: Missing @Transactional
        Todo todo = todoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Todo not found"));

        todo.setCompleted(!todo.isCompleted());

        Todo updated = todoRepository.save(todo);
        return todoMapper.toDTO(updated);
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
