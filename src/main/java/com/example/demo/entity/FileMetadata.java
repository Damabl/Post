package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "file_metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadata {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "unique_filename", nullable = false, unique = true)
    private String uniqueFilename; // SHA1 хэш для уникального имени
    
    @Column(name = "original_filename", nullable = false)
    private String originalFilename; // Оригинальное имя файла
    
    @Column(name = "content_type", nullable = false)
    private String contentType; // MIME тип
    
    @Column(name = "file_size", nullable = false)
    private Long fileSize; // Размер файла в байтах
    
    @Column(name = "extension")
    private String extension; // Расширение файла
    
    @Column(name = "task_id", nullable = false)
    private Long taskId; // ID задачи к которой прикреплен файл
    
    @Column(name = "upload_date", nullable = false)
    private LocalDateTime uploadDate; // Дата загрузки
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt; // Дата создания записи
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt; // Дата обновления записи
}









