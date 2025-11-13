package edu.projects.cloudstorage.repository;

import edu.projects.cloudstorage.model.FileEntity;
import edu.projects.cloudstorage.model.FolderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileEntity, Long> {
    List<FileEntity> findByUserIdAndFolder(Long userId, FolderEntity folder);
    Optional<FileEntity> findByUserIdAndFileNameAndFolder(Long userId, String fileName, FolderEntity folder);
    List<FileEntity> findByUserId(Long userId);
    List<FileEntity> findByFolder(FolderEntity folder);
}