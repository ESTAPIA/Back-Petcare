package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    List<Mascota> findByUsuarioIdAndActivoTrue(Long usuarioId);
    List<Mascota> findByUsuarioId(Long usuarioId);
    Optional<Mascota> findByIdMascotaAndUsuarioId(Long idMascota, Long usuarioId);
    List<Mascota> findByUsuarioIdAndEspecieAndActivoTrue(Long usuarioId, String especie);
    
    // Obtener especies personalizadas únicas
    @Query("SELECT DISTINCT m.especie FROM Mascota m WHERE m.especiePersonalizada = true AND m.activo = true")
    List<String> findEspeciesPersonalizadas();
    
    // Obtener razas personalizadas únicas por especie
    @Query("SELECT DISTINCT m.raza FROM Mascota m WHERE m.razaPersonalizada = true AND m.especie = ?1 AND m.activo = true")
    List<String> findRazasPersonalizadasPorEspecie(String especie);
}
