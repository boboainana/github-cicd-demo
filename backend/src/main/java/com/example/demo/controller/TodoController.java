package com.example.demo.controller;

import com.example.demo.model.TodoItem;
import com.example.demo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo API", description = "Todo Management API")
@CrossOrigin(origins = "*") // 允许前端跨域访问
public class TodoController {
    
    @Autowired
    private TodoService todoService;
    
    @GetMapping
    @Operation(summary = "Get all todos")
    public List<TodoItem> getAllTodos() {
        return todoService.getAllTodos();
    }
    
    @GetMapping("/active")
    @Operation(summary = "Get active todos")
    public List<TodoItem> getActiveTodos() {
        return todoService.getActiveTodos();
    }
    
    @GetMapping("/completed")
    @Operation(summary = "Get completed todos")
    public List<TodoItem> getCompletedTodos() {
        return todoService.getCompletedTodos();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get todo by ID")
    public ResponseEntity<TodoItem> getTodoById(@PathVariable Long id) {
        return todoService.getTodoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    @Operation(summary = "Create a new todo")
    public TodoItem createTodo(@Valid @RequestBody TodoItem todo) {
        return todoService.createTodo(todo);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update a todo")
    public ResponseEntity<TodoItem> updateTodo(@PathVariable Long id, @Valid @RequestBody TodoItem todoDetails) {
        TodoItem updatedTodo = todoService.updateTodo(id, todoDetails);
        return updatedTodo != null ? ResponseEntity.ok(updatedTodo) : ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a todo")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search todos by keyword")
    public List<TodoItem> searchTodos(@RequestParam String q) {
        return todoService.searchTodos(q);
    }
}

@RestController
@RequestMapping("/api")
@Tag(name = "System API", description = "System Information API")
class SystemController {
    
    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\": \"UP\", \"service\": \"GitHub CICD Backend\"}");
    }
    
    @GetMapping("/info")
    @Operation(summary = "System information")
    public ResponseEntity<String> info() {
        String info = String.format("{\"name\": \"GitHub CICD Backend\", \"version\": \"1.0.0\", \"java\": \"%s\", \"timestamp\": \"%s\"}",
                System.getProperty("java.version"), java.time.LocalDateTime.now());
        return ResponseEntity.ok(info);
    }
}
