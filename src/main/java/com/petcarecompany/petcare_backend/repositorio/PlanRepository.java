package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.Plan;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import com.petcarecompany.petcare_backend.modelo.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {

    // ✅ Buscar todos los planes de un usuario (activos)
    List<Plan> findByUsuarioAndActivoTrueOrderByFechaCreacionDesc(Usuario usuario);

    // ✅ Buscar planes de una mascota específica
    List<Plan> findByMascotaAndActivoTrueOrderByFechaCreacionDesc(Mascota mascota);

    // ✅ Buscar planes de un usuario por mascota
    List<Plan> findByUsuarioAndMascotaAndActivoTrueOrderByFechaCreacionDesc(Usuario usuario, Mascota mascota);

    // ✅ Buscar plan específico de un usuario
    Optional<Plan> findByIdPlanAndUsuario(Long idPlan, Usuario usuario);

    // ✅ Buscar planes por nombre (búsqueda)
    @Query("SELECT p FROM Plan p WHERE p.usuario = :usuario AND p.activo = true " +
           "AND LOWER(p.nombre) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY p.fechaCreacion DESC")
    List<Plan> buscarPorNombre(@Param("usuario") Usuario usuario, @Param("query") String query);

    // ✅ Contar planes de un usuario
    Long countByUsuarioAndActivoTrue(Usuario usuario);

    // ✅ Contar planes de una mascota
    Long countByMascotaAndActivoTrue(Mascota mascota);

    // ✅ Verificar si existe un plan con ese nombre para esa mascota
    boolean existsByNombreAndMascotaAndActivoTrue(String nombre, Mascota mascota);
}
