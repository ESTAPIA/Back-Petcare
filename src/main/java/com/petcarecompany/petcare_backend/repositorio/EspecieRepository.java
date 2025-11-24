package com.petcarecompany.petcare_backend.repositorio;

import com.petcarecompany.petcare_backend.modelo.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EspecieRepository extends JpaRepository<Especie, Long> {
    Optional<Especie> findByNombre(String nombre);
}
