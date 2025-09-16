package com.example.demo.service;

import com.example.demo.client.UserServiceClient;
import com.example.demo.dto.CreateTaskDto;
import com.example.demo.dto.TaskDto;
import com.example.demo.dto.UserDto;
import com.example.demo.entity.Task;
import com.example.demo.mapper.TaskMapper;
import com.example.demo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserServiceClient userServiceClient;
    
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
    
    public List<TaskDto> getTasksByUserId(Long userId) {
        return taskRepository.findByUserId(userId)
                .stream()
                .map(this::enrichTaskWithUser)
                .collect(Collectors.toList());
    }
    
    public TaskDto createTask(CreateTaskDto createTaskDto) {
        Task task = taskMapper.toEntity(createTaskDto);
        Task savedTask = taskRepository.save(task);
        return enrichTaskWithUser(savedTask);
    }
    
    public TaskDto updateTask(Long id, CreateTaskDto createTaskDto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        taskMapper.updateEntity(createTaskDto, task);
        Task updatedTask = taskRepository.save(task);
        return enrichTaskWithUser(updatedTask);
    }
    
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new RuntimeException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }
    
    private TaskDto enrichTaskWithUser(Task task) {
        TaskDto taskDto = taskMapper.toDto(task);
        try {
            UserDto userDto = userServiceClient.getUserById(task.getUserId());
            taskDto.setUser(userDto);
        } catch (Exception e) {
        }
        return taskDto;
    }
}


