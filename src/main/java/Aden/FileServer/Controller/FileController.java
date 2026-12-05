package Aden.FileServer.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import Aden.FileServer.DTO.FileInfo;
import Aden.FileServer.Service.FileStorageService;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService storageService;


    public FileController(FileStorageService storage) {
        this.storageService = storage;
    }

    @PostMapping
    public ResponseEntity<?> upload(
            @RequestHeader("X-User-Email") String email,
            @RequestParam("file") MultipartFile file
    ) {
        String storedName = storageService.saveToUserFolder(email, file);
        return ResponseEntity.ok(Map.of(
                "message", "uploaded",
                "storedName", storedName,
                "originalName", file.getOriginalFilename()
        ));
    }  

    @GetMapping
    public List<Aden.FileServer.DTO.FileInfo> listForUser(
            @RequestHeader("X-User-Email") String email
    ) {
        return storageService.listUserFiles(email);
    }


    @GetMapping("/{storedName}/download")
public ResponseEntity<Resource> downloadForUser(
        @RequestHeader("X-User-Email") String email,
        @PathVariable String storedName
) {
    Resource resource = storageService.loadUserResource(email, storedName);

    return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + resource.getFilename() + "\"")
            .body(resource);
}
}
