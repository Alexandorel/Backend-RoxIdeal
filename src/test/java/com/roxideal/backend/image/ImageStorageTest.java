package com.roxideal.backend.image;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageStorageTest {

    // only the signature bytes: enough for the type check
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0};
    private static final byte[] WEBP = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);

    @TempDir
    Path root;

    private Path uploads;
    private ImageStorage storage;

    @BeforeEach
    void setUp() {
        uploads = root.resolve("uploads");
        storage = new ImageStorage(uploads.toString());
    }

    private static MockMultipartFile file(String name, byte[] bytes) {
        return new MockMultipartFile("file", name, "image/jpeg", bytes);
    }

    @Test
    void store_png_savesFileWithRandomName() {
        String url = storage.store(file("../../poza.png", PNG));

        assertTrue(url.matches("/uploads/[0-9a-f-]{36}\\.png"), url);
        assertTrue(Files.exists(uploads.resolve(url.substring("/uploads/".length()))));
    }

    @Test
    void store_jpgAndWebp_getRightExtension() {
        assertTrue(storage.store(file("a", JPG)).endsWith(".jpg"));
        assertTrue(storage.store(file("b", WEBP)).endsWith(".webp"));
    }

    @Test
    void store_textRenamedToJpg_isRejected() {
        byte[] text = "nu sunt o poza".getBytes(StandardCharsets.UTF_8);

        assertThrows(InvalidImageException.class, () -> storage.store(file("poza.jpg", text)));
    }

    @Test
    void store_emptyFile_isRejected() {
        assertThrows(InvalidImageException.class, () -> storage.store(file("poza.png", new byte[0])));
    }

    @Test
    void delete_removesStoredFile() {
        String url = storage.store(file("poza.png", PNG));

        storage.delete(url);

        assertFalse(Files.exists(uploads.resolve(url.substring("/uploads/".length()))));
    }

    @Test
    void delete_ignoresPathsOutsideFolder() throws Exception {
        Path secret = Files.writeString(root.resolve("secret.txt"), "keep me");

        storage.delete("/uploads/../secret.txt");

        assertTrue(Files.exists(secret));
    }

    @Test
    void delete_ignoresForeignUrls() {
        assertDoesNotThrow(() -> storage.delete("https://example.com/poza.jpg"));
        assertDoesNotThrow(() -> storage.delete(null));
    }
}
