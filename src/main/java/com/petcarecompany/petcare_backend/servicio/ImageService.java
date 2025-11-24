package com.petcarecompany.petcare_backend.servicio;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final Cloudinary cloudinary;

    /**
     * Sube una imagen a Cloudinary con optimización automática
     * - Calidad: q_auto:good (balance perfecto tamaño/calidad)
     * - Límite máximo: 800x800px (para no ser demasiado pesado)
     * - Formato: Automático (convierte a WebP si es soportado)
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "folder", folder,
                        "resource_type", "auto",
                        "quality", "auto:good",
                        "fetch_format", "auto",
                        "transformation", new Transformation()
                                .width(800).height(800).crop("limit")
                )
        );

        return uploadResult.get("secure_url").toString();
    }

    /**
     * Sube imagen de usuario (avatar)
     */
    public String uploadUserImage(MultipartFile file) throws IOException {
        return uploadImage(file, "petcare/usuarios");
    }

    /**
     * Sube imagen de mascota
     */
    public String uploadPetImage(MultipartFile file) throws IOException {
        return uploadImage(file, "petcare/mascotas");
    }

    /**
     * Elimina una imagen de Cloudinary
     */
    public void deleteImage(String imageUrl) throws IOException {
        String publicId = extractPublicId(imageUrl);
        if (publicId != null) {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        }
    }

    private String extractPublicId(String imageUrl) {
        try {
            String[] parts = imageUrl.split("/");
            String fileName = parts[parts.length - 1];
            String fileNameWithoutExtension = fileName.split("\\.")[0];
            String folder = parts[parts.length - 2];
            String subfolder = parts[parts.length - 3];
            return subfolder + "/" + folder + "/" + fileNameWithoutExtension;
        } catch (Exception e) {
            return null;
        }
    }
}
