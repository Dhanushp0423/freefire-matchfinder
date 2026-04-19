package com.matchfinder.controller;


import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
public class FileController {

    @Value("${app.upload.dir:uploads/}")
    private String uploadDir;

    // Serves: /uploads/players/xxx.jpg
    //         /uploads/teams/logos/xxx.jpg
    //         /uploads/teams/banners/xxx.jpg
    // Frontend uses: http://localhost:8080/uploads/teams/logos/xxx.jpg
    @GetMapping("/uploads/**")
    public ResponseEntity<Resource> serveUpload(
            jakarta.servlet.http.HttpServletRequest request) {
        try {
            String path = request.getRequestURI()
                    .replaceFirst("/uploads/", "");
            Path filePath = Paths.get(uploadDir).resolve(path).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String fn = filePath.getFileName().toString().toLowerCase();
            String ct = "image/jpeg";
            if (fn.endsWith(".png"))  ct = "image/png";
            if (fn.endsWith(".gif"))  ct = "image/gif";
            if (fn.endsWith(".webp")) ct = "image/webp";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(ct))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Also keep /api/files/** for backward compat
    @GetMapping("/api/files/{folder}/{filename:.+}")
    public ResponseEntity<Resource> serveFile(
            @PathVariable String folder,
            @PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir)
                    .resolve(folder).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) return ResponseEntity.notFound().build();

            String fn = filename.toLowerCase();
            String ct = fn.endsWith(".png") ? "image/png"
                    : fn.endsWith(".gif") ? "image/gif"
                    : fn.endsWith(".webp") ? "image/webp"
                    : "image/jpeg";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(ct))
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}