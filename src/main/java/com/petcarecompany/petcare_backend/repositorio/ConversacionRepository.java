package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.Conversacion;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversacionRepository extends JpaRepository<Conversacion, Long> {
    
    List<Conversacion> findByUsuarioAndActivoTrueOrderByFechaActualizacionDesc(Usuario usuario);
    
    Optional<Conversacion> findByIdConversacionAndUsuarioAndActivoTrue(Long idConversacion, Usuario usuario);
}
