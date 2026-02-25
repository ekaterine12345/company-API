package com.example.employees_api.services;

import com.example.employees_api.exceptions.FileNotFoundException;
import com.example.employees_api.exceptions.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private final String baseUploadDir;

    public FileStorageServiceImpl(@Value("${file.upload-dir}") String baseUploadDir) {
        this.baseUploadDir = baseUploadDir;
    }

    @Override
    public String saveCvFile(Long employeeId, MultipartFile file) throws IOException {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        // String fileName = UUID.randomUUID() + ".pdf";   for future

        if (fileName.contains("..")) {  // security
            throw new FileStorageException("Invalid file name");
        }

        if (!"application/pdf".equals(file.getContentType())) {
            throw new FileStorageException("Only PDF files are allowed");
        }

        String uploadDir = baseUploadDir + employeeId;
        Files.createDirectories(Paths.get(uploadDir));

        String filePath = uploadDir + "/" + fileName;
        file.transferTo(Paths.get(filePath));

        return filePath;
    }

    @Override
    public Resource loadFileAsResource(String filePath) throws MalformedURLException {

        Path path = Paths.get(filePath);
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new FileNotFoundException("File not found or not readable");
        }

        return resource;
    }

    @Override
    public void deleteFile(String filePath) {
        if (filePath == null) return;

        try {
                Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
                throw new FileStorageException("Failed to delete file: " + filePath, e);
        }

    }
}