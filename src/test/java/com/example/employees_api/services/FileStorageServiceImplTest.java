package com.example.employees_api.services;

import com.example.employees_api.exceptions.FileNotFoundException;
import com.example.employees_api.exceptions.FileStorageException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Comparator;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceImplTest {

    @TempDir
    Path tempDir;
    private FileStorageServiceImpl fileStorageService;


    @BeforeEach
    void setUp(){
        fileStorageService = new FileStorageServiceImpl(tempDir.toString());
    }


    // =====================  saveCvFile =========================================================
    @Test
    void shouldSavePdfFileSuccessfully() throws IOException {
        // Given
        MockMultipartFile file = new MockMultipartFile("file",
                "cv_111.pdf", "application/pdf",
                "some content".getBytes());
        // When
        String path = fileStorageService.saveCvFile(1L, file);

        // Then
        assertThat(Files.exists(Paths.get(path))).isTrue();
    }

    @Test
    void shouldThrowIfFileIsNotPdf(){
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "cv.txt", "text/plain",
                "random content".getBytes());

        // When, Then
        assertThatThrownBy(() ->
                fileStorageService.saveCvFile(1L, file))
                .isInstanceOf(FileStorageException.class)
                .hasMessage("Only PDF files are allowed");
    }

    @Test
    void shouldThrowIfFileNameContainsPathTraversal(){
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "../cv.pdf",
                "application/pdf", "some content".getBytes());

        // When, then
        assertThatThrownBy(() -> fileStorageService.saveCvFile(1L, file))
                .isInstanceOf(FileStorageException.class)
                .hasMessage("Invalid file name");
    }

    // =====================  loadFileAsResource =========================================================
    @Test
    void shouldLoadFileAsResource() throws IOException {
        // Given
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf",
                "application/pdf", "some contnent".getBytes());
        String path = fileStorageService.saveCvFile(1L, file);

        // When
        Resource resource = fileStorageService.loadFileAsResource(path);

        // Then
        assertThat(resource.exists()).isTrue();
    }

    @Test
    void shouldThrowIfFileNotFound(){
        assertThatThrownBy(() ->
                fileStorageService.loadFileAsResource("non_existing.pdf"))
                .isInstanceOf(FileNotFoundException.class)
                .hasMessage("File not found or not readable");
    }

    // =====================  deleteFile =========================================================
    @Test
    void shouldDeleteFileSuccessfully() throws IOException {
        // Given
        Long id = 1L;
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf",
                "application/pdf", "some content".getBytes());
        String path = fileStorageService.saveCvFile(id, file);

        // When
        fileStorageService.deleteFile(path);

        // Then
        assertThat(Files.exists(Paths.get(path))).isFalse();
    }

    @Test
    void shouldDoNothingWhenPathIsNull(){
        fileStorageService.deleteFile(null);
    }

}