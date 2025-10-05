package by.froleod.fileservice.controller;

import by.froleod.fileservice.FileInfoDTO;
import by.froleod.fileservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    // Загрузка (multipart)
    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("files") MultipartFile[] files) {
        fileService.saveFiles(files);
        return ResponseEntity.ok("OK");
    }

    // Список загруженных файлов
    @GetMapping("/files")
    public List<FileInfoDTO> listFiles() {
        return fileService.listFiles();
    }

    // Выдача файла по имени (скачивание/просмотр)
    @GetMapping("/upload-files/{filename:.+}")
    public ResponseEntity<FileSystemResource> getFile(@PathVariable String filename) {
        Path path = fileService.getFilePath(filename);
        if (!path.toFile().exists()) {
            return ResponseEntity.notFound().build();
        }
        FileSystemResource resource = new FileSystemResource(path.toFile());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(path.toFile().length())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}

