package com.example.demo.controller;

import com.example.demo.dto.FileInfoDto;
import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.Task;
import com.example.demo.security.JwtUtils;
import com.example.demo.service.FileMetadataService;
import com.example.demo.service.FileStorageService;
import com.example.demo.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {

    private final FileStorageService fileStorageService;
    private final TaskService taskService;
    private final FileMetadataService fileMetadataService;
    private final JwtUtils jwtUtils;

    @PostMapping("/upload/{taskId}")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        try {
            String userId = jwtUtils.getUserIdFromToken(authentication);
            String username = jwtUtils.getUsernameFromToken(authentication);
            
            log.info("User {} (ID: {}) uploading file for task {}", username, userId, taskId);
            
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "File is empty"));
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "File size exceeds 5MB limit"));
            }

            Task task = taskService.getTaskEntityById(taskId);

            String uniqueFileName = fileStorageService.uploadFile(file, taskId.toString());
            
            FileMetadata metadata = fileMetadataService.saveFileMetadata(
                uniqueFileName,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                taskId
            );

            String downloadUrl = fileStorageService.getFileUrl(uniqueFileName);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "File uploaded successfully");
            response.put("uniqueFileName", uniqueFileName);
            response.put("downloadUrl", downloadUrl);
            response.put("originalFileName", file.getOriginalFilename());
            response.put("size", file.getSize());
            response.put("contentType", file.getContentType());
            response.put("metadataId", metadata.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error uploading file for task {}: {}", taskId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to upload file: " + e.getMessage()));
        }
    }

    @GetMapping("/download/{uniqueFileName:.+}")
    public ResponseEntity<InputStreamResource> downloadFile(
            @PathVariable String uniqueFileName,
            Authentication authentication) {
        
        try {
            Optional<FileMetadata> metadataOpt = fileMetadataService.getFileMetadataByUniqueName(uniqueFileName);
            if (metadataOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            FileMetadata metadata = metadataOpt.get();
            
            InputStream inputStream = fileStorageService.downloadFile(uniqueFileName, metadata.getTaskId().toString());
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                "attachment; filename=\"" + URLEncoder.encode(metadata.getOriginalFilename(), StandardCharsets.UTF_8) + "\"");
            headers.add(HttpHeaders.CONTENT_TYPE, metadata.getContentType());

            return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(inputStream));

        } catch (Exception e) {
            log.error("Error downloading file {}: {}", uniqueFileName, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{uniqueFileName:.+}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<Map<String, String>> deleteFile(@PathVariable String uniqueFileName, Authentication authentication) {
        try {
            String userId = jwtUtils.getUserIdFromToken(authentication);
            String username = jwtUtils.getUsernameFromToken(authentication);
            
            log.info("Admin {} (ID: {}) deleting file {}", username, userId, uniqueFileName);
            
            // Получаем метаданные файла из БД
            Optional<FileMetadata> metadataOpt = fileMetadataService.getFileMetadataByUniqueName(uniqueFileName);
            if (metadataOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            FileMetadata metadata = metadataOpt.get();
            
            // Удаляем файл из MinIO
            fileStorageService.deleteFile(uniqueFileName, metadata.getTaskId().toString());
            
            fileMetadataService.deleteFileMetadata(uniqueFileName);
            
            return ResponseEntity.ok(Map.of("message", "File deleted successfully"));

        } catch (Exception e) {
            log.error("Error deleting file {}: {}", uniqueFileName, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to delete file: " + e.getMessage()));
        }
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<FileInfoDto>> getFilesByTaskId(@PathVariable Long taskId, Authentication authentication) {
        try {
            String userId = jwtUtils.getUserIdFromToken(authentication);
            String username = jwtUtils.getUsernameFromToken(authentication);
            
            log.info("User {} (ID: {}) getting files for task {}", username, userId, taskId);
            
            List<FileInfoDto> files = fileMetadataService.getFilesByTaskId(taskId);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            log.error("Error getting files for task {}: {}", taskId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
