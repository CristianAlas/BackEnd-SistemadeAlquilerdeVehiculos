package com.carrental.application.service;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    /**
     * Sube una imagen a Cloudinary
     */
    public String uploadImage(MultipartFile file) throws IOException {
        log.info("Subiendo imagen a Cloudinary: {}", file.getOriginalFilename());

        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "folder", "car-rental/vehicles",
                        "resource_type", "auto"
                )
        );

        String imageUrl = (String) uploadResult.get("secure_url");
        log.info("Imagen subida exitosamente: {}", imageUrl);

        return imageUrl;
    }

    /**
     * Sube múltiples imágenes a Cloudinary
     */
    public List<String> uploadImages(List<MultipartFile> files) throws IOException {
        log.info("Subiendo {} imágenes a Cloudinary", files.size());

        List<String> imageUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            String imageUrl = uploadImage(file);
            imageUrls.add(imageUrl);
        }

        log.info("Todas las imágenes subidas exitosamente");
        return imageUrls;
    }

    /**
     * Elimina una imagen de Cloudinary
     */
    public void deleteImage(String imageUrl) {
        try {
            // Extraer public_id de la URL
            String publicId = extractPublicId(imageUrl);

            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                log.info("Imagen eliminada de Cloudinary: {}", publicId);
            }
        } catch (IOException e) {
            log.error("Error al eliminar imagen de Cloudinary: {}", e.getMessage());
        }
    }

    /**
     * Extrae el public_id de una URL de Cloudinary
     */
    private String extractPublicId(String imageUrl) {
        try {
            // URL ejemplo: https://res.cloudinary.com/cloud-name/image/upload/v123/car-rental/vehicles/abc123.jpg
            String[] parts = imageUrl.split("/");

            if (parts.length >= 3) {
                // Buscar el índice de "upload"
                for (int i = 0; i < parts.length; i++) {
                    if ("upload".equals(parts[i]) && i + 2 < parts.length) {
                        // El public_id incluye la carpeta y el nombre sin extensión
                        String folder = parts[i + 2]; // car-rental
                        String subfolder = parts[i + 3]; // vehicles
                        String filename = parts[i + 4].split("\\.")[0]; // abc123 (sin .jpg)

                        return folder + "/" + subfolder + "/" + filename;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error extrayendo public_id: {}", e.getMessage());
        }

        return null;
    }
}
