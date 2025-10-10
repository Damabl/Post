package com.example.demo.service;

import com.example.demo.client.UserServiceClient;
import com.example.demo.dto.CreateTaskDto;
import com.example.demo.dto.FileInfoDto;
import com.example.demo.dto.TaskDto;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.Task;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.exception.UserServiceUnavailableException;
import com.example.demo.mapper.TaskMapper;
import com.example.demo.repository.TaskRepository;
import com.example.demo.service.FileMetadataService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserServiceClient userServiceClient;
    private final FileMetadataService fileMetadataService;
    
    public List<TaskDto> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::enrichTaskWithUser)
                .collect(Collectors.toList());
    }
    
    public TaskDto getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        return enrichTaskWithUser(task);
    }

    public Task getTaskEntityById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
    }
    
    public List<TaskDto> getTasksByUserId(Long userId) {
        return taskRepository.findByUserId(userId)
                .stream()
                .map(this::enrichTaskWithUser)
                .collect(Collectors.toList());
    }
    
    public TaskDto createTask(CreateTaskDto createTaskDto) {
        UserDto userDto = getUserByIdOrThrow(createTaskDto.getUserId());
        
        Task task = taskMapper.toEntity(createTaskDto);
        Task savedTask = taskRepository.save(task);
        
        return enrichTaskWithUserData(savedTask, userDto);
    }
    
    public TaskDto updateTask(Long id, CreateTaskDto createTaskDto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        
        UserDto userDto = getUserByIdOrThrow(createTaskDto.getUserId());
        
        taskMapper.updateEntity(createTaskDto, task);
        Task updatedTask = taskRepository.save(task);
        
        return enrichTaskWithUserData(updatedTask, userDto);
    }
    
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new RuntimeException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }
    

    private UserDto getUserByIdOrThrow(Long userId) {
        try {
            return userServiceClient.getUserById(userId);
        } catch (FeignException.NotFound e) {
            throw new UserNotFoundException(userId, e);
        } catch (FeignException.InternalServerError e) {
            log.error("User Service returned 500 error for user id {}: {}", userId, e.getMessage());
            throw new UserServiceUnavailableException("User Service is experiencing internal errors", e);
        } catch (FeignException.ServiceUnavailable e) {
            throw new UserServiceUnavailableException("User Service is temporarily unavailable", e);
        } catch (FeignException e) {
            log.error("Feign error when calling User Service for user id {}: {}", userId, e.getMessage());
            throw new UserServiceUnavailableException("Error communicating with User Service: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error when calling User Service for user id {}: {}", userId, e.getMessage(), e);
            throw new UserServiceUnavailableException("Unexpected error when calling User Service", e);
        }
    }
    

    private TaskDto enrichTaskWithUserData(Task task, UserDto userDto) {
        TaskDto taskDto = taskMapper.toDto(task);
        taskDto.setUser(userDto);
        taskDto.setAttachedFiles(fileMetadataService.getFilesByTaskId(task.getId()));
        return taskDto;
    }
    

    private TaskDto enrichTaskWithUser(Task task) {
        TaskDto taskDto = taskMapper.toDto(task);
        try {
            UserDto userDto = userServiceClient.getUserById(task.getUserId());
            taskDto.setUser(userDto);
        } catch (FeignException.NotFound e) {
            log.warn("User {} not found for task {}: {}", task.getUserId(), task.getId(), e.getMessage());
            taskDto.setUser(null);
        } catch (FeignException.InternalServerError e) {
            log.error("User Service returned 500 error for user id {} (task {}): {}", 
                     task.getUserId(), task.getId(), e.getMessage());
            taskDto.setUser(null);
        } catch (FeignException e) {
            log.warn("User Service communication error for user id {} (task {}): {}", 
                    task.getUserId(), task.getId(), e.getMessage());
            taskDto.setUser(null);
        } catch (Exception e) {
            log.error("Unexpected error when enriching task {} with user {}: {}", 
                     task.getId(), task.getUserId(), e.getMessage(), e);
            taskDto.setUser(null);
        }
        taskDto.setAttachedFiles(fileMetadataService.getFilesByTaskId(task.getId()));
        return taskDto;
    }
}


