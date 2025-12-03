package com.example.demo.service;

import com.example.demo.model.TodoItem;
import com.example.demo.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    
    @Autowired
    private TodoRepository todoRepository;
    
    public List<TodoItem> getAllTodos() {
        return todoRepository.findAll();
    }
    
    public List<TodoItem> getActiveTodos() {
        return todoRepository.findByCompleted(false);
    }
    
    public List<TodoItem> getCompletedTodos() {
        return todoRepository.findByCompleted(true);
    }
    
    public Optional<TodoItem> getTodoById(Long id) {
        return todoRepository.findById(id);
    }
    
    public TodoItem createTodo(TodoItem todo) {
        return todoRepository.save(todo);
    }
    
    public TodoItem updateTodo(Long id, TodoItem todoDetails) {
        return todoRepository.findById(id).map(todo -> {
            todo.setTitle(todoDetails.getTitle());
            todo.setDescription(todoDetails.getDescription());
            todo.setCompleted(todoDetails.isCompleted());
            return todoRepository.save(todo);
        }).orElse(null);
    }
    
    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }
    
    public void deleteAllTodos() {
        todoRepository.deleteAll();
    }
    
    public List<TodoItem> searchTodos(String keyword) {
        return todoRepository.findByTitleContainingIgnoreCase(keyword);
    }
}
