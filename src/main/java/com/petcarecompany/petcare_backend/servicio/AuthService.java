package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.config.JwtUtil;
import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        // Validar que no exista el email
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Validar que no exista el alias
        if (usuarioRepository.existsByAlias(request.getAlias())) {
            throw new RuntimeException("El alias ya está en uso");
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setEmail(request.getEmail());
        usuario.setAlias(request.getAlias());
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setActivo(true);

        usuarioRepository.save(usuario);

        // Generar token
        String token = jwtUtil.generateToken(usuario.getAlias());

        return new AuthResponse(
                token,
                usuario.getAlias(),
                usuario.getEmail(),
                "Usuario registrado exitosamente"
        );
    }

    public AuthResponse login(LoginRequest request) {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByAlias(request.getAlias())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        // Verificar contraseña
        if (!passwordEncoder.matches(request.getContrasena(), usuario.getContrasena())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        // Verificar que esté activo
        if (!usuario.getActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        // Generar token
        String token = jwtUtil.generateToken(usuario.getAlias());

        return new AuthResponse(
                token,
                usuario.getAlias(),
                usuario.getEmail(),
                "Inicio de sesión exitoso"
        );
    }
}
