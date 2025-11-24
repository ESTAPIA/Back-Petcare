package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.modelo.EspecieResponse;
import com.petcarecompany.petcare_backend.modelo.RazaResponse;
import com.petcarecompany.petcare_backend.servicio.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    /**
     * Obtener todas las especies disponibles (catálogo + personalizadas)
     * GET /api/catalogos/especies
     * PÚBLICO - No requiere autenticación
     */
    @GetMapping("/especies")
    public ResponseEntity<List<EspecieResponse>> obtenerEspecies() {
        List<EspecieResponse> especies = catalogoService.obtenerTodasEspecies();
        return ResponseEntity.ok(especies);
    }

    /**
     * Obtener todas las especies incluyendo las personalizadas por usuarios
     * GET /api/catalogos/especies/todas
     * PÚBLICO - No requiere autenticación
     */
    @GetMapping("/especies/todas")
    public ResponseEntity<List<EspecieResponse>> obtenerEspeciesConPersonalizadas() {
        List<EspecieResponse> especies = catalogoService.obtenerTodasEspeciesConPersonalizadas();
        return ResponseEntity.ok(especies);
    }

    /**
     * Obtener razas por ID de especie
     * GET /api/catalogos/especies/1/razas
     * PÚBLICO - No requiere autenticación
     */
    @GetMapping("/especies/{especieId}/razas")
    public ResponseEntity<List<RazaResponse>> obtenerRazasPorEspecieId(@PathVariable Long especieId) {
        List<RazaResponse> razas = catalogoService.obtenerRazasPorEspecie(especieId);
        return ResponseEntity.ok(razas);
    }

    /**
     * Obtener razas por nombre de especie (catálogo solamente)
     * GET /api/catalogos/razas?especie=Perro
     * PÚBLICO - No requiere autenticación
     */
    @GetMapping("/razas")
    public ResponseEntity<List<RazaResponse>> obtenerRazasPorEspecieNombre(@RequestParam String especie) {
        List<RazaResponse> razas = catalogoService.obtenerRazasPorEspecieNombre(especie);
        return ResponseEntity.ok(razas);
    }

    /**
     * Obtener razas por nombre de especie (catálogo + personalizadas)
     * GET /api/catalogos/razas/todas?especie=Perro
     * PÚBLICO - No requiere autenticación
     */
    @GetMapping("/razas/todas")
    public ResponseEntity<List<RazaResponse>> obtenerRazasPorEspecieConPersonalizadas(@RequestParam String especie) {
        List<RazaResponse> razas = catalogoService.obtenerRazasPorEspecieConPersonalizadas(especie);
        return ResponseEntity.ok(razas);
    }
}
