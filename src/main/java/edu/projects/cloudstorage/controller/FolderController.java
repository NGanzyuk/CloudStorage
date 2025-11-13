package edu.projects.cloudstorage.controller;

import edu.projects.cloudstorage.model.FolderEntity;
import edu.projects.cloudstorage.service.FolderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FolderEntity>> getAllFoldersByUserId(@PathVariable Long userId) {
        List<FolderEntity> folders = folderService.getAllFoldersByUserId(userId);
        return ResponseEntity.ok(folders);
    }

    @GetMapping("/root/{userId}")
    public ResponseEntity<List<FolderEntity>> getRootFoldersByUserId(@PathVariable Long userId) {
        List<FolderEntity> folders = folderService.getRootFoldersByUserId(userId);
        return ResponseEntity.ok(folders);
    }

    @GetMapping("/{folderId}/subfolders")
    public ResponseEntity<List<FolderEntity>> getSubFoldersByParentId(@PathVariable Long folderId) {
        List<FolderEntity> folders = folderService.getSubFoldersByParentId(folderId);
        return ResponseEntity.ok(folders);
    }

    @GetMapping("/{folderId}")
    public ResponseEntity<FolderEntity> getFolderById(@PathVariable Long folderId) {
        Optional<FolderEntity> folder = folderService.getFolderById(folderId);
        return folder.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<FolderEntity> createFolder(@RequestParam Long userId, @RequestParam String name, @RequestParam(required = false) Long parentId) {
        try {
            FolderEntity folder = folderService.createFolder(userId, name, parentId);
            return ResponseEntity.ok(folder);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{folderId}/rename")
    public ResponseEntity<FolderEntity> renameFolder(@PathVariable Long folderId, @RequestParam String newName) {
        try {
            FolderEntity folder = folderService.renameFolder(folderId, newName);
            return ResponseEntity.ok(folder);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{folderId}")
    public ResponseEntity<Void> deleteFolder(@PathVariable Long folderId) {
        try {
            folderService.deleteFolder(folderId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
