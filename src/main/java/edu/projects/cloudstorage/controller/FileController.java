package edu.projects.cloudstorage.controller;

import edu.projects.cloudstorage.exception.FileStorageException;
import edu.projects.cloudstorage.model.FileEntity;
import edu.projects.cloudstorage.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileEntity> uploadFile(
            @RequestParam Long userId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long folderId) {
        try {
            FileEntity savedFile = fileService.uploadFile(userId, file, folderId);
            return ResponseEntity.ok(savedFile);
        } catch (IOException e) {
            throw new FileStorageException("Ошибка загрузки файла: " + e.getMessage());
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id, @RequestParam Long userId) {
        try {
            Path filePath = fileService.getFilePath(id, userId);
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new FileStorageException("Файл не найден.");
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (IOException e) {
            throw new FileStorageException("Ошибка скачивания файла: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/rename")
    public ResponseEntity<FileEntity> renameFile(
            @PathVariable Long id,
            @RequestParam String newName,
            @RequestParam Long userId) {
        FileEntity renamedFile = fileService.renameFile(id, newName, userId);
        return ResponseEntity.ok(renamedFile);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id, @RequestParam Long userId) {
        try {
            fileService.deleteFile(id, userId);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            throw new FileStorageException("Ошибка удаления файла: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<FileEntity>> getFilesInFolder(
            @RequestParam Long userId,
            @RequestParam(required = false) Long folderId) {
        List<FileEntity> files = fileService.getFilesInFolder(userId, folderId);
        return ResponseEntity.ok(files);
    }

    @PutMapping("/{id}/move")
    public ResponseEntity<FileEntity> moveFile(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestParam Long newFolderId) throws IOException {
        FileEntity movedFile = fileService.moveFile(id, userId, newFolderId);
        return ResponseEntity.ok(movedFile);
    }
}