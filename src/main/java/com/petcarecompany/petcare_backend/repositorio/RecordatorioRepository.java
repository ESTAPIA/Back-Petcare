package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.RecordatorioGeneral;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecordatorioRepository extends JpaRepository<RecordatorioGeneral, Long> {
    
    // Todos los recordatorios activos del usuario
    List<RecordatorioGeneral> findByUsuarioIdAndActivoTrueOrderByFechaHoraAsc(Long usuarioId);
    
    // Recordatorios cercanos (esCercano = true Y esCompletado = false)
    @Query("SELECT r FROM RecordatorioGeneral r WHERE r.usuario.id = ?1 AND r.esCercano = true AND r.esCompletado = false AND r.activo = true ORDER BY r.fechaHora ASC")
    List<RecordatorioGeneral> findCercanos(Long usuarioId);
    
    // Recordatorios vencidos (esVencido = true Y esCompletado = false)
    @Query("SELECT r FROM RecordatorioGeneral r WHERE r.usuario.id = ?1 AND r.esVencido = true AND r.esCompletado = false AND r.activo = true ORDER BY r.fechaHora DESC")
    List<RecordatorioGeneral> findVencidos(Long usuarioId);
    
    // Recordatorios pendientes (incluye cercanos) - TODOS los que no están completados ni vencidos
    @Query("SELECT r FROM RecordatorioGeneral r WHERE r.usuario.id = ?1 AND r.esPendiente = true AND r.esVencido = false AND r.esCompletado = false AND r.activo = true ORDER BY r.fechaHora ASC")
    List<RecordatorioGeneral> findPendientes(Long usuarioId);
    
    // Recordatorios completados (esCompletado = true)
    @Query("SELECT r FROM RecordatorioGeneral r WHERE r.usuario.id = ?1 AND r.esCompletado = true AND r.activo = true ORDER BY r.fechaCompletado DESC")
    List<RecordatorioGeneral> findCompletados(Long usuarioId);
    
    // Buscar recordatorio por ID y usuario
    Optional<RecordatorioGeneral> findByIdRecordatorioAndUsuarioId(Long idRecordatorio, Long usuarioId);
    
    // Para job scheduler: todos los no completados
    @Query("SELECT r FROM RecordatorioGeneral r WHERE r.esCompletado = false AND r.activo = true")
    List<RecordatorioGeneral> findRecordatoriosNoCompletados();

    List<RecordatorioGeneral> findByUsuarioAndFechaHoraAfterAndActivoTrueOrderByFechaHoraAsc(Usuario usuario, Instant fechaHora);

    // ✅ CORRECTO: Verificar duplicados por USUARIO y TÍTULO (NO por mascota)
    boolean existsByTituloAndUsuarioAndActivoTrue(String titulo, Usuario usuario);
}
