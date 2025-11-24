package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.modelo.RecordatorioRequest;
import com.petcarecompany.petcare_backend.modelo.RecordatorioResponse;
import com.petcarecompany.petcare_backend.servicio.RecordatorioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recordatorios")
@RequiredArgsConstructor
@Slf4j
public class RecordatorioController {

    private final RecordatorioService recordatorioService;

    @PostMapping
    public ResponseEntity<?> crearRecordatorio(@Valid @RequestBody RecordatorioRequest request,
                                                BindingResult bindingResult,
                                                Authentication authentication) {
        try {
            if (bindingResult.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(bindingResult));
            }

            log.info("Creando recordatorio para usuario: {}", authentication.getName());
            String alias = authentication.getName();
            RecordatorioResponse response = recordatorioService.crearRecordatorio(alias, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error al crear recordatorio: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> obtenerTodosLosRecordatorios(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<RecordatorioResponse> recordatorios = recordatorioService.obtenerTodos(alias);
            return ResponseEntity.ok(recordatorios);
        } catch (Exception e) {
            log.error("Error al obtener recordatorios: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping("/cercanos")  // ✅ EXISTE
    public ResponseEntity<?> obtenerRecordatoriosCercanos(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<RecordatorioResponse> recordatorios = recordatorioService.obtenerCercanos(alias);
            return ResponseEntity.ok(recordatorios);
        } catch (Exception e) {
            log.error("Error al obtener recordatorios cercanos: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping("/vencidos")  // ✅ EXISTE
    public ResponseEntity<?> obtenerRecordatoriosVencidos(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<RecordatorioResponse> recordatorios = recordatorioService.obtenerVencidos(alias);
            return ResponseEntity.ok(recordatorios);
        } catch (Exception e) {
            log.error("Error al obtener recordatorios vencidos: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping("/pendientes")  // ✅ EXISTE
    public ResponseEntity<?> obtenerRecordatoriosPendientes(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<RecordatorioResponse> recordatorios = recordatorioService.obtenerPendientes(alias);
            return ResponseEntity.ok(recordatorios);
        } catch (Exception e) {
            log.error("Error al obtener recordatorios pendientes: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping("/completados")  // ✅ EXISTE
    public ResponseEntity<?> obtenerRecordatoriosCompletados(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<RecordatorioResponse> recordatorios = recordatorioService.obtenerCompletados(alias);
            return ResponseEntity.ok(recordatorios);
        } catch (Exception e) {
            log.error("Error al obtener recordatorios completados: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerRecordatorioPorId(@PathVariable Long id, Authentication authentication) {
        try {
            String alias = authentication.getName();
            RecordatorioResponse recordatorio = recordatorioService.obtenerPorId(alias, id);
            return ResponseEntity.ok(recordatorio);
        } catch (Exception e) {
            log.error("Error al obtener recordatorio: ", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(construirErrorGenerico(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarRecordatorio(@PathVariable Long id,
                                                     @Valid @RequestBody RecordatorioRequest request,
                                                     BindingResult bindingResult,
                                                     Authentication authentication) {
        try {
            if (bindingResult.hasErrors()) {
                return ResponseEntity.badRequest().body(construirErroresValidacion(bindingResult));
            }

            String alias = authentication.getName();
            RecordatorioResponse response = recordatorioService.actualizarRecordatorio(alias, id, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al actualizar recordatorio: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @PutMapping("/{id}/completar")
    public ResponseEntity<?> marcarComoCompletado(@PathVariable Long id, Authentication authentication) {
        try {
            String alias = authentication.getName();
            RecordatorioResponse response = recordatorioService.marcarComoCompletado(alias, id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al completar recordatorio: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    // ✨ NUEVO: Endpoint para crear el siguiente recordatorio manualmente
    @PostMapping("/{id}/crear-siguiente")
    public ResponseEntity<?> crearSiguienteRecordatorio(@PathVariable Long id, Authentication authentication) {
        try {
            String alias = authentication.getName();
            RecordatorioResponse response = recordatorioService.crearSiguienteRecordatorio(alias, id);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error al crear siguiente recordatorio: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarRecordatorio(@PathVariable Long id, Authentication authentication) {
        try {
            String alias = authentication.getName();
            recordatorioService.eliminarRecordatorio(alias, id);
            return ResponseEntity.ok(Map.of("mensaje", "Recordatorio eliminado exitosamente"));
        } catch (Exception e) {
            log.error("Error al eliminar recordatorio: ", e);
            return ResponseEntity.badRequest().body(construirErrorGenerico(e.getMessage()));
        }
    }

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

    private Map<String, Object> construirErrorGenerico(String mensaje) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", mensaje);
        errorResponse.put("status", 400);
        return errorResponse;
    }

    /**
     * Obtener recordatorios para sincronizar notificaciones
     * (Pendientes + Cercanos, sin vencidos ni completados, con fecha futura)
     */
    @GetMapping("/sincronizar-notificaciones")
    public ResponseEntity<List<RecordatorioResponse>> obtenerParaSincronizar(Authentication authentication) {
        String alias = authentication.getName();
        
        // Combinar pendientes y cercanos (sin duplicados)
        List<RecordatorioResponse> recordatorios = recordatorioService.obtenerParaSincronizacion(alias);
        
        return ResponseEntity.ok(recordatorios);
    }

}
