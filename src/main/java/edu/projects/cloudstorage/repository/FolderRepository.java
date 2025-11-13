package edu.projects.cloudstorage.repository;

import edu.projects.cloudstorage.model.FolderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<FolderEntity, Long> {

    List<FolderEntity> findByUserId(Long userId);

    List<FolderEntity> findByUserIdAndParentIsNull(Long userId);

    List<FolderEntity> findByParent(FolderEntity parent);

    Optional<FolderEntity> findByUserIdAndNameAndParent(Long userId, String name, FolderEntity parent);

    boolean existsByUserIdAndNameAndParent(Long userId, String name, FolderEntity parent);
}