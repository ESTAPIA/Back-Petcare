package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.dto.*;
import com.petcarecompany.petcare_backend.servicio.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // ==================== PLANES ====================

    /**
     * Obtener todos los planes del usuario
     * GET /api/planes
     */
    @GetMapping
    public ResponseEntity<List<PlanResponse>> obtenerPlanes(@RequestHeader("alias") String alias) {
        try {
            System.out.println("🔹 Obteniendo planes para: " + alias);
            List<PlanResponse> planes = planService.obtenerPlanes(alias);
            System.out.println("✅ Planes obtenidos: " + planes.size());
            return ResponseEntity.ok(planes);
        } catch (Exception e) {
            System.err.println("❌ ERROR: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Obtener planes de una mascota específica
     * GET /api/planes/mascota/{idMascota}
     */
    @GetMapping("/mascota/{idMascota}")
    public ResponseEntity<List<PlanResponse>> obtenerPlanesPorMascota(
            @RequestHeader("alias") String alias,
            @PathVariable Long idMascota) {
        List<PlanResponse> planes = planService.obtenerPlanesPorMascota(alias, idMascota);
        return ResponseEntity.ok(planes);
    }

    /**
     * Obtener un plan por ID
     * GET /api/planes/{idPlan}
     */
    @GetMapping("/{idPlan}")
    public ResponseEntity<PlanResponse> obtenerPlanPorId(
            @RequestHeader("alias") String alias,
            @PathVariable Long idPlan) {
        PlanResponse plan = planService.obtenerPlanPorId(alias, idPlan);
        return ResponseEntity.ok(plan);
    }

    /**
     * Crear un nuevo plan
     * POST /api/planes
     */
    @PostMapping
    public ResponseEntity<PlanResponse> crearPlan(
            @RequestHeader("alias") String alias,
            @RequestBody PlanRequest request) {
        PlanResponse plan = planService.crearPlan(alias, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }

    /**
     * Actualizar un plan existente
     * PUT /api/planes/{idPlan}
     */
    @PutMapping("/{idPlan}")
    public ResponseEntity<PlanResponse> actualizarPlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idPlan,
            @RequestBody PlanRequest request) {
        PlanResponse plan = planService.actualizarPlan(alias, idPlan, request);
        return ResponseEntity.ok(plan);
    }

    /**
     * Eliminar un plan (soft delete)
     * DELETE /api/planes/{idPlan}
     */
    @DeleteMapping("/{idPlan}")
    public ResponseEntity<Void> eliminarPlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idPlan) {
        planService.eliminarPlan(alias, idPlan);
        return ResponseEntity.noContent().build();
    }

    /**
     * Buscar planes por nombre
     * GET /api/planes/buscar?query=vacuna
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<PlanResponse>> buscarPlanes(
            @RequestHeader("alias") String alias,
            @RequestParam String query) {
        List<PlanResponse> planes = planService.buscarPlanes(alias, query);
        return ResponseEntity.ok(planes);
    }

    // ==================== RECORDATORIOS DE PLAN ====================

    /**
     * Obtener todos los recordatorios de un plan
     * GET /api/planes/{idPlan}/recordatorios
     */
    @GetMapping("/{idPlan}/recordatorios")
    public ResponseEntity<List<RecordatorioPlanResponse>> obtenerRecordatoriosDePlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idPlan) {
        List<RecordatorioPlanResponse> recordatorios = planService.obtenerRecordatoriosDePlan(alias, idPlan);
        return ResponseEntity.ok(recordatorios);
    }

    /**
     * Crear un recordatorio dentro de un plan
     * POST /api/planes/recordatorios
     */
    @PostMapping("/recordatorios")
    public ResponseEntity<RecordatorioPlanResponse> crearRecordatorioDePlan(
            @RequestHeader("alias") String alias,
            @RequestBody RecordatorioPlanRequest request) {
        RecordatorioPlanResponse recordatorio = planService.crearRecordatorioDePlan(alias, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(recordatorio);
    }

    /**
     * Actualizar un recordatorio de plan
     * PUT /api/planes/recordatorios/{idRecordatorioPlan}
     */
    @PutMapping("/recordatorios/{idRecordatorioPlan}")
    public ResponseEntity<RecordatorioPlanResponse> actualizarRecordatorioDePlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idRecordatorioPlan,
            @RequestBody RecordatorioPlanRequest request) {
        RecordatorioPlanResponse recordatorio = planService.actualizarRecordatorioDePlan(alias, idRecordatorioPlan, request);
        return ResponseEntity.ok(recordatorio);
    }

    /**
     * Eliminar un recordatorio de plan
     * DELETE /api/planes/recordatorios/{idRecordatorioPlan}
     */
    @DeleteMapping("/recordatorios/{idRecordatorioPlan}")
    public ResponseEntity<Void> eliminarRecordatorioDePlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idRecordatorioPlan) {
        planService.eliminarRecordatorioDePlan(alias, idRecordatorioPlan);
        return ResponseEntity.noContent().build();
    }

    /**
     * Completar un recordatorio de plan
     * PUT /api/planes/recordatorios/{idRecordatorioPlan}/completar
     */
    @PutMapping("/recordatorios/{idRecordatorioPlan}/completar")
    public ResponseEntity<RecordatorioPlanResponse> completarRecordatorioDePlan(
            @RequestHeader("alias") String alias,
            @PathVariable Long idRecordatorioPlan) {
        RecordatorioPlanResponse recordatorio = planService.completarRecordatorioDePlan(alias, idRecordatorioPlan);
        return ResponseEntity.ok(recordatorio);
    }

    /**
     * Obtener recordatorios cercanos (próximas 24 horas)
     * GET /api/planes/recordatorios/cercanos
     */
    @GetMapping("/recordatorios/cercanos")
    public ResponseEntity<List<RecordatorioPlanResponse>> obtenerRecordatoriosCercanos(
            @RequestHeader("alias") String alias) {
        List<RecordatorioPlanResponse> recordatorios = planService.obtenerRecordatoriosCercanosGlobal(alias);
        return ResponseEntity.ok(recordatorios);
    }

    /**
     * Obtener recordatorios PENDIENTES del usuario (todos los planes)
     * GET /api/planes/recordatorios/pendientes
     */
    @GetMapping("/recordatorios/pendientes")
    public ResponseEntity<List<RecordatorioPlanResponse>> obtenerRecordatoriosPendientes(
            @RequestHeader("alias") String alias) {
        List<RecordatorioPlanResponse> recordatorios = planService.obtenerRecordatoriosPendientes(alias);
        return ResponseEntity.ok(recordatorios);
    }

    /**
     * Obtener recordatorios VENCIDOS del usuario (todos los planes)
     * GET /api/planes/recordatorios/vencidos
     */
    @GetMapping("/recordatorios/vencidos")
    public ResponseEntity<List<RecordatorioPlanResponse>> obtenerRecordatoriosVencidos(
            @RequestHeader("alias") String alias) {
        List<RecordatorioPlanResponse> recordatorios = planService.obtenerRecordatoriosVencidos(alias);
        return ResponseEntity.ok(recordatorios);
    }

    /**
     * Obtener recordatorios COMPLETADOS del usuario (todos los planes)
     * GET /api/planes/recordatorios/completados
     */
    @GetMapping("/recordatorios/completados")
    public ResponseEntity<List<RecordatorioPlanResponse>> obtenerRecordatoriosCompletados(
            @RequestHeader("alias") String alias) {
        List<RecordatorioPlanResponse> recordatorios = planService.obtenerRecordatoriosCompletados(alias);
        return ResponseEntity.ok(recordatorios);
    }

    // ==================== MANEJO DE ERRORES ====================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        ErrorResponse error = new ErrorResponse("Error interno del servidor");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    /**
     * Crear siguiente recordatorio de plan (para repeticiones)
     * POST /api/planes/recordatorios/{idRecordatorioPlan}/crear-siguiente
     */
    @PostMapping("/recordatorios/{idRecordatorioPlan}/crear-siguiente")
    public ResponseEntity<RecordatorioPlanResponse> crearSiguienteRecordatorioPlan(
        @RequestHeader("alias") String alias,
        @PathVariable Long idRecordatorioPlan) {
        try {
            RecordatorioPlanResponse recordatorio = planService.crearSiguienteRecordatorioPlan(alias, idRecordatorioPlan);
            return ResponseEntity.status(HttpStatus.CREATED).body(recordatorio);
        } catch (Exception e) {
            System.err.println("❌ Error al crear siguiente recordatorio: " + e.getMessage());
            throw e;
        }
    }


    // DTO interno para errores
    private record ErrorResponse(String mensaje) {}
}
