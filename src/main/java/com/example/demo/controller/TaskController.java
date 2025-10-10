package com.example.demo.controller;

import com.example.demo.dto.CreateTaskDto;
import com.example.demo.dto.TaskDto;
import com.example.demo.security.JwtUtils;
import com.example.demo.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
public class TaskController {
    
    private final TaskService taskService;
    private final JwtUtils jwtUtils;
    
    @GetMapping("/all")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<List<TaskDto>> getAllTasks(Authentication authentication) {
        log.info("Admin {} requested all tasks", jwtUtils.getUsernameFromToken(authentication));
        List<TaskDto> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id, Authentication authentication) {
        String userId = jwtUtils.getUserIdFromToken(authentication);
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("User {} (ID: {}) requested task {}", username, userId, id);
        
        TaskDto task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }
    
    @GetMapping("/my-tasks")
    public ResponseEntity<List<TaskDto>> getMyTasks(Authentication authentication) {
        String keycloakUserId = jwtUtils.getUserIdFromToken(authentication);
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("User {} (Keycloak ID: {}) requested their tasks", username, keycloakUserId);
        
        List<TaskDto> tasks = List.of();
        
        log.warn("My-tasks endpoint needs user mapping implementation. Username: {}", username);
        
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskDto>> getTasksByUserId(@PathVariable Long userId, Authentication authentication) {
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("User {} requested tasks for user ID {}", username, userId);
        
        List<TaskDto> tasks = taskService.getTasksByUserId(userId);
        return ResponseEntity.ok(tasks);
    }
    
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody CreateTaskDto createTaskDto, Authentication authentication) {
        String keycloakUserId = jwtUtils.getUserIdFromToken(authentication);
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("User {} (Keycloak ID: {}) creating new task: {}", username, keycloakUserId, createTaskDto.getTitle());
        
        if (createTaskDto.getUserId() == null) {
            log.error("UserId is required for task creation");
            return ResponseEntity.badRequest().build();
        }
        
        TaskDto task = taskService.createTask(createTaskDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @RequestBody CreateTaskDto createTaskDto, Authentication authentication) {
        String userId = jwtUtils.getUserIdFromToken(authentication);
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("User {} (ID: {}) updating task {}", username, userId, id);
        
        TaskDto task = taskService.updateTask(id, createTaskDto);
        return ResponseEntity.ok(task);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Authentication authentication) {
        String userId = jwtUtils.getUserIdFromToken(authentication);
        String username = jwtUtils.getUsernameFromToken(authentication);
        
        log.info("Admin {} (ID: {}) deleting task {}", username, userId, id);
        
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}







