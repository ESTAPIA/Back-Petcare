package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.MascotaRepository;
import com.petcarecompany.petcare_backend.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ImageService imageService;

    @Transactional
    public MascotaResponse crearMascota(String alias, MascotaRequest request, MultipartFile imagen) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Mascota mascota = new Mascota();
        mascota.setUsuario(usuario);
        mascota.setNombre(request.getNombre());
        mascota.setEspecie(request.getEspecie());
        mascota.setEspeciePersonalizada(request.getEspeciePersonalizada() != null && request.getEspeciePersonalizada());
        mascota.setRaza(request.getRaza());
        mascota.setRazaPersonalizada(request.getRazaPersonalizada() != null && request.getRazaPersonalizada());
        mascota.setFechaNacimiento(request.getFechaNacimiento());
        mascota.setGenero(request.getGenero());
        mascota.setPeso(request.getPeso());
        mascota.setColor(request.getColor());
        mascota.setActivo(true);

        // Subir imagen si se proporciona
        if (imagen != null && !imagen.isEmpty()) {
            try {
                String imageUrl = imageService.uploadPetImage(imagen);
                mascota.setFotoUrl(imageUrl);
            } catch (Exception e) {
                throw new RuntimeException("Error al subir imagen: " + e.getMessage());
            }
        }

        mascota = mascotaRepository.save(mascota);
        return convertirAResponse(mascota);
    }

    @Transactional(readOnly = true)
    public List<MascotaResponse> obtenerMascotasPorUsuario(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return mascotaRepository.findByUsuarioIdAndActivoTrue(usuario.getId())
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MascotaResponse obtenerMascotaPorId(String alias, Long idMascota) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Mascota mascota = mascotaRepository.findByIdMascotaAndUsuarioId(idMascota, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada"));

        return convertirAResponse(mascota);
    }

    @Transactional
    public MascotaResponse actualizarMascota(String alias, Long idMascota, MascotaRequest request, MultipartFile imagen) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Mascota mascota = mascotaRepository.findByIdMascotaAndUsuarioId(idMascota, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada"));

        mascota.setNombre(request.getNombre());
        mascota.setEspecie(request.getEspecie());
        mascota.setEspeciePersonalizada(request.getEspeciePersonalizada() != null && request.getEspeciePersonalizada());
        mascota.setRaza(request.getRaza());
        mascota.setRazaPersonalizada(request.getRazaPersonalizada() != null && request.getRazaPersonalizada());
        mascota.setFechaNacimiento(request.getFechaNacimiento());
        mascota.setGenero(request.getGenero());
        mascota.setPeso(request.getPeso());
        mascota.setColor(request.getColor());

        // Actualizar imagen si se proporciona
        if (imagen != null && !imagen.isEmpty()) {
            try {
                // Eliminar imagen anterior si existe
                if (mascota.getFotoUrl() != null) {
                    try {
                        imageService.deleteImage(mascota.getFotoUrl());
                    } catch (Exception e) {
                        // Log error pero continúa
                    }
                }
                String imageUrl = imageService.uploadPetImage(imagen);
                mascota.setFotoUrl(imageUrl);
            } catch (Exception e) {
                throw new RuntimeException("Error al actualizar imagen: " + e.getMessage());
            }
        }

        mascota = mascotaRepository.save(mascota);
        return convertirAResponse(mascota);
    }

    @Transactional
    public void eliminarMascota(String alias, Long idMascota) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Mascota mascota = mascotaRepository.findByIdMascotaAndUsuarioId(idMascota, usuario.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada"));

        // Eliminar imagen si existe
        if (mascota.getFotoUrl() != null) {
            try {
                imageService.deleteImage(mascota.getFotoUrl());
            } catch (Exception e) {
                // Log error pero continúa
            }
        }

        mascota.setActivo(false);
        mascotaRepository.save(mascota);
    }

    private MascotaResponse convertirAResponse(Mascota mascota) {
        MascotaResponse response = new MascotaResponse();
        response.setIdMascota(mascota.getIdMascota());
        response.setNombre(mascota.getNombre());
        response.setEspecie(mascota.getEspecie());
        response.setEspeciePersonalizada(mascota.getEspeciePersonalizada());
        response.setRaza(mascota.getRaza());
        response.setRazaPersonalizada(mascota.getRazaPersonalizada());
        response.setFechaNacimiento(mascota.getFechaNacimiento());
        response.setGenero(mascota.getGenero());
        response.setPeso(mascota.getPeso());
        response.setColor(mascota.getColor());
        response.setFotoUrl(mascota.getFotoUrl());
        response.setActivo(mascota.getActivo());
        response.setFechaRegistro(mascota.getFechaRegistro());
        response.setNombreUsuario(mascota.getUsuario().getAlias());
        return response;
    }
}
