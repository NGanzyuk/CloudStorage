package edu.projects.cloudstorage.service;

import edu.projects.cloudstorage.exception.FileStorageException;
import edu.projects.cloudstorage.model.FileEntity;
import edu.projects.cloudstorage.model.FolderEntity;
import edu.projects.cloudstorage.repository.FileRepository;
import edu.projects.cloudstorage.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FileService {
    private final FileRepository fileRepository;
    private final FolderRepository folderRepository;
    private static final String UPLOAD_DIR = "./uploads/";
    private static final long MAX_USER_STORAGE = 100 * 1024 * 1024;

    @Transactional
    public FileEntity uploadFile(Long userId, MultipartFile file, Long folderId) throws IOException {

        long currentSize = fileRepository.findByUserId(userId).stream().mapToLong(FileEntity::getFileSize).sum();
        if (currentSize + file.getSize() > MAX_USER_STORAGE) {
            throw new FileStorageException("Недостаточно места для хранения файла.");
        }


        FolderEntity folder = folderId != null ? folderRepository.findById(folderId).orElse(null) : null;
        if (folder != null && !folder.getUserId().equals(userId)) {
            throw new FileStorageException("Папка не принадлежит пользователю.");
        }


        if (fileRepository.findByUserIdAndFileNameAndFolder(userId, file.getOriginalFilename(), folder).isPresent()) {
            throw new FileStorageException("Файл с таким именем уже существует в этой папке.");
        }


        Path userDir = Paths.get(UPLOAD_DIR + userId);
        if (!Files.exists(userDir)) Files.createDirectories(userDir);
        Path folderPath = folder != null ? userDir.resolve(folder.getName()) : userDir;
        if (!Files.exists(folderPath)) Files.createDirectories(folderPath);


        Path filePath = folderPath.resolve(Objects.requireNonNull(file.getOriginalFilename()));
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);


        FileEntity fileEntity = new FileEntity();
        fileEntity.setUserId(userId);
        fileEntity.setFileName(file.getOriginalFilename());
        fileEntity.setFileSize(file.getSize());
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setFolder(folder);
        fileEntity.setCreateDateTime(LocalDateTime.now());
        return fileRepository.save(fileEntity);
    }

    @Transactional
    public void deleteFile(Long id, Long userId) throws IOException {
        FileEntity file = fileRepository.findById(id).orElseThrow(() -> new FileStorageException("Файл не найден."));
        if (!file.getUserId().equals(userId)) {
            throw new FileStorageException("Файл не принадлежит пользователю.");
        }
        Files.deleteIfExists(Paths.get(file.getFilePath()));
        fileRepository.delete(file);
    }

    @Transactional
    public FileEntity renameFile(Long id, String newName, Long userId) {
        FileEntity file = fileRepository.findById(id).orElseThrow(() -> new FileStorageException("Файл не найден."));
        if (!file.getUserId().equals(userId)) {
            throw new FileStorageException("Файл не принадлежит пользователю.");
        }


        if (fileRepository.findByUserIdAndFileNameAndFolder(userId, newName, file.getFolder()).isPresent()) {
            throw new FileStorageException("Файл с таким именем уже существует.");
        }
        Path oldPath = Paths.get(file.getFilePath());
        Path newPath = oldPath.getParent().resolve(newName);
        try {
            Files.move(oldPath, newPath);
        } catch (IOException e) {
            throw new FileStorageException("Ошибка переименования файла.");
        }
        file.setFileName(newName);
        file.setFilePath(newPath.toString());
        return fileRepository.save(file);
    }

    public List<FileEntity> getFilesInFolder(Long userId, Long folderId) {
        FolderEntity folder = folderId != null ? folderRepository.findById(folderId).orElse(null) : null;
        return fileRepository.findByUserIdAndFolder(userId, folder);
    }

    public Path getFilePath(Long id, Long userId) {
        FileEntity file = fileRepository.findById(id).orElseThrow(() -> new FileStorageException("Файл не найден."));
        if (!file.getUserId().equals(userId)) {
            throw new FileStorageException("Файл не принадлежит пользователю.");
        }
        return Paths.get(file.getFilePath());
    }

    @Transactional
    public FileEntity moveFile(Long id, Long userId, Long newFolderId) throws IOException {
        FileEntity file = fileRepository.findById(id).orElseThrow(() -> new FileStorageException("Файл не найден."));
        if (!file.getUserId().equals(userId)) {
            throw new FileStorageException("Файл не принадлежит пользователю.");
        }
        FolderEntity newFolder = folderRepository.findById(newFolderId).orElse(null);
        if (newFolder != null && !newFolder.getUserId().equals(userId)) {
            throw new FileStorageException("Новая папка не принадлежит пользователю.");
        }

        if (fileRepository.findByUserIdAndFileNameAndFolder(userId, file.getFileName(), newFolder).isPresent()) {
            throw new FileStorageException("Файл с таким именем уже существует в новой папке.");
        }

        Path oldPath = Paths.get(file.getFilePath());
        Path newFolderPath = newFolder != null ? Paths.get(UPLOAD_DIR + userId + "/" + newFolder.getName()) : Paths.get(UPLOAD_DIR + userId);
        if (!Files.exists(newFolderPath)) Files.createDirectories(newFolderPath);
        Path newPath = newFolderPath.resolve(file.getFileName());
        try {
            Files.move(oldPath, newPath);
        } catch (IOException e) {
            throw new FileStorageException("Ошибка перемещения файла.");
        }
        file.setFilePath(newPath.toString());
        file.setFolder(newFolder);
        return fileRepository.save(file);
    }
}
