package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BackendApplicationTests {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void contextLoads() {
        // 确保应用上下文加载成功
    }
    
    @Test
    void healthCheckShouldReturnOk() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/api/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }
    
    @Test
    void infoEndpointShouldReturnInfo() {
        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/api/info", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("GitHub CICD Backend");
    }
}

package com.example.demo.controller;

import com.example.demo.model.TodoItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoControllerIntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    private String baseUrl;
    
    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/todos";
    }
    
    @Test
    void testCreateAndGetTodo() {
        // 创建新的 Todo
        TodoItem newTodo = new TodoItem();
        newTodo.setTitle("Test Todo");
        newTodo.setDescription("Test Description");
        newTodo.setCompleted(false);
        
        ResponseEntity<TodoItem> createResponse = restTemplate.postForEntity(
            baseUrl, newTodo, TodoItem.class);
        
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().getId()).isNotNull();
        assertThat(createResponse.getBody().getTitle()).isEqualTo("Test Todo");
        
        // 获取 Todo 列表
        ResponseEntity<List> getResponse = restTemplate.getForEntity(
            baseUrl, List.class);
        
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().size()).isGreaterThan(0);
    }
    
    @Test
    void testUpdateTodo() {
        // 先创建一个 Todo
        TodoItem todo = new TodoItem();
        todo.setTitle("Original Title");
        todo.setCompleted(false);
        
        ResponseEntity<TodoItem> createResponse = restTemplate.postForEntity(
            baseUrl, todo, TodoItem.class);
        TodoItem createdTodo = createResponse.getBody();
        
        // 更新 Todo
        createdTodo.setTitle("Updated Title");
        createdTodo.setCompleted(true);
        
        ResponseEntity<TodoItem> updateResponse = restTemplate.exchange(
            baseUrl + "/" + createdTodo.getId(),
            HttpMethod.PUT,
            new HttpEntity<>(createdTodo),
            TodoItem.class);
        
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateResponse.getBody()).isNotNull();
        assertThat(updateResponse.getBody().getTitle()).isEqualTo("Updated Title");
        assertThat(updateResponse.getBody().isCompleted()).isTrue();
    }
    
    @Test
    void testDeleteTodo() {
        // 先创建一个 Todo
        TodoItem todo = new TodoItem();
        todo.setTitle("Todo to Delete");
        
        ResponseEntity<TodoItem> createResponse = restTemplate.postForEntity(
            baseUrl, todo, TodoItem.class);
        TodoItem createdTodo = createResponse.getBody();
        
        // 删除 Todo
        restTemplate.delete(baseUrl + "/" + createdTodo.getId());
        
        // 验证 Todo 已删除
        ResponseEntity<TodoItem> getResponse = restTemplate.getForEntity(
            baseUrl + "/" + createdTodo.getId(), TodoItem.class);
        
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
