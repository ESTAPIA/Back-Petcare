package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.modelo.ActualizarPerfilRequest;
import com.petcarecompany.petcare_backend.modelo.UsuarioResponse;
import com.petcarecompany.petcare_backend.servicio.ImageService;
import com.petcarecompany.petcare_backend.servicio.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/usuario")
@RequiredArgsConstructor
@Slf4j
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final ImageService imageService;

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil(Authentication authentication) {
        try {
            String alias = authentication.getName();
            UsuarioResponse response = usuarioService.obtenerPerfil(alias);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/perfil")
    public ResponseEntity<?> actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request,
                                               Authentication authentication) {
        try {
            String alias = authentication.getName();
            UsuarioResponse response = usuarioService.actualizarPerfil(alias, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/perfil/foto")
    public ResponseEntity<?> actualizarFotoPerfil(@RequestParam("file") MultipartFile file,
                                                   Authentication authentication) {
        try {
            log.info("Recibida petición para actualizar foto de perfil");
            log.info("Tamaño del archivo: {} bytes", file.getSize());
            log.info("Tipo de contenido: {}", file.getContentType());
            
            // Validar que sea una imagen
            if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
                log.warn("Tipo de archivo inválido: {}", file.getContentType());
                return ResponseEntity.badRequest().body("Solo se permiten imágenes");
            }

            // Validar tamaño (máximo 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                log.warn("Archivo demasiado grande: {} bytes", file.getSize());
                return ResponseEntity.badRequest().body("La imagen no puede superar 5MB");
            }

            String alias = authentication.getName();
            log.info("Subiendo imagen para usuario: {}", alias);
            
            String imageUrl = imageService.uploadUserImage(file);
            log.info("Imagen subida exitosamente: {}", imageUrl);
            
            UsuarioResponse response = usuarioService.actualizarFotoPerfil(alias, imageUrl);
            log.info("Perfil actualizado exitosamente");
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al subir imagen: ", e);
            return ResponseEntity.status(500).body("Error al subir imagen: " + e.getMessage());
        }
    }
}
