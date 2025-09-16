package com.example.demo.mapper;

import com.example.demo.dto.CreateTaskDto;
import com.example.demo.dto.TaskDto;
import com.example.demo.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    
    TaskDto toDto(Task task);
    
    @Mapping(target = "id", ignore = true)
    Task toEntity(CreateTaskDto createTaskDto);
    
    @Mapping(target = "id", ignore = true)
    void updateEntity(CreateTaskDto createTaskDto, @org.mapstruct.MappingTarget Task task);
}


