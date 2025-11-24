package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.RecordatorioRepository;
import com.petcarecompany.petcare_backend.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;  // ✅ Nuevo import
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecordatorioService {

    private final RecordatorioRepository recordatorioRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public RecordatorioResponse crearRecordatorio(String alias, RecordatorioRequest request) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // ✅ VALIDAR: No permitir recordatorios duplicados para el USUARIO (no por mascota)
        if (recordatorioRepository.existsByTituloAndUsuarioAndActivoTrue(request.getTitulo(), usuario)) {
            throw new IllegalArgumentException("Ya existe un recordatorio con ese título");
        }

        RecordatorioGeneral recordatorio = new RecordatorioGeneral();
        recordatorio.setUsuario(usuario);
        recordatorio.setTitulo(request.getTitulo());
        recordatorio.setDescripcion(request.getDescripcion());
        recordatorio.setFechaHora(request.getFechaHora());
        recordatorio.setTipo(request.getTipo() != null ? request.getTipo() : RecordatorioGeneral.TipoRecordatorio.OTRO);
        recordatorio.setRepetir(request.getRepetir() != null ? request.getRepetir() : RecordatorioGeneral.Repeticion.NINGUNO);
        recordatorio.setNotas(request.getNotas());
        
        calcularFlags(recordatorio, request.getFechaHora());
        recordatorio.setActivo(true);

        recordatorio = recordatorioRepository.save(recordatorio);
        log.info("Recordatorio creado: {} para usuario: {}", recordatorio.getIdRecordatorio(), alias);
        
        return convertirAResponse(recordatorio);
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerTodos(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return recordatorioRepository.findByUsuarioIdAndActivoTrueOrderByFechaHoraAsc(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerCercanos(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return recordatorioRepository.findCercanos(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerVencidos(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return recordatorioRepository.findVencidos(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerPendientes(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return recordatorioRepository.findPendientes(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerCompletados(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return recordatorioRepository.findCompletados(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RecordatorioResponse obtenerPorId(String alias, Long idRecordatorio) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RecordatorioGeneral recordatorio = recordatorioRepository
                .findByIdRecordatorioAndUsuarioId(idRecordatorio, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado"));

        return convertirAResponse(recordatorio);
    }

    @Transactional
    public RecordatorioResponse actualizarRecordatorio(String alias, Long idRecordatorio, RecordatorioRequest request) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RecordatorioGeneral recordatorio = recordatorioRepository.findById(idRecordatorio)
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado"));

        if (!recordatorio.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permisos para modificar este recordatorio");
        }

        // ✅ VALIDAR: Solo si cambió el título, verificar duplicados por USUARIO
        if (!recordatorio.getTitulo().equals(request.getTitulo())) {
            if (recordatorioRepository.existsByTituloAndUsuarioAndActivoTrue(request.getTitulo(), usuario)) {
                throw new IllegalArgumentException("Ya existe un recordatorio con ese título");
            }
        }

        recordatorio.setTitulo(request.getTitulo());
        recordatorio.setDescripcion(request.getDescripcion());
        recordatorio.setFechaHora(request.getFechaHora());
        recordatorio.setTipo(request.getTipo() != null ? request.getTipo() : RecordatorioGeneral.TipoRecordatorio.OTRO);
        recordatorio.setRepetir(request.getRepetir() != null ? request.getRepetir() : RecordatorioGeneral.Repeticion.NINGUNO);
        recordatorio.setNotas(request.getNotas());
        
        calcularFlags(recordatorio, request.getFechaHora());

        recordatorio = recordatorioRepository.save(recordatorio);
        log.info("Recordatorio actualizado: {}", idRecordatorio);
        
        return convertirAResponse(recordatorio);
    }

    @Transactional
    public RecordatorioResponse marcarComoCompletado(String alias, Long idRecordatorio) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RecordatorioGeneral recordatorio = recordatorioRepository
                .findByIdRecordatorioAndUsuarioId(idRecordatorio, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado"));

        // ✅ Marcar como completado con Instant.now()
        recordatorio.setEsCompletado(true);
        recordatorio.setFechaCompletado(Instant.now());
        
        // Resetear otros flags
        recordatorio.setEsPendiente(false);
        recordatorio.setEsCercano(false);
        recordatorio.setEsVencido(false);

        recordatorio = recordatorioRepository.save(recordatorio);
        log.info("Recordatorio marcado como completado: {}", idRecordatorio);
        
        RecordatorioResponse response = convertirAResponse(recordatorio);
        
        // ✨ CAMBIO: Ya NO crea automáticamente, solo informa
        if (recordatorio.getRepetir() != RecordatorioGeneral.Repeticion.NINGUNO) {
            response.setTieneRepeticionPendiente(true);
            response.setSiguienteFecha(calcularNuevaFecha(recordatorio.getFechaHora(), recordatorio.getRepetir()));
            log.info("Recordatorio completado tiene repetición pendiente. Siguiente fecha: {}", response.getSiguienteFecha());
        } else {
            response.setTieneRepeticionPendiente(false);
        }
        
        return response;
    }

    @Transactional
    public RecordatorioResponse crearSiguienteRecordatorio(String alias, Long idRecordatorioCompletado) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RecordatorioGeneral original = recordatorioRepository
                .findByIdRecordatorioAndUsuarioId(idRecordatorioCompletado, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado"));

        // Validar que esté completado
        if (!original.getEsCompletado()) {
            throw new RuntimeException("El recordatorio debe estar completado para crear el siguiente");
        }

        // Validar que tenga repetición
        if (original.getRepetir() == RecordatorioGeneral.Repeticion.NINGUNO) {
            throw new RuntimeException("Este recordatorio no tiene repetición configurada");
        }

        // ✅ Crear el nuevo recordatorio con Instant
        Instant nuevaFecha = calcularNuevaFecha(original.getFechaHora(), original.getRepetir());

        RecordatorioGeneral nuevo = new RecordatorioGeneral();
        nuevo.setUsuario(original.getUsuario());
        nuevo.setTitulo(original.getTitulo());
        nuevo.setDescripcion(original.getDescripcion());
        nuevo.setFechaHora(nuevaFecha);
        nuevo.setTipo(original.getTipo());
        nuevo.setRepetir(original.getRepetir());
        nuevo.setNotas(original.getNotas());
        nuevo.setActivo(true);
        
        // Calcular flags para el nuevo recordatorio
        calcularFlags(nuevo, nuevaFecha);

        nuevo = recordatorioRepository.save(nuevo);
        log.info("Siguiente recordatorio creado manualmente: {} para fecha: {}", nuevo.getIdRecordatorio(), nuevaFecha);
        
        return convertirAResponse(nuevo);
    }

    // ✅ ACTUALIZADO: calcularNuevaFecha con Instant
    private Instant calcularNuevaFecha(Instant fechaOriginal, RecordatorioGeneral.Repeticion repeticion) {
        return switch (repeticion) {
            case DIARIO -> fechaOriginal.plus(1, ChronoUnit.DAYS);
            case SEMANAL -> fechaOriginal.plus(7, ChronoUnit.DAYS);
            case MENSUAL -> {
                // Para meses/años usamos LocalDateTime temporalmente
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

    private RecordatorioResponse convertirAResponse(RecordatorioGeneral recordatorio) {
        RecordatorioResponse response = new RecordatorioResponse();
        response.setIdRecordatorio(recordatorio.getIdRecordatorio());
        response.setTitulo(recordatorio.getTitulo());
        response.setDescripcion(recordatorio.getDescripcion());
        response.setFechaHora(recordatorio.getFechaHora());  // ✅ Instant se serializa automáticamente
        response.setTipo(recordatorio.getTipo());
        response.setRepetir(recordatorio.getRepetir());
        response.setEsPendiente(recordatorio.getEsPendiente());
        response.setEsCercano(recordatorio.getEsCercano());
        response.setEsVencido(recordatorio.getEsVencido());
        response.setEsCompletado(recordatorio.getEsCompletado());
        response.setNotificacionEnviada(recordatorio.getNotificacionEnviada());
        response.setFechaCompletado(recordatorio.getFechaCompletado());
        response.setNotas(recordatorio.getNotas());
        response.setFechaCreacion(recordatorio.getFechaCreacion());
        response.setTieneRepeticionPendiente(false);
        response.setSiguienteFecha(null);
        return response;
    }

    // ✅ ACTUALIZADO: calcularFlags con Instant
    private void calcularFlags(RecordatorioGeneral recordatorio, Instant fechaHora) {
        Instant ahora = Instant.now();
        Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);

        if (fechaHora.isBefore(ahora)) {
            // Ya pasó
            recordatorio.setEsPendiente(false);
            recordatorio.setEsCercano(false);
            recordatorio.setEsVencido(true);
        } else if (fechaHora.isBefore(dentro24h)) {
            // Próximas 24 horas: es PENDIENTE Y CERCANO
            recordatorio.setEsPendiente(true);
            recordatorio.setEsCercano(true);
            recordatorio.setEsVencido(false);
        } else {
            // Más de 24h: solo PENDIENTE
            recordatorio.setEsPendiente(true);
            recordatorio.setEsCercano(false);
            recordatorio.setEsVencido(false);
        }
        
        recordatorio.setEsCompletado(false);
    }

    @Transactional
    public void eliminarRecordatorio(String alias, Long idRecordatorio) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        RecordatorioGeneral recordatorio = recordatorioRepository
                .findByIdRecordatorioAndUsuarioId(idRecordatorio, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Recordatorio no encontrado"));

        recordatorio.setActivo(false);
        recordatorioRepository.save(recordatorio);
        log.info("Recordatorio eliminado (soft delete): {}", idRecordatorio);
    }
    /**
     * Obtiene solo los recordatorios que deben tener notificación programada:
     * - Pendientes
     * - Cercanos
     * - Con fecha futura
     * - NO completados
     */
    @Transactional(readOnly = true)
    public List<RecordatorioResponse> obtenerParaSincronizacion(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Instant ahora = Instant.now();
        Instant limiteCercano = ahora.plus(7, ChronoUnit.DAYS);
        
        // Obtener todos los pendientes con fecha futura y activos
        List<RecordatorioGeneral> recordatorios = recordatorioRepository
            .findByUsuarioAndFechaHoraAfterAndActivoTrueOrderByFechaHoraAsc(usuario, ahora);
        
        // Filtrar solo los que están pendientes o cercanos (no vencidos ni completados)
        return recordatorios.stream()
            .filter(r -> {
                boolean esPendiente = r.getFechaHora().isAfter(ahora);
                boolean esCercano = r.getFechaHora().isBefore(limiteCercano);
                boolean noCompletado = r.getFechaCompletado() == null;
                
                // Incluir si está cercano (dentro de 7 días) y no está completado
                return esCercano && noCompletado;
            })
            .map(this::convertirAResponse)
            .collect(Collectors.toList());
    }

    
}