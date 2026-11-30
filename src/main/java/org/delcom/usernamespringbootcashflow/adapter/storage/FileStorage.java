package org.delcom.usernamespringbootcashflow.adapter.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/** Menyimpan upload ke UPLOAD_DIR (nama UUID + ekstensi) dan mengembalikan nama file relatif. */
public class FileStorage {

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        this.root.toFile().mkdirs();
    }

    public Path root() {
        return root;
    }

    public String store(String originalName, InputStream content) throws IOException {
        String name = UUID.randomUUID() + extensionOf(originalName);
        Files.copy(content, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return name;
    }

    static String extensionOf(String originalName) {
        String safe = originalName == null ? "" : originalName.toLowerCase(Locale.ROOT);
        int dot = safe.lastIndexOf('.');
        String ext = dot < 0 ? "" : safe.substring(dot);
        return ext.matches("\\.[a-z0-9]{1,5}") ? ext : "";
    }
}
