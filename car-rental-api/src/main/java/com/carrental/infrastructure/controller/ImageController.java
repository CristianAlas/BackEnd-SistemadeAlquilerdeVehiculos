package com.carrental.infrastructure.controller;
import com.carrental.application.dto.response.ApiResponse;
import com.carrental.application.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final CloudinaryService cloudinaryService;

    /**
     * Sube una sola imagen
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            log.info("POST /api/images/upload → Subiendo imagen: {}", file.getOriginalFilename());

            if (file.isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body(ApiResponse.error("El archivo está vacío"));
            }

            String imageUrl = cloudinaryService.uploadImage(file);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Imagen subida exitosamente", imageUrl));

        } catch (Exception e) {
            log.error("Error al subir imagen: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al subir la imagen: " + e.getMessage()));
        }
    }

    /**
     * Sube múltiples imágenes
     */
    @PostMapping("/upload-multiple")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<String>>> uploadMultipleImages(
            @RequestParam("files") List<MultipartFile> files
    ) {
        try {
            log.info("POST /api/images/upload-multiple → Subiendo {} imágenes", files.size());

            if (files.isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body(ApiResponse.error("No se enviaron archivos"));
            }

            if (files.size() > 10) {
                return ResponseEntity
                        .badRequest()
                        .body(ApiResponse.error("Máximo 10 imágenes permitidas"));
            }

            List<String> imageUrls = cloudinaryService.uploadImages(files);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Imágenes subidas exitosamente", imageUrls));

        } catch (Exception e) {
            log.error("Error al subir imágenes: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al subir las imágenes: " + e.getMessage()));
        }
    }
}
