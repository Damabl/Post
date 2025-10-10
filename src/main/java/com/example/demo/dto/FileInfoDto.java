package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileInfoDto {
    private String fileName;
    private String originalName;
    private String contentType;
    private Long size;
    private String downloadUrl;
    private String uploadDate;
}









