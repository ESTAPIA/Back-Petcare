package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.EspecieRepository;
import com.petcarecompany.petcare_backend.repositorio.RazaRepository;
import com.petcarecompany.petcare_backend.repositorio.MascotaRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogoService {

    private final EspecieRepository especieRepository;
    private final RazaRepository razaRepository;
    private final MascotaRepository mascotaRepository;

    @PostConstruct
    @Transactional
    public void inicializarCatalogos() {
        if (especieRepository.count() == 0) {
            log.info("Inicializando catálogos de especies y razas...");
            inicializarEspeciesYRazas();
            log.info("Catálogos inicializados correctamente");
        }
    }

    private void inicializarEspeciesYRazas() {
        // PERROS
        Especie perro = new Especie();
        perro.setNombre("Perro");
        perro.setDescripcion("Canis lupus familiaris");
        perro = especieRepository.save(perro);

        crearRaza("Desconocido", "No sé qué raza es", perro);
        crearRaza("Mestizo", "Perro de raza mezclada", perro);
        crearRaza("Golden Retriever", "Perro grande, amigable y leal", perro);
        crearRaza("Labrador Retriever", "Perro activo y sociable", perro);
        crearRaza("Pastor Alemán", "Perro inteligente y protector", perro);
        crearRaza("Bulldog Francés", "Perro pequeño y compacto", perro);
        crearRaza("Beagle", "Perro cazador de tamaño mediano", perro);
        crearRaza("Poodle", "Perro inteligente y elegante", perro);
        crearRaza("Chihuahua", "Perro muy pequeño y valiente", perro);
        crearRaza("Yorkshire Terrier", "Perro pequeño de pelo largo", perro);
        crearRaza("Dachshund (Salchicha)", "Perro de cuerpo alargado", perro);
        crearRaza("Boxer", "Perro enérgico y juguetón", perro);
        crearRaza("Rottweiler", "Perro guardián fuerte y leal", perro);
        crearRaza("Husky Siberiano", "Perro de trineo energético", perro);

        // GATOS
        Especie gato = new Especie();
        gato.setNombre("Gato");
        gato.setDescripcion("Felis catus");
        gato = especieRepository.save(gato);

        crearRaza("Desconocido", "No sé qué raza es", gato);
        crearRaza("Mestizo", "Gato de raza mezclada", gato);
        crearRaza("Persa", "Gato de pelo largo y cara achatada", gato);
        crearRaza("Siamés", "Gato delgado con ojos azules", gato);
        crearRaza("Maine Coon", "Gato grande de pelo semilargo", gato);
        crearRaza("Británico de Pelo Corto", "Gato robusto y tranquilo", gato);
        crearRaza("Angora", "Gato de pelo largo y sedoso", gato);
        crearRaza("Bengalí", "Gato con patrón de leopardo", gato);
        crearRaza("Ragdoll", "Gato grande y dócil", gato);
        crearRaza("Esfinge", "Gato sin pelo", gato);

        // AVES
        Especie ave = new Especie();
        ave.setNombre("Ave");
        ave.setDescripcion("Aves domésticas");
        ave = especieRepository.save(ave);

        crearRaza("Desconocido", "No sé qué tipo de ave es", ave);
        crearRaza("Periquito", "Ave pequeña y colorida", ave);
        crearRaza("Canario", "Ave cantora amarilla", ave);
        crearRaza("Ninfa", "Ave de cresta amarilla", ave);
        crearRaza("Loro", "Ave grande e inteligente", ave);
        crearRaza("Agapornis", "Ave pequeña y cariñosa", ave);
        crearRaza("Cacatúa", "Ave de cresta blanca", ave);

        // CONEJO
        Especie conejo = new Especie();
        conejo.setNombre("Conejo");
        conejo.setDescripcion("Lagomorfo doméstico");
        conejo = especieRepository.save(conejo);

        crearRaza("Desconocido", "No sé qué raza es", conejo);
        crearRaza("Belier", "Conejo de orejas caídas", conejo);
        crearRaza("Angora", "Conejo de pelo largo", conejo);
        crearRaza("Enano", "Conejo de tamaño pequeño", conejo);

        // HÁMSTER
        Especie hamster = new Especie();
        hamster.setNombre("Hámster");
        hamster.setDescripcion("Roedor pequeño doméstico");
        hamster = especieRepository.save(hamster);

        crearRaza("Desconocido", "No sé qué tipo es", hamster);
        crearRaza("Sirio", "Hámster dorado grande", hamster);
        crearRaza("Ruso", "Hámster enano", hamster);
        crearRaza("Roborovski", "Hámster muy pequeño", hamster);

        // PEZ
        Especie pez = new Especie();
        pez.setNombre("Pez");
        pez.setDescripcion("Animal acuático doméstico");
        pez = especieRepository.save(pez);

        crearRaza("Desconocido", "No sé qué tipo de pez es", pez);
        crearRaza("Betta", "Pez de colores vivos", pez);
        crearRaza("Goldfish", "Pez dorado", pez);
        crearRaza("Guppy", "Pez tropical pequeño", pez);

        // TORTUGA
        Especie tortuga = new Especie();
        tortuga.setNombre("Tortuga");
        tortuga.setDescripcion("Reptil de caparazón");
        tortuga = especieRepository.save(tortuga);

        crearRaza("Desconocido", "No sé qué tipo de tortuga es", tortuga);
        crearRaza("De Orejas Rojas", "Tortuga acuática común", tortuga);
        crearRaza("Rusa", "Tortuga terrestre pequeña", tortuga);
        crearRaza("Mora", "Tortuga mediterránea", tortuga);

        // DESCONOCIDO (cuando no sabe qué especie es)
        Especie desconocido = new Especie();
        desconocido.setNombre("Desconocido");
        desconocido.setDescripcion("No sé qué tipo de animal es");
        desconocido = especieRepository.save(desconocido);

        crearRaza("Desconocido", "Animal no identificado", desconocido);
    }

    private void crearRaza(String nombre, String descripcion, Especie especie) {
        Raza raza = new Raza();
        raza.setNombre(nombre);
        raza.setDescripcion(descripcion);
        raza.setEspecie(especie);
        razaRepository.save(raza);
    }

    @Transactional(readOnly = true)
    public List<EspecieResponse> obtenerTodasEspecies() {
        return especieRepository.findAll().stream()
                .map(e -> new EspecieResponse(e.getId(), e.getNombre(), e.getDescripcion()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RazaResponse> obtenerRazasPorEspecie(Long especieId) {
        return razaRepository.findByEspecieId(especieId).stream()
                .map(r -> new RazaResponse(
                        r.getId(),
                        r.getNombre(),
                        r.getDescripcion(),
                        r.getEspecie().getNombre()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RazaResponse> obtenerRazasPorEspecieNombre(String especieNombre) {
        return razaRepository.findByEspecieNombre(especieNombre).stream()
                .map(r -> new RazaResponse(
                        r.getId(),
                        r.getNombre(),
                        r.getDescripcion(),
                        r.getEspecie().getNombre()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EspecieResponse> obtenerTodasEspeciesConPersonalizadas() {
        List<EspecieResponse> especies = especieRepository.findAll().stream()
                .map(e -> new EspecieResponse(e.getId(), e.getNombre(), e.getDescripcion()))
                .collect(Collectors.toList());
        
        // Agregar especies personalizadas creadas por usuarios
        List<String> especiesPersonalizadas = mascotaRepository.findEspeciesPersonalizadas();
        for (String nombreEspecie : especiesPersonalizadas) {
            // Verificar que no exista ya en el catálogo
            boolean existe = especies.stream()
                    .anyMatch(e -> e.getNombre().equalsIgnoreCase(nombreEspecie));
            if (!existe) {
                especies.add(new EspecieResponse(null, nombreEspecie, "Especie personalizada por usuario"));
            }
        }
        
        return especies;
    }

    @Transactional(readOnly = true)
    public List<RazaResponse> obtenerRazasPorEspecieConPersonalizadas(String especieNombre) {
        List<RazaResponse> razas = razaRepository.findByEspecieNombre(especieNombre).stream()
                .map(r -> new RazaResponse(
                        r.getId(),
                        r.getNombre(),
                        r.getDescripcion(),
                        r.getEspecie().getNombre()
                ))
                .collect(Collectors.toList());
        
        // Agregar razas personalizadas
        List<String> razasPersonalizadas = mascotaRepository.findRazasPersonalizadasPorEspecie(especieNombre);
        for (String nombreRaza : razasPersonalizadas) {
            // Verificar que no exista ya en el catálogo
            boolean existe = razas.stream()
                    .anyMatch(r -> r.getNombre().equalsIgnoreCase(nombreRaza));
            if (!existe) {
                razas.add(new RazaResponse(null, nombreRaza, "Raza personalizada por usuario", especieNombre));
            }
        }
        
        return razas;
    }
}
