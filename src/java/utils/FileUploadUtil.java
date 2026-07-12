package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.http.Part;

public final class FileUploadUtil {
    private FileUploadUtil() {}

    public static String save(Part part, String realRoot, String folder) throws IOException {
        String original = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.')).toLowerCase()
                : "";

        if (!ext.matches("\\.(png|jpg|jpeg|webp)")) {
            throw new IOException("Only png/jpg/jpeg/webp are allowed");
        }
        if (part.getSize() > AppConfig.getLong("upload.maxBytes", 5_242_880L)) {
            throw new IOException("File is too large");
        }

        String safe = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String filename = System.currentTimeMillis() + "_" + safe;
        Path dir = Paths.get(realRoot, folder);
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        part.write(target.toString());
        return folder.replace('\\', '/') + "/" + filename;
    }
}
