package by.froleod.fileservice.service;

import by.froleod.fileservice.FileInfoDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FileService {

    @Value("${app.path.upload.file:/upload-files}")
    private String uploadPath;

    private final SimpleDateFormat formatForDateNow = new SimpleDateFormat("HH:mm dd.MM.yyyy");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(uploadPath));
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload folder!", e);
        }
        formatForDateNow.setTimeZone(TimeZone.getDefault());
    }

    public void saveFiles(MultipartFile[] files) {
        for (MultipartFile multipartFile : files) {
            String newFileName = UUID.randomUUID() + "_" + Objects.requireNonNull(multipartFile.getOriginalFilename());
            saveFile(multipartFile, newFileName);
        }
    }

    private void saveFile(MultipartFile multipartFile, String newFileName) {
        try {
            Path dest = Paths.get(uploadPath).resolve(newFileName);
            Files.copy(multipartFile.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + multipartFile.getOriginalFilename(), e);
        }
    }

    public List<FileInfoDTO> listFiles() {
        List<FileInfoDTO> result = new ArrayList<>();
        File dir = new File(uploadPath);
        File[] files = dir.listFiles();
        if (files == null) return result;
        for (File file : files) {
            FileInfoDTO dto = new FileInfoDTO();
            dto.setName(file.getName());
            dto.setDate(formatForDateNow.format(new Date(file.lastModified())));
            dto.setUrl("/upload-files/" + file.getName()); // served by static resource mapping (see controller)
            result.add(dto);
        }
        return result;
    }

    public Path getFilePath(String filename) {
        return Paths.get(uploadPath).resolve(filename);
    }
}

