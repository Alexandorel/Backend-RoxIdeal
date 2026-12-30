package com.roxideal.backend.image;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

@Service
public class    ImageStorage {

    public static final String URL_PREFIX = "/uploads/";

    private static final Logger log = LoggerFactory.getLogger(ImageStorage.class);
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private final Path dir;

    public ImageStorage(@Value("${app.uploads.dir}") String dir) {
        this.dir = Path.of(dir).toAbsolutePath().normalize();
    }

    /** Saves the image under a random name and returns its URL, e.g. /uploads/3f9a….jpg */
    public String store(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            // random name: the client's file name could contain "../"
            String name = UUID.randomUUID() + "." + extensionOf(bytes);
            Files.createDirectories(dir);
            Files.write(dir.resolve(name), bytes);
            return URL_PREFIX + name;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Deletes an image saved by store(); other URLs are left alone. */
    public void delete(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) return;
        Path file = dir.resolve(url.substring(URL_PREFIX.length())).normalize();
        if (!dir.equals(file.getParent())) return; // "../" would leave the folder
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("Could not delete image {}", file, e);
        }
    }

    static String extensionOf(byte[] b) {
        if (startsWith(b, JPG, 0)) return "jpg";
        if (startsWith(b, PNG, 0)) return "png";
        if (startsWith(b, RIFF, 0) && startsWith(b, WEBP, 8)) return "webp";
        throw new InvalidImageException();
    }

    private static boolean startsWith(byte[] b, byte[] sig, int at) {
        return b.length >= at + sig.length && Arrays.equals(b, at, at + sig.length, sig, 0, sig.length);
    }
}
