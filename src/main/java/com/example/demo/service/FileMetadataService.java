package com.example.demo.service;

import com.example.demo.dto.FileInfoDto;
import com.example.demo.entity.FileMetadata;
import com.example.demo.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FileMetadataService {

    private final FileMetadataRepository fileMetadataRepository;
    private final FileStorageService fileStorageService;

    public FileMetadata saveFileMetadata(String uniqueFileName, String originalFileName, 
                                       String contentType, Long fileSize, Long taskId) {
        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setUniqueFilename(uniqueFileName);
        fileMetadata.setOriginalFilename(originalFileName);
        fileMetadata.setContentType(contentType);
        fileMetadata.setFileSize(fileSize);
        fileMetadata.setTaskId(taskId);
        fileMetadata.setUploadDate(LocalDateTime.now());
        fileMetadata.setCreatedAt(LocalDateTime.now());
        fileMetadata.setUpdatedAt(LocalDateTime.now());

        if (originalFileName != null && originalFileName.contains(".")) {
            fileMetadata.setExtension(originalFileName.substring(originalFileName.lastIndexOf(".")));
        }

        FileMetadata savedMetadata = fileMetadataRepository.save(fileMetadata);
        log.info("File metadata saved: {} for task {}", uniqueFileName, taskId);
        return savedMetadata;
    }

    public List<FileInfoDto> getFilesByTaskId(Long taskId) {
        List<FileMetadata> metadataList = fileMetadataRepository.findByTaskId(taskId);
        return metadataList.stream()
                .map(this::convertToFileInfoDto)
                .collect(Collectors.toList());
    }

    public Optional<FileMetadata> getFileMetadataByUniqueName(String uniqueFileName) {
        return fileMetadataRepository.findByUniqueFilename(uniqueFileName);
    }

    public void deleteFileMetadata(String uniqueFileName) {
        Optional<FileMetadata> metadata = fileMetadataRepository.findByUniqueFilename(uniqueFileName);
        if (metadata.isPresent()) {
            fileMetadataRepository.deleteByUniqueFilename(uniqueFileName);
            log.info("File metadata deleted: {}", uniqueFileName);
        }
    }

    public FileInfoDto convertToFileInfoDto(FileMetadata metadata) {
        FileInfoDto dto = new FileInfoDto();
        dto.setFileName(metadata.getUniqueFilename());
        dto.setOriginalName(metadata.getOriginalFilename());
        dto.setContentType(metadata.getContentType());
        dto.setSize(metadata.getFileSize());
        dto.setDownloadUrl(fileStorageService.getFileUrl(metadata.getUniqueFilename()));
        dto.setUploadDate(metadata.getUploadDate().toString());
        return dto;
    }
}









