package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.CodigoRecuperacion;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {
    
    Optional<CodigoRecuperacion> findByUsuarioAndCodigoAndUsadoFalseAndFechaExpiracionAfter(
        Usuario usuario, 
        String codigo, 
        Instant ahora
    );
    
    void deleteByUsuario(Usuario usuario);
}
