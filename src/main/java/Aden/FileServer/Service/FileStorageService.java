package Aden.FileServer.Service;

import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import Aden.FileServer.DTO.FileInfo;
import Aden.FileServer.Repository.UserRepository;

import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import java.net.MalformedURLException;
import org.springframework.util.StringUtils;

@Service
public class FileStorageService {

    private final Path root;

    private final EncryptionService encryptionService;
    private final UserRepository userRepository;
    
    public FileStorageService(@Value("${app.upload-dir}") String uploadDir, EncryptionService encryptionService, UserRepository userRepository) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.encryptionService = encryptionService;
        this.userRepository = userRepository;
        try {
            Files.createDirectories(this.root);
        } catch (Exception e) {
            throw new RuntimeException("Could not create upload directory: " + this.root, e);
        }
    }

    public String save(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String name = file.getOriginalFilename();

        if (name == null) {
            name = "file";
        }

        String original = StringUtils.cleanPath(name);

        // Prevent path traversal
        if (original.contains("..")) {
            throw new IllegalArgumentException("Invalid file name");
        }

        String storedName = UUID.randomUUID() + "_" + original;

        Path target = root.resolve(storedName).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }

        return storedName;
        }

        public List<FileInfo> listAll() {
            try (Stream<Path> paths = Files.list(root)) {
            return paths
                    .filter(Files::isRegularFile)
                    .map(p -> {
                        String storedName = p.getFileName().toString();

                        // Because stored as UUID_originalName, we can guess original name:
                        String originalGuess = storedName;
                        int underscore = storedName.indexOf('_');
                        if (underscore >= 0 && underscore < storedName.length() - 1) {
                            originalGuess = storedName.substring(underscore + 1);
                        }

                        long size = 0L;
                        Instant lastModified = Instant.EPOCH;

                        try {
                            size = Files.size(p);
                            FileTime ft = Files.getLastModifiedTime(p);
                            lastModified = ft.toInstant();
                        } catch (IOException ignored) {}

                        return new FileInfo(storedName, originalGuess, size, lastModified);
                    })
                    .sorted(Comparator.comparing(FileInfo::lastModified).reversed())
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Failed to list uploaded files", e);
            }
    }

    public Resource loadAsResource(String storedName) {
        if (storedName == null || storedName.isBlank()) {
            throw new IllegalArgumentException("Missing file name");
        }
        if (storedName.contains("..")) {
            throw new IllegalArgumentException("Invalid file name");
        }

        Path file = root.resolve(storedName).normalize();
        if (!file.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        try {
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new RuntimeException("File not found: " + storedName);
        } catch (MalformedURLException e) {
            throw new RuntimeException("File not found: " + storedName, e);
        }
    }

    public Resource loadUserResource(String email, String storedName) {
        if (email == null || email.isBlank()) 
            throw new IllegalArgumentException("Missing user email");
        
        if (storedName == null || storedName.isBlank()) 
            throw new IllegalArgumentException("Missing file name");

        if (storedName.contains("..")) 
            throw new IllegalArgumentException("Invalid file name");

        Path userDir = root.resolve(folderForEmail(email)).normalize();
        Path file = userDir.resolve(storedName).normalize();

        if (!file.startsWith(userDir)) throw new IllegalArgumentException("Invalid file path");

        try {
            // get user's key
            String key = userRepository.findByUserInfoEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getUserInfo().getEncryptionKey();

            // read and decrypt
            byte[] encryptedBytes = Files.readAllBytes(file);
            byte[] decryptedBytes = encryptionService.decrypt(encryptedBytes, key);

            return new ByteArrayResource(decryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("File not found or decryption failed", e);
        }
    }

    private String folderForEmail(String email) {
        String normalized = email.trim().toLowerCase();
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(normalized.getBytes(StandardCharsets.UTF_8));
    }

    public void ensureUserFolder(String email) {
        Path dir = root.resolve(folderForEmail(email)).normalize();
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException("Could not create user folder", e);
        }
    }

    public String saveToUserFolder(String email, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is empty");

        String original = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "file" : file.getOriginalFilename()
        );
        if (original.contains("..")) throw new IllegalArgumentException("Invalid file name");

        String storedName = java.util.UUID.randomUUID() + "_" + original;

        Path userDir = root.resolve(folderForEmail(email)).normalize();
        try {
            Files.createDirectories(userDir);
        } catch (Exception e) {
            throw new RuntimeException("Could not create user folder", e);
        }

        Path target = userDir.resolve(storedName).normalize();
        if (!target.startsWith(userDir)) throw new IllegalArgumentException("Invalid file path");

        try {
            // get user's key
            String key = userRepository.findByUserInfoEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getUserInfo().getEncryptionKey();

            // encrypt before saving
            byte[] fileBytes = file.getBytes();
            byte[] encryptedBytes = encryptionService.encrypt(fileBytes, key);
            Files.write(target, encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }

        return storedName;
    }

    public List<FileInfo> listUserFiles(String email) {
        String folder = folderForEmail(email);
        Path userDir = root.resolve(folder).normalize();

        if (!userDir.startsWith(root)) {
            throw new IllegalArgumentException("Invalid user folder");
        }

        if (!Files.exists(userDir)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.list(userDir)) {
            return paths
                    .filter(Files::isRegularFile)
                    .map(p -> {
                        String storedName = p.getFileName().toString();

                        String originalGuess = storedName;
                        int underscore = storedName.indexOf('_');
                        if (underscore >= 0 && underscore < storedName.length() - 1) {
                            originalGuess = storedName.substring(underscore + 1);
                        }

                        long size = 0L;
                        Instant lastModified = Instant.EPOCH;
                        try {
                            size = Files.size(p);
                            FileTime ft = Files.getLastModifiedTime(p);
                            lastModified = ft.toInstant();
                        } catch (IOException ignored) {}

                        return new FileInfo(storedName, originalGuess, size, lastModified);
                    })
                    .sorted(Comparator.comparing(FileInfo::lastModified).reversed())
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Failed to list user files", e);
        }
    }
}
