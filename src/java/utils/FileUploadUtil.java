package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javax.servlet.http.Part;

public final class FileUploadUtil {

    private FileUploadUtil() {
    }

    public static String save(
            Part part,
            String realRoot,
            String folder)
            throws IOException {

        if (part == null
                || part.getSubmittedFileName() == null
                || part.getSubmittedFileName().trim().isEmpty()) {
            throw new IOException("Please choose an image file.");
        }

        if (realRoot == null || realRoot.trim().isEmpty()) {
            throw new IOException(
                    "The application upload directory is unavailable."
            );
        }

        String original = Paths.get(part.getSubmittedFileName())
                .getFileName()
                .toString();

        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.'))
                        .toLowerCase()
                : "";

        if (!extension.matches("\\.(png|jpg|jpeg|webp)")) {
            throw new IOException(
                    "Only PNG, JPG, JPEG and WebP files are allowed."
            );
        }

        long maximumBytes = AppConfig.getLong(
                "upload.maxBytes",
                5_242_880L
        );

        if (part.getSize() <= 0) {
            throw new IOException("The uploaded file is empty.");
        }

        if (part.getSize() > maximumBytes) {
            throw new IOException("The uploaded file is too large.");
        }

        String contentType = part.getContentType();
        if (contentType == null
                || !(contentType.equalsIgnoreCase("image/png")
                || contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/webp"))) {

            throw new IOException(
                    "The uploaded file is not a supported image."
            );
        }

        String safeName = original.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        String fileName = System.currentTimeMillis()
                + "_"
                + safeName;

        Path directory = Paths.get(realRoot, folder);
        Files.createDirectories(directory);

        Path target = directory.resolve(fileName).normalize();

        if (!target.startsWith(directory.normalize())) {
            throw new IOException("Invalid upload file path.");
        }

        try (InputStream inputStream = part.getInputStream()) {
            Files.copy(
                    inputStream,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        /*
         * Store only the portable path in the database:
         * uploads/products/filename.jpg
         *
         * Do not store the application context path
         * such as /Assignment_1 here.
         */
        return folder.replace('\\', '/')
                + "/"
                + fileName;
    }
}
