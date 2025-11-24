package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
}
