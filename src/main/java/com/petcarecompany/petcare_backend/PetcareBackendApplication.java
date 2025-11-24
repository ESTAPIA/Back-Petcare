package com.petcarecompany.petcare_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // ← Habilitar tareas programadas
public class PetcareBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(PetcareBackendApplication.class, args);
	}

}
