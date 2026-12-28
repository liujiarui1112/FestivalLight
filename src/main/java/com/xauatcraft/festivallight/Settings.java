package com.xauatcraft.festivallight;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** The setting is a single decimal. Do not truncate an existing file on a failed write. */
record Settings(Path file) {
    Brightness load() throws IOException {
        if (Files.notExists(file)) {
            save(Brightness.DEFAULT);
            return Brightness.DEFAULT;
        }
        if (Files.size(file) > 1024) throw new IOException("brightness.txt is too large");
        String value = Files.readString(file, StandardCharsets.UTF_8);
        if (value.startsWith("\ufeff")) value = value.substring(1);
        return Brightness.parse(value.strip());
    }

    void save(Brightness brightness) throws IOException {
        Files.createDirectories(file.getParent());
        Path pending = Files.createTempFile(file.getParent(), "brightness-", ".tmp");
        try {
            Files.writeString(pending, brightness.text() + "\n", StandardCharsets.UTF_8);
            Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pending);
        }
    }
}
