package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final Map<String, ProjectFileType> EXTENSIONS = Map.of(
            "jpg", ProjectFileType.IMAGE,
            "jpeg", ProjectFileType.IMAGE,
            "png", ProjectFileType.IMAGE,
            "webp", ProjectFileType.IMAGE,
            "pdf", ProjectFileType.PDF,
            "stl", ProjectFileType.STL);

    private static final Map<String, String> MIME_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "pdf", "application/pdf",
            "stl", "model/stl");


    private final Path root;

    public FileStorageService(
            @Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public record StoredFile(
            ProjectFileType type,
            String storedName,
            String relativePath,
            String originalName,
            String mimeType,
            long size
    ) {
    }

    public ProjectFileType validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw CustomResponseException.badRequest("File is empty");
        }

        String originalName = cleanName(file.getOriginalFilename());
        String ext = extensionOf(originalName);

        ProjectFileType type = EXTENSIONS.get(ext);

        if (type == null) {
            throw CustomResponseException.badRequest(
                    "Unsupported file type. Allowed: jpg, jpeg, png, webp, pdf, stl"
            );
        }

        if (file.getSize() > type.getMaxSize()) {
            throw CustomResponseException.badRequest(
                    type + " files must not exceed "
                            + type.getMaxSize() / 1024 / 1024 + " MB"
            );
        }

        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(1024);

            if (!contentMatches(type, ext, head, file.getSize())) {
                throw CustomResponseException.badRequest(
                        "File content does not match its extension"
                );
            }

        } catch (IOException e) {
            throw new CustomResponseException(
                    "Could not validate file",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }

        return type;
    }

    public StoredFile store(MultipartFile file, ProjectFileType type) {
        String originalName = cleanName(file.getOriginalFilename());
        String ext = extensionOf(originalName);
        String storedName = UUID.randomUUID() + "." + ext;

        Path dir = root.resolve(type.getFolder()).normalize();
        Path target = dir.resolve(storedName).normalize();

        if (!dir.startsWith(root) || !target.startsWith(dir)) {
            throw CustomResponseException.badRequest("Invalid file path");
        }

        try {
            Files.createDirectories(dir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }

            return new StoredFile(
                    type,
                    storedName,
                    type.getFolder() + "/" + storedName,
                    originalName,
                    MIME_TYPES.get(ext),
                    file.getSize()
            );

        } catch (IOException e) {
            deleteQuietly(type.getFolder() + "/" + storedName);

            throw new CustomResponseException(
                    "Could not store file",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    // Magic Number
    private boolean contentMatches(
            ProjectFileType type,
            String ext,
            byte[] h,
            long size
    ) {
        return switch (type) {
            case IMAGE -> switch (ext) {
                case "jpg", "jpeg" -> startsWith(h, 0xFF, 0xD8, 0xFF);

                case "png" -> startsWith(
                        h,
                        0x89, 0x50, 0x4E, 0x47,
                        0x0D, 0x0A, 0x1A, 0x0A
                );

                case "webp" -> ascii(h, 0, 4).equals("RIFF")
                        && ascii(h, 8, 4).equals("WEBP");

                default -> false;
            };

            case PDF -> ascii(h, 0, 5).equals("%PDF-");

            case STL -> isValidStl(h, size);
        };
    }

    private boolean isValidStl(byte[] h, long size) {
        if (h.length >= 84) {
            long triangles = ByteBuffer.wrap(h, 80, 4)
                    .order(ByteOrder.LITTLE_ENDIAN).getInt() & 0xFFFFFFFFL;
            if (size == 84 + triangles * 50) return true;
        }
        String text = new String(h, StandardCharsets.US_ASCII)
                .toLowerCase(Locale.ROOT).stripLeading();
        return text.startsWith("solid") && text.contains("facet");
    }

    public void deleteQuietly(String relativePath) {
        try {
            Path path = root.resolve(relativePath).normalize();
            if (path.startsWith(root)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
        }
    }

    private String cleanName(String name) {
        if (name == null || name.isBlank()) {
            throw CustomResponseException.badRequest("File name is missing");
        }
        String cleaned = StringUtils.cleanPath(name);
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1)
                .replaceAll("[\\\\/\\p{Cntrl}]", "_");
        return cleaned.length() > 200 ? cleaned.substring(cleaned.length() - 200) : cleaned;
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private boolean startsWith(byte[] h, int... magic) {
        if (h.length < magic.length) return false;
        for (int i = 0; i < magic.length; i++) {
            if ((h[i] & 0xFF) != magic[i]) return false;
        }
        return true;
    }

    private String ascii(byte[] h, int offset, int length) {
        if (h.length < offset + length) return "";
        return new String(h, offset, length, StandardCharsets.US_ASCII);
    }

    public Path resolveReadableFile(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            throw CustomResponseException.resourceNotFound(
                    "File not found"
            );
        }
        try {
            Path relative = Path.of(relativePath);
            if (relative.isAbsolute()) {
                throw CustomResponseException.badRequest(
                        "Invalid file path"
                );
            }
            Path filePath = root.resolve(relative).normalize();

            if (!filePath.startsWith(root)) {
                throw CustomResponseException.badRequest(
                        "Invalid file path"
                );
            }

            Path realRoot = root.toRealPath();
            Path realFile = filePath.toRealPath();

            if (!realFile.startsWith(realRoot)) {
                throw CustomResponseException.badRequest(
                        "Invalid file path"
                );
            }

            if (!Files.isRegularFile(realFile)
                    || !Files.isReadable(realFile)) {

                throw CustomResponseException.resourceNotFound(
                        "File is unavailable"
                );
            }

            return realFile;

        } catch (NoSuchFileException e) {

            throw CustomResponseException.resourceNotFound(
                    "File not found on server"
            );

        } catch (InvalidPathException e) {

            throw CustomResponseException.badRequest(
                    "Invalid file path"
            );

        } catch (IOException e) {

            throw new CustomResponseException(
                    "Could not access project file",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}