package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.modelo.MascotaRequest;
import com.petcarecompany.petcare_backend.modelo.MascotaResponse;
import com.petcarecompany.petcare_backend.servicio.MascotaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mascotas")
@RequiredArgsConstructor
@Slf4j
public class MascotaController {

    private final MascotaService mascotaService;
    private final org.springframework.validation.Validator validator;

    /**
     * Crear mascota SIN imagen (JSON puro)
     * POST /api/mascotas
     * Content-Type: application/json
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> crearMascotaJson(@Valid @RequestBody MascotaRequest request,
                                               BindingResult bindingResult,
                                               Authentication authentication) {
        try {
            // Validar errores
            if (bindingResult.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(bindingResult));
            }

            log.info("Creando mascota sin imagen para usuario: {}", authentication.getName());
            String alias = authentication.getName();
            MascotaResponse response = mascotaService.crearMascota(alias, request, null);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error al crear mascota: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    /**
     * Crear mascota CON imagen opcional (multipart/form-data)
     * POST /api/mascotas/con-imagen
     * Content-Type: multipart/form-data
     */
    @PostMapping(value = "/con-imagen", consumes = "multipart/form-data")
    public ResponseEntity<?> crearMascotaConImagen(@RequestParam("mascota") String mascotaJson,
                                                    @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                                    Authentication authentication) {
        try {
            log.info("Creando mascota con imagen para usuario: {}", authentication.getName());
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.findAndRegisterModules(); // Para soportar LocalDate
            MascotaRequest request = objectMapper.readValue(mascotaJson, MascotaRequest.class);
            
            // Validar manualmente el objeto
            org.springframework.validation.BeanPropertyBindingResult errors = 
                new org.springframework.validation.BeanPropertyBindingResult(request, "mascotaRequest");
            validator.validate(request, errors);
            
            if (errors.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(errors));
            }
            
            // Validar imagen si se proporciona
            if (imagen != null && !imagen.isEmpty()) {
                if (imagen.getContentType() == null || !imagen.getContentType().startsWith("image/")) {
                    return ResponseEntity.badRequest().body(construirErrorGenerico("Solo se permiten imágenes"));
                }
                if (imagen.getSize() > 5 * 1024 * 1024) {
                    return ResponseEntity.badRequest().body(construirErrorGenerico("La imagen no puede superar 5MB"));
                }
            }

            String alias = authentication.getName();
            MascotaResponse response = mascotaService.crearMascota(alias, request, imagen);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error al crear mascota con imagen: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> obtenerMisMascotas(Authentication authentication) {
        try {
            log.info("Obteniendo mascotas de usuario: {}", authentication.getName());
            String alias = authentication.getName();
            List<MascotaResponse> mascotas = mascotaService.obtenerMascotasPorUsuario(alias);
            return ResponseEntity.ok(mascotas);
        } catch (RuntimeException e) {
            log.error("Error al obtener mascotas: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{idMascota}")
    public ResponseEntity<?> obtenerMascotaPorId(@PathVariable Long idMascota, Authentication authentication) {
        try {
            String alias = authentication.getName();
            MascotaResponse response = mascotaService.obtenerMascotaPorId(alias, idMascota);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Actualizar mascota SIN cambiar imagen (JSON puro)
     * PUT /api/mascotas/{id}
     * Content-Type: application/json
     */
    @PutMapping(value = "/{idMascota}", consumes = "application/json")
    public ResponseEntity<?> actualizarMascotaJson(@PathVariable Long idMascota,
                                                    @Valid @RequestBody MascotaRequest request,
                                                    BindingResult bindingResult,
                                                    Authentication authentication) {
        try {
            if (bindingResult.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(bindingResult));
            }

            log.info("Actualizando mascota {} sin imagen", idMascota);
            String alias = authentication.getName();
            MascotaResponse response = mascotaService.actualizarMascota(alias, idMascota, request, null);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al actualizar mascota: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    /**
     * Actualizar mascota CON cambio de imagen (multipart/form-data)
     * PUT /api/mascotas/{id}/con-imagen
     * Content-Type: multipart/form-data
     */
    @PutMapping(value = "/{idMascota}/con-imagen", consumes = "multipart/form-data")
    public ResponseEntity<?> actualizarMascotaConImagen(@PathVariable Long idMascota,
                                                         @RequestParam("mascota") String mascotaJson,
                                                         @RequestParam(value = "imagen", required = false) MultipartFile imagen,
                                                         Authentication authentication) {
        try {
            log.info("Actualizando mascota {} con imagen", idMascota);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.findAndRegisterModules();
            MascotaRequest request = objectMapper.readValue(mascotaJson, MascotaRequest.class);
            
            // Validar manualmente
            org.springframework.validation.BeanPropertyBindingResult errors = 
                new org.springframework.validation.BeanPropertyBindingResult(request, "mascotaRequest");
            validator.validate(request, errors);
            
            if (errors.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(errors));
            }
            
            // Validar imagen si se proporciona
            if (imagen != null && !imagen.isEmpty()) {
                if (imagen.getContentType() == null || !imagen.getContentType().startsWith("image/")) {
                    return ResponseEntity.badRequest().body(construirErrorGenerico("Solo se permiten imágenes"));
                }
                if (imagen.getSize() > 5 * 1024 * 1024) {
                    return ResponseEntity.badRequest().body(construirErrorGenerico("La imagen no puede superar 5MB"));
                }
            }

            String alias = authentication.getName();
            MascotaResponse response = mascotaService.actualizarMascota(alias, idMascota, request, imagen);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al actualizar mascota con imagen: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @DeleteMapping("/{idMascota}")
    public ResponseEntity<?> eliminarMascota(@PathVariable Long idMascota, Authentication authentication) {
        try {
            String alias = authentication.getName();
            mascotaService.eliminarMascota(alias, idMascota);
            return ResponseEntity.ok("Mascota eliminada exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Construye un objeto de errores de validación estructurado
     */
    private Map<String, Object> construirErroresValidacion(BindingResult bindingResult) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Errores de validación");
        errorResponse.put("status", 400);
        
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        errorResponse.put("errores", errores);
        
        return errorResponse;
    }

    /**
     * Construye un error genérico estructurado
     */
    private Map<String, Object> construirErrorGenerico(String mensaje) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", mensaje);
        errorResponse.put("status", 400);
        return errorResponse;
    }
}
