package edu.projects.cloudstorage.service;

import edu.projects.cloudstorage.model.FolderEntity;
import edu.projects.cloudstorage.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final FolderRepository folderRepository;

    public List<FolderEntity> getAllFoldersByUserId(Long userId) {
        return folderRepository.findByUserId(userId);
    }

    public List<FolderEntity> getRootFoldersByUserId(Long userId) {
        return folderRepository.findByUserIdAndParentIsNull(userId);
    }

    public List<FolderEntity> getSubFoldersByParentId(Long parentId) {
        Optional<FolderEntity> parent = folderRepository.findById(parentId);
        if (parent.isPresent()) {
            return folderRepository.findByParent(parent.get());
        }
        return List.of();
    }

    @Transactional
    public FolderEntity createFolder(Long userId, String name, Long parentId) {
        FolderEntity parent = parentId != null ? folderRepository.findById(parentId).orElse(null) : null;
        if (folderRepository.existsByUserIdAndNameAndParent(userId, name, parent)) {
            throw new IllegalArgumentException("Папка с таким именем уже существует в указанном месте");
        }

        FolderEntity folder = new FolderEntity();
        folder.setUserId(userId);
        folder.setName(name);
        folder.setParent(parent);
        folder.setCreateDateTime(LocalDateTime.now());

        return folderRepository.save(folder);
    }

    @Transactional
    public FolderEntity renameFolder(Long folderId, String newName) {
        Optional<FolderEntity> folderOpt = folderRepository.findById(folderId);
        if (folderOpt.isEmpty()) {
            throw new IllegalArgumentException("Папка не найдена");
        }

        FolderEntity folder = folderOpt.get();
        if (folderRepository.existsByUserIdAndNameAndParent(folder.getUserId(), newName, folder.getParent())) {
            throw new IllegalArgumentException("Папка с таким именем уже существует");
        }

        folder.setName(newName);
        return folderRepository.save(folder);
    }

    @Transactional
    public void deleteFolder(Long folderId) {
        if (!folderRepository.existsById(folderId)) {
            throw new IllegalArgumentException("Папка не найдена");
        }
        folderRepository.deleteById(folderId);
    }

    public Optional<FolderEntity> getFolderById(Long folderId) {
        return folderRepository.findById(folderId);
    }
}