package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.RecordatorioPlan;
import com.petcarecompany.petcare_backend.modelo.Plan;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecordatorioPlanRepository extends JpaRepository<RecordatorioPlan, Long> {

    // ✅ Buscar todos los recordatorios de un plan
    List<RecordatorioPlan> findByPlanAndActivoTrueOrderByFechaHoraAsc(Plan plan);

    // ✅ Buscar recordatorios de un usuario
    List<RecordatorioPlan> findByUsuarioAndActivoTrueOrderByFechaHoraDesc(Usuario usuario);

    // ✅ Buscar recordatorio específico de un usuario
    Optional<RecordatorioPlan> findByIdRecordatorioPlanAndUsuario(Long idRecordatorioPlan, Usuario usuario);

    // ✅ Buscar recordatorios pendientes de un plan
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.plan = :plan AND r.activo = true " +
           "AND r.esCompletado = false ORDER BY r.fechaHora ASC")
    List<RecordatorioPlan> findPendientesByPlan(@Param("plan") Plan plan);

    // ✅ Buscar recordatorios completados de un plan
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.plan = :plan AND r.activo = true " +
           "AND r.esCompletado = true ORDER BY r.fechaCompletado DESC")
    List<RecordatorioPlan> findCompletadosByPlan(@Param("plan") Plan plan);

       @Query(value = "SELECT * FROM recordatorios_planes r " +
                     "WHERE r.id_plan = :#{#plan.idPlan} " +
                     "AND r.activo = true " +
                     "AND r.es_completado = false " +
                     "AND r.fecha_hora > :ahora " +
                     "ORDER BY r.fecha_hora ASC " +
                     "LIMIT 1", 
              nativeQuery = true)
       Optional<RecordatorioPlan> findProximoPendienteByPlan(@Param("plan") Plan plan, @Param("ahora") Instant ahora);

    // ✅ Buscar recordatorios cercanos (próximas 24 horas)
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = false AND r.fechaHora BETWEEN :inicio AND :fin " +
           "ORDER BY r.fechaHora ASC")
    List<RecordatorioPlan> findCercanos(@Param("usuario") Usuario usuario, 
                                        @Param("inicio") Instant inicio, 
                                        @Param("fin") Instant fin);

    // ✅ Buscar recordatorios vencidos
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = false AND r.fechaHora < :ahora " +
           "ORDER BY r.fechaHora DESC")
    List<RecordatorioPlan> findVencidos(@Param("usuario") Usuario usuario, @Param("ahora") Instant ahora);

    // ✅ NUEVO: Buscar recordatorios pendientes del usuario (no completados, no vencidos)
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = false AND r.esVencido = false " +
           "ORDER BY r.fechaHora ASC")
    List<RecordatorioPlan> findPendientesByUsuario(@Param("usuario") Usuario usuario);

    // ✅ NUEVO: Buscar recordatorios cercanos del usuario (esCercano = true)
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = false AND r.esCercano = true " +
           "ORDER BY r.fechaHora ASC")
    List<RecordatorioPlan> findCercanosByUsuario(@Param("usuario") Usuario usuario);

    // ✅ NUEVO: Buscar recordatorios vencidos del usuario (esVencido = true)
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = false AND r.esVencido = true " +
           "ORDER BY r.fechaHora DESC")
    List<RecordatorioPlan> findVencidosByUsuario(@Param("usuario") Usuario usuario);

    // ✅ NUEVO: Buscar recordatorios completados del usuario
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND r.esCompletado = true " +
           "ORDER BY r.fechaCompletado DESC")
    List<RecordatorioPlan> findCompletadosByUsuario(@Param("usuario") Usuario usuario);

    // ✅ Contar recordatorios de un plan
    Long countByPlanAndActivoTrue(Plan plan);

    // ✅ Contar completados de un plan
    Long countByPlanAndActivoTrueAndEsCompletadoTrue(Plan plan);

    // ✅ Contar pendientes de un plan
    @Query("SELECT COUNT(r) FROM RecordatorioPlan r WHERE r.plan = :plan AND r.activo = true " +
           "AND r.esCompletado = false")
    Long countPendientesByPlan(@Param("plan") Plan plan);

    // ✅ Buscar por título (búsqueda)
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
           "AND LOWER(r.titulo) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY r.fechaHora DESC")
    List<RecordatorioPlan> buscarPorTitulo(@Param("usuario") Usuario usuario, @Param("query") String query);

    // ✅ Verificar si existe un recordatorio con ese título en ese plan
    boolean existsByTituloAndPlanAndActivoTrue(String titulo, Plan plan);

    // ✅ Para el scheduler: todos los recordatorios NO completados
    @Query("SELECT r FROM RecordatorioPlan r WHERE r.esCompletado = false AND r.activo = true")
    List<RecordatorioPlan> findRecordatoriosNoCompletados();
}
