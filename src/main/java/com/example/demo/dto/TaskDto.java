package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDto {
    private Long id;
    private String title;
    private String description;
    private LocalDate deadlineDate;
    private Integer status;
    private String priority;
    private Long userId;
    private UserDto user; // Детали пользователя, назначенного на задачу
}

