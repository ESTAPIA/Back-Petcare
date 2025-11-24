package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.dto.*;
import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final RecordatorioPlanRepository recordatorioPlanRepository;
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;

    // ==================== PLANES ====================

    @Transactional(readOnly = true)
    public List<PlanResponse> obtenerPlanes(String alias) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        List<Plan> planes = planRepository.findByUsuarioAndActivoTrueOrderByFechaCreacionDesc(usuario);
        return planes.stream()
                .map(this::convertirAPlanResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> obtenerPlanesPorMascota(String alias, Long idMascota) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Mascota mascota = buscarMascotaPorId(idMascota, usuario);
        List<Plan> planes = planRepository.findByUsuarioAndMascotaAndActivoTrueOrderByFechaCreacionDesc(usuario, mascota);
        return planes.stream()
                .map(this::convertirAPlanResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PlanResponse obtenerPlanPorId(String alias, Long idPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Plan plan = buscarPlanPorId(idPlan, usuario);
        return convertirAPlanResponse(plan);
    }

    @Transactional
    public PlanResponse crearPlan(String alias, PlanRequest request) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Mascota mascota = buscarMascotaPorId(request.getIdMascota(), usuario);

        // Validar que no exista un plan con el mismo nombre para esa mascota
        if (planRepository.existsByNombreAndMascotaAndActivoTrue(request.getNombre(), mascota)) {
            throw new IllegalArgumentException("Ya existe un plan con ese nombre para esta mascota");
        }

        Plan plan = Plan.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .icono(request.getIcono())
                .mascota(mascota)
                .usuario(usuario)
                .activo(true)
                .build();

        plan = planRepository.save(plan);
        return convertirAPlanResponse(plan);
    }

    @Transactional
    public PlanResponse actualizarPlan(String alias, Long idPlan, PlanRequest request) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Plan plan = buscarPlanPorId(idPlan, usuario);

        // Si cambia el nombre, validar que no exista otro plan con ese nombre
        if (!plan.getNombre().equals(request.getNombre())) {
            if (planRepository.existsByNombreAndMascotaAndActivoTrue(request.getNombre(), plan.getMascota())) {
                throw new IllegalArgumentException("Ya existe un plan con ese nombre para esta mascota");
            }
        }

        plan.setNombre(request.getNombre());
        plan.setDescripcion(request.getDescripcion());
        plan.setIcono(request.getIcono());
        plan.setFechaActualizacion(Instant.now());

        plan = planRepository.save(plan);
        return convertirAPlanResponse(plan);
    }

    @Transactional
    public void eliminarPlan(String alias, Long idPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Plan plan = buscarPlanPorId(idPlan, usuario);
        
        // Soft delete
        plan.setActivo(false);
        planRepository.save(plan);

        // También desactivar todos los recordatorios del plan
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findByPlanAndActivoTrueOrderByFechaHoraAsc(plan);
        recordatorios.forEach(r -> r.setActivo(false));
        recordatorioPlanRepository.saveAll(recordatorios);
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> buscarPlanes(String alias, String query) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        List<Plan> planes = planRepository.buscarPorNombre(usuario, query);
        return planes.stream()
                .map(this::convertirAPlanResponse)
                .collect(Collectors.toList());
    }

    // ==================== RECORDATORIOS DE PLAN ====================

    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosDePlan(String alias, Long idPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Plan plan = buscarPlanPorId(idPlan, usuario);
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findByPlanAndActivoTrueOrderByFechaHoraAsc(plan);
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RecordatorioPlanResponse crearRecordatorioDePlan(String alias, RecordatorioPlanRequest request) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Plan plan = buscarPlanPorId(request.getIdPlan(), usuario);

        // ✅ VALIDAR: No permitir recordatorios duplicados en el mismo plan
        if (recordatorioPlanRepository.existsByTituloAndPlanAndActivoTrue(request.getTitulo(), plan)) {
            throw new IllegalArgumentException("Ya existe un recordatorio con ese título en este plan");
        }

        RecordatorioPlan recordatorio = RecordatorioPlan.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .fechaHora(request.getFechaHora())
                .tipo(RecordatorioPlan.TipoRecordatorio.valueOf(request.getTipo()))
                .repetir(RecordatorioPlan.Repeticion.valueOf(request.getRepetir()))
                .notas(request.getNotas())
                .plan(plan)
                .usuario(usuario)
                .activo(true)
                .esCompletado(false)
                .esVencido(false)
                .esCercano(false)
                .build();

        // Calcular si es cercano o vencido
        actualizarEstadosRecordatorio(recordatorio);

        recordatorio = recordatorioPlanRepository.save(recordatorio);
        return convertirARecordatorioPlanResponse(recordatorio);
    }

    @Transactional
    public RecordatorioPlanResponse actualizarRecordatorioDePlan(String alias, Long idRecordatorioPlan, RecordatorioPlanRequest request) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        RecordatorioPlan recordatorio = recordatorioPlanRepository
                .findByIdRecordatorioPlanAndUsuario(idRecordatorioPlan, usuario)
                .orElseThrow(() -> new IllegalArgumentException("Recordatorio no encontrado"));

        // ✅ VALIDAR: Solo si cambió el título, verificar que no exista otro con ese nombre
        if (!recordatorio.getTitulo().equals(request.getTitulo())) {
            if (recordatorioPlanRepository.existsByTituloAndPlanAndActivoTrue(request.getTitulo(), recordatorio.getPlan())) {
                throw new IllegalArgumentException("Ya existe un recordatorio con ese título en este plan");
            }
        }

        recordatorio.setTitulo(request.getTitulo());
        recordatorio.setDescripcion(request.getDescripcion());
        recordatorio.setFechaHora(request.getFechaHora());
        recordatorio.setTipo(RecordatorioPlan.TipoRecordatorio.valueOf(request.getTipo()));
        recordatorio.setRepetir(RecordatorioPlan.Repeticion.valueOf(request.getRepetir()));
        recordatorio.setNotas(request.getNotas());
        recordatorio.setFechaActualizacion(Instant.now());

        actualizarEstadosRecordatorio(recordatorio);

        recordatorio = recordatorioPlanRepository.save(recordatorio);
        return convertirARecordatorioPlanResponse(recordatorio);
    }

    @Transactional
    public void eliminarRecordatorioDePlan(String alias, Long idRecordatorioPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        RecordatorioPlan recordatorio = recordatorioPlanRepository
                .findByIdRecordatorioPlanAndUsuario(idRecordatorioPlan, usuario)
                .orElseThrow(() -> new IllegalArgumentException("Recordatorio no encontrado"));

        recordatorio.setActivo(false);
        recordatorioPlanRepository.save(recordatorio);
    }

    // ✅ ACTUALIZADO: Completar recordatorio con lógica de repetición
    @Transactional
    public RecordatorioPlanResponse completarRecordatorioDePlan(String alias, Long idRecordatorioPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        RecordatorioPlan recordatorio = recordatorioPlanRepository
                .findByIdRecordatorioPlanAndUsuario(idRecordatorioPlan, usuario)
                .orElseThrow(() -> new IllegalArgumentException("Recordatorio no encontrado"));

        recordatorio.setEsCompletado(true);
        recordatorio.setFechaCompletado(Instant.now());
        recordatorio.setEsCercano(false);
        recordatorio.setEsVencido(false);

        recordatorio = recordatorioPlanRepository.save(recordatorio);
        
        RecordatorioPlanResponse response = convertirARecordatorioPlanResponse(recordatorio);
        
        // ✅ NUEVO: Verificar si tiene repetición y calcular siguiente fecha
        if (recordatorio.getRepetir() != RecordatorioPlan.Repeticion.NINGUNO) {
            response.setTieneRepeticionPendiente(true);
            response.setSiguienteFecha(calcularNuevaFechaPlan(recordatorio.getFechaHora(), recordatorio.getRepetir()));
        } else {
            response.setTieneRepeticionPendiente(false);
            response.setSiguienteFecha(null);
        }

        return response;
    }

    // ✅ NUEVO: Crear siguiente recordatorio de plan
    @Transactional
    public RecordatorioPlanResponse crearSiguienteRecordatorioPlan(String alias, Long idRecordatorioPlan) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        RecordatorioPlan original = recordatorioPlanRepository
                .findByIdRecordatorioPlanAndUsuario(idRecordatorioPlan, usuario)
                .orElseThrow(() -> new IllegalArgumentException("Recordatorio no encontrado"));

        // Validar que esté completado
        if (!original.getEsCompletado()) {
            throw new IllegalArgumentException("El recordatorio debe estar completado para crear el siguiente");
        }

        // Validar que tenga repetición
        if (original.getRepetir() == RecordatorioPlan.Repeticion.NINGUNO) {
            throw new IllegalArgumentException("Este recordatorio no tiene repetición configurada");
        }

        // Crear el nuevo recordatorio con la siguiente fecha
        Instant nuevaFecha = calcularNuevaFechaPlan(original.getFechaHora(), original.getRepetir());
        
        RecordatorioPlan nuevo = RecordatorioPlan.builder()
                .titulo(original.getTitulo())
                .descripcion(original.getDescripcion())
                .fechaHora(nuevaFecha)
                .tipo(original.getTipo())
                .repetir(original.getRepetir())
                .notas(original.getNotas())
                .plan(original.getPlan())
                .usuario(usuario)
                .activo(true)
                .esCompletado(false)
                .esVencido(false)
                .esCercano(false)
                .build();

        // Actualizar estados según nueva fecha
        actualizarEstadosRecordatorio(nuevo);
        nuevo = recordatorioPlanRepository.save(nuevo);

        return convertirARecordatorioPlanResponse(nuevo);
    }

    // ✅ NUEVO: Calcular nueva fecha según repetición (igual que RecordatoriosGenerales)
    private Instant calcularNuevaFechaPlan(Instant fechaOriginal, RecordatorioPlan.Repeticion repeticion) {
        return switch (repeticion) {
            case DIARIO -> fechaOriginal.plus(1, ChronoUnit.DAYS);
            case SEMANAL -> fechaOriginal.plus(7, ChronoUnit.DAYS);
            case MENSUAL -> {
                LocalDateTime ldt = LocalDateTime.ofInstant(fechaOriginal, ZoneId.of("UTC"));
                yield ldt.plusMonths(1).atZone(ZoneId.of("UTC")).toInstant();
            }
            case ANUAL -> {
                LocalDateTime ldt = LocalDateTime.ofInstant(fechaOriginal, ZoneId.of("UTC"));
                yield ldt.plusYears(1).atZone(ZoneId.of("UTC")).toInstant();
            }
            default -> fechaOriginal;
        };
    }

    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosCercanos(String alias) {
        Usuario usuario = buscarUsuarioPorAlias(alias);
        Instant ahora = Instant.now();
        Instant fin = ahora.plusSeconds(86400); // Próximas 24 horas
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findCercanos(usuario, ahora, fin);
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtener recordatorios PENDIENTES del usuario (todos los planes)
     */
    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosPendientes(String alias) {
        Usuario usuario = obtenerUsuarioPorAlias(alias);
        
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findPendientesByUsuario(usuario);
        
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .toList();
    }

    /**
     * Obtener recordatorios CERCANOS del usuario (todos los planes)
     */
    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosCercanosGlobal(String alias) {
        Usuario usuario = obtenerUsuarioPorAlias(alias);
        
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findCercanosByUsuario(usuario);
        
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .toList();
    }

    /**
     * Obtener recordatorios VENCIDOS del usuario (todos los planes)
     */
    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosVencidos(String alias) {
        Usuario usuario = obtenerUsuarioPorAlias(alias);
        
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findVencidosByUsuario(usuario);
        
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .toList();
    }

    /**
     * Obtener recordatorios COMPLETADOS del usuario (todos los planes)
     */
    @Transactional(readOnly = true)
    public List<RecordatorioPlanResponse> obtenerRecordatoriosCompletados(String alias) {
        Usuario usuario = obtenerUsuarioPorAlias(alias);
        
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findCompletadosByUsuario(usuario);
        
        return recordatorios.stream()
                .map(this::convertirARecordatorioPlanResponse)
                .toList();
    }

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Obtener usuario por alias (método auxiliar reutilizable)
     */
    private Usuario obtenerUsuarioPorAlias(String alias) {
        return usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + alias));
    }

    private Usuario buscarUsuarioPorAlias(String alias) {
        return usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    private Mascota buscarMascotaPorId(Long idMascota, Usuario usuario) {
        return mascotaRepository.findByIdMascotaAndUsuarioId(idMascota, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada"));
    }

    private Plan buscarPlanPorId(Long idPlan, Usuario usuario) {
        return planRepository.findByIdPlanAndUsuario(idPlan, usuario)
                .orElseThrow(() -> new IllegalArgumentException("Plan no encontrado"));
    }

    private void actualizarEstadosRecordatorio(RecordatorioPlan recordatorio) {
        Instant ahora = Instant.now();
        Instant fechaRecordatorio = recordatorio.getFechaHora();

        if (fechaRecordatorio.isBefore(ahora)) {
            recordatorio.setEsVencido(true);
            recordatorio.setEsCercano(false);
        } else if (fechaRecordatorio.isBefore(ahora.plusSeconds(86400))) {
            recordatorio.setEsCercano(true);
            recordatorio.setEsVencido(false);
        } else {
            recordatorio.setEsCercano(false);
            recordatorio.setEsVencido(false);
        }
    }

    private PlanResponse convertirAPlanResponse(Plan plan) {
        // ✅ CORREGIDO: Calcular pendientes de forma segura
        Long total = recordatorioPlanRepository.countByPlanAndActivoTrue(plan);
        Long completados = recordatorioPlanRepository.countByPlanAndActivoTrueAndEsCompletadoTrue(plan);
        Long pendientes = total - completados;
        
        Integer porcentaje = 0;
        if (total > 0) {
            porcentaje = (int) Math.round((completados * 100.0) / total);
        }

        // Obtener próximo recordatorio
        RecordatorioPlan proximoRecordatorio = recordatorioPlanRepository
                .findProximoPendienteByPlan(plan, Instant.now())
                .orElse(null);

        return PlanResponse.builder()
                .idPlan(plan.getIdPlan())
                .nombre(plan.getNombre())
                .descripcion(plan.getDescripcion())
                .icono(plan.getIcono())
                .mascota(convertirAMascotaSimple(plan.getMascota()))
                .totalRecordatorios(total.intValue())
                .completados(completados.intValue())
                .pendientes(pendientes.intValue())
                .porcentajeProgreso(porcentaje)
                .proximoRecordatorio(proximoRecordatorio != null ? 
                        convertirARecordatorioPlanSimple(proximoRecordatorio) : null)
                .activo(plan.getActivo())
                .fechaCreacion(plan.getFechaCreacion())
                .fechaActualizacion(plan.getFechaActualizacion())
                .build();
    }

    private PlanResponse.MascotaSimpleResponse convertirAMascotaSimple(Mascota mascota) {
        return PlanResponse.MascotaSimpleResponse.builder()
                .idMascota(mascota.getIdMascota())
                .nombre(mascota.getNombre())
                .especie(mascota.getEspecie())
                .foto(mascota.getFotoUrl())
                .build();
    }

    private PlanResponse.RecordatorioPlanSimpleResponse convertirARecordatorioPlanSimple(RecordatorioPlan recordatorio) {
        return PlanResponse.RecordatorioPlanSimpleResponse.builder()
                .idRecordatorioPlan(recordatorio.getIdRecordatorioPlan())
                .titulo(recordatorio.getTitulo())
                .fechaHora(recordatorio.getFechaHora())
                .tipo(recordatorio.getTipo().name())
                .esCompletado(recordatorio.getEsCompletado())
                .esCercano(recordatorio.getEsCercano())
                .esVencido(recordatorio.getEsVencido())
                .build();
    }

    // ✅ ACTUALIZADO: Incluir campos de repetición
    private RecordatorioPlanResponse convertirARecordatorioPlanResponse(RecordatorioPlan recordatorio) {
        return RecordatorioPlanResponse.builder()
                .idRecordatorioPlan(recordatorio.getIdRecordatorioPlan())
                .titulo(recordatorio.getTitulo())
                .descripcion(recordatorio.getDescripcion())
                .fechaHora(recordatorio.getFechaHora())
                .tipo(recordatorio.getTipo().name())
                .repetir(recordatorio.getRepetir().name())
                .notas(recordatorio.getNotas())
                .plan(convertirAPlanSimple(recordatorio.getPlan()))
                .activo(recordatorio.getActivo())
                .esCompletado(recordatorio.getEsCompletado())
                .fechaCompletado(recordatorio.getFechaCompletado())
                .esVencido(recordatorio.getEsVencido())
                .esCercano(recordatorio.getEsCercano())
                .fechaCreacion(recordatorio.getFechaCreacion())
                .fechaActualizacion(recordatorio.getFechaActualizacion())
                // ✅ Por defecto false/null, se setean en completar si aplica
                .tieneRepeticionPendiente(false)
                .siguienteFecha(null)
                .build();
    }

    private RecordatorioPlanResponse.PlanSimpleResponse convertirAPlanSimple(Plan plan) {
        return RecordatorioPlanResponse.PlanSimpleResponse.builder()
                .idPlan(plan.getIdPlan())
                .nombre(plan.getNombre())
                .icono(plan.getIcono())
                .mascota(convertirAMascotaSimpleRecordatorio(plan.getMascota()))
                .build();
    }

    private RecordatorioPlanResponse.MascotaSimpleResponse convertirAMascotaSimpleRecordatorio(Mascota mascota) {
        return RecordatorioPlanResponse.MascotaSimpleResponse.builder()
                .idMascota(mascota.getIdMascota())
                .nombre(mascota.getNombre())
                .especie(mascota.getEspecie())
                .foto(mascota.getFotoUrl())
                .build();
    }
}
