package com.smartlostfound.service;

import com.smartlostfound.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void storeImage_acceptsValidPngAndGeneratesUniqueName() {
        FileStorageService service = new FileStorageService(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.png", "image/png", new byte[]{1, 2, 3, 4});

        String savedName = service.storeImage(file);

        assertThat(savedName).endsWith(".png");
        assertThat(savedName).isNotEqualTo("photo.png");
        assertThat(Files.exists(tempDir.resolve(savedName))).isTrue();
    }

    @Test
    void storeImage_rejectsUnsupportedExtension() {
        FileStorageService service = new FileStorageService(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file", "malware.exe", "application/octet-stream", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service.storeImage(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Unsupported file type");
    }

    @Test
    void storeImage_rejectsInvalidMimeType() {
        FileStorageService service = new FileStorageService(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "text/plain", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> service.storeImage(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid image MIME type");
    }

    @Test
    void storeImage_rejectsOversizedFile() {
        FileStorageService service = new FileStorageService(tempDir.toString());
        byte[] largeBytes = new byte[5 * 1024 * 1024 + 10];
        MockMultipartFile file = new MockMultipartFile(
                "file", "large.webp", "image/webp", largeBytes);

        assertThatThrownBy(() -> service.storeImage(file))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("5MB");
    }
}
