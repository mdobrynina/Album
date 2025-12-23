package com.example.album.storage;

import com.example.album.collection.SlideCollection;
import com.example.album.model.Slide;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class SlideStorageService {

    private final Path slidesDirectory;

    public SlideStorageService(Path slidesDirectory) {
        this.slidesDirectory = slidesDirectory;
    }

    public void ensureSlidesStored(List<SlideCollection> collections) {
        if (collections == null || collections.isEmpty()) {
            return;
        }
        for (SlideCollection collection : collections) {
            if (collection == null || collection.getSlides() == null) {
                continue;
            }
            for (Slide slide : collection.getSlides()) {
                if (slide == null) {
                    continue;
                }
                String updatedPath = ensureSlidePathInSlides(slide.getImagePath());
                if (updatedPath != null && !updatedPath.equals(slide.getImagePath())) {
                    slide.setImagePath(updatedPath);
                }
            }
        }
    }

    public String storeSlideImage(File sourceFile) {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }
        try {
            Path sourcePath = sourceFile.toPath().toAbsolutePath().normalize();
            if (isInsideSlidesDirectory(sourcePath)) {
                String existingResource = toSlidesResourcePath(sourcePath);
                if (existingResource != null) {
                    return existingResource;
                }
            }

            Files.createDirectories(slidesDirectory);
            String originalName = sourceFile.getName();
            String baseName = originalName;
            String extension = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                baseName = originalName.substring(0, dotIndex);
                if (dotIndex < originalName.length() - 1) {
                    extension = originalName.substring(dotIndex + 1);
                }
            }

            String fileNameBase = baseName == null || baseName.isBlank() ? "slide" : baseName;
            String newFileName = fileNameBase + "-" + UUID.randomUUID();
            if (!extension.isBlank()) {
                newFileName += "." + extension;
            }

            Path destination = slidesDirectory.resolve(newFileName);
            Files.copy(sourcePath, destination);
            return "/slides/" + newFileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String ensureSlidePathInSlides(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return imagePath;
        }
        if (imagePath.startsWith("/slides/") || imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            return imagePath;
        }
        Path source = resolvePath(imagePath);
        if (source == null || !Files.exists(source)) {
            return imagePath;
        }
        if (isInsideSlidesDirectory(source)) {
            String resourcePath = toSlidesResourcePath(source);
            return resourcePath != null ? resourcePath : imagePath;
        }
        String stored = storeSlideImage(source.toFile());
        return stored != null ? stored : imagePath;
    }

    private Path resolvePath(String imagePath) {
        try {
            if (imagePath.startsWith("file:")) {
                return Path.of(new URI(imagePath));
            }
            return Path.of(imagePath);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isInsideSlidesDirectory(Path candidate) {
        if (candidate == null || slidesDirectory == null) {
            return false;
        }
        try {
            Path slidesRoot = slidesDirectory.toAbsolutePath().normalize();
            Path normalizedCandidate = candidate.toAbsolutePath().normalize();
            return normalizedCandidate.startsWith(slidesRoot);
        } catch (Exception e) {
            return false;
        }
    }

    private String toSlidesResourcePath(Path path) {
        if (path == null || slidesDirectory == null) {
            return null;
        }
        try {
            Path slidesRoot = slidesDirectory.toAbsolutePath().normalize();
            Path normalized = path.toAbsolutePath().normalize();
            if (!normalized.startsWith(slidesRoot)) {
                return null;
            }
            Path relative = slidesRoot.relativize(normalized);
            String relativePart = relative.toString().replace("\\", "/");
            return "/slides/" + relativePart;
        } catch (Exception e) {
            return null;
        }
    }
}
