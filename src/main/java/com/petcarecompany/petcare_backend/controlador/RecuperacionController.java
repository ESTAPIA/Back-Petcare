package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.dto.*;
import com.petcarecompany.petcare_backend.servicio.RecuperacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/recuperacion")
@RequiredArgsConstructor
@Slf4j
public class RecuperacionController {

    private final RecuperacionService recuperacionService;

    /**
     * Paso 1: Solicitar código de recuperación por email
     * POST /api/auth/recuperacion/solicitar-codigo
     */
    @PostMapping("/solicitar-codigo")
    public ResponseEntity<?> solicitarCodigo(@Valid @RequestBody SolicitarCodigoRequest request) {
        try {
            log.info("Solicitud de código de recuperación para: {}", request.getEmail());
            recuperacionService.solicitarCodigoRecuperacion(request.getEmail());
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "Código enviado a tu email",
                "email", request.getEmail()
            ));
        } catch (RuntimeException e) {
            log.error("Error al solicitar código: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Paso 2: Verificar código (sin cambiar contraseña todavía)
     * POST /api/auth/recuperacion/verificar-codigo
     */
    @PostMapping("/verificar-codigo")
    public ResponseEntity<?> verificarCodigo(@Valid @RequestBody VerificarCodigoRequest request) {
        try {
            log.info("Verificando código para: {}", request.getEmail());
            recuperacionService.verificarCodigo(request.getEmail(), request.getCodigo());
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "Código válido",
                "puedeRestablecer", true
            ));
        } catch (RuntimeException e) {
            log.error("Error al verificar código: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "puedeRestablecer", false
            ));
        }
    }

    /**
     * Paso 3: Restablecer contraseña con código válido
     * POST /api/auth/recuperacion/restablecer
     */
    @PostMapping("/restablecer")
    public ResponseEntity<?> restablecerContrasena(@Valid @RequestBody RestablecerContrasenaRequest request) {
        try {
            log.info("Restableciendo contraseña para: {}", request.getEmail());
            recuperacionService.restablecerContrasena(
                request.getEmail(), 
                request.getCodigo(), 
                request.getNuevaContrasena()
            );
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "Contraseña restablecida exitosamente",
                "exito", true
            ));
        } catch (RuntimeException e) {
            log.error("Error al restablecer contraseña: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "exito", false
            ));
        }
    }
}
