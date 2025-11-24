package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.config.JwtUtil;
import com.petcarecompany.petcare_backend.modelo.ActualizarPerfilRequest;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import com.petcarecompany.petcare_backend.modelo.UsuarioResponse;
import com.petcarecompany.petcare_backend.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;
    private final JwtUtil jwtUtil;

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertirAResponse(usuario);
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(String aliasActual, ActualizarPerfilRequest request) {
        Usuario usuario = usuarioRepository.findByAlias(aliasActual)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        boolean aliasChanged = false;

        // Actualizar email si se proporciona
        if (request.getEmail() != null && !request.getEmail().equals(usuario.getEmail())) {
            if (usuarioRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("El email ya está en uso");
            }
            usuario.setEmail(request.getEmail());
        }

        // Actualizar alias si se proporciona
        if (request.getAlias() != null && !request.getAlias().equals(usuario.getAlias())) {
            if (usuarioRepository.existsByAlias(request.getAlias())) {
                throw new RuntimeException("El alias ya está en uso");
            }
            usuario.setAlias(request.getAlias());
            aliasChanged = true;
        }

        // Actualizar contraseña si se proporciona
        if (request.getContrasenaActual() != null && request.getContrasenaNueva() != null) {
            if (!passwordEncoder.matches(request.getContrasenaActual(), usuario.getContrasena())) {
                throw new RuntimeException("La contraseña actual es incorrecta");
            }
            usuario.setContrasena(passwordEncoder.encode(request.getContrasenaNueva()));
        }

        usuario = usuarioRepository.save(usuario);
        
        UsuarioResponse response = convertirAResponse(usuario);
        
        // Si cambió el alias, generar nuevo token
        if (aliasChanged) {
            String nuevoToken = jwtUtil.generateToken(usuario.getAlias());
            response.setNuevoToken(nuevoToken);
        }
        
        return response;
    }

    @Transactional
    public UsuarioResponse actualizarFotoPerfil(String alias, String fotoUrl) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Eliminar foto anterior si existe
        if (usuario.getFotoPerfil() != null) {
            try {
                imageService.deleteImage(usuario.getFotoPerfil());
            } catch (Exception e) {
                // Log error pero continúa
            }
        }

        usuario.setFotoPerfil(fotoUrl);
        usuario = usuarioRepository.save(usuario);
        return convertirAResponse(usuario);
    }

    private UsuarioResponse convertirAResponse(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.setId(usuario.getId());
        response.setEmail(usuario.getEmail());
        response.setAlias(usuario.getAlias());
        response.setFotoPerfil(usuario.getFotoPerfil());
        response.setFechaRegistro(usuario.getFechaRegistro());
        response.setActivo(usuario.getActivo());
        return response;
    }
}
