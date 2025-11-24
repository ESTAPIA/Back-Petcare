package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.CodigoRecuperacion;
import com.petcarecompany.petcare_backend.modelo.Usuario;
import com.petcarecompany.petcare_backend.repositorio.CodigoRecuperacionRepository;
import com.petcarecompany.petcare_backend.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecuperacionService {

    private final UsuarioRepository usuarioRepository;
    private final CodigoRecuperacionRepository codigoRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${recuperacion.codigo.expiracion}")
    private Long tiempoExpiracion;

    /**
     * Envía código de 6 dígitos al email del usuario
     */
    @Transactional
    public void solicitarCodigoRecuperacion(String email) {
        // Buscar usuario
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No existe una cuenta con ese email"));

        // Eliminar códigos anteriores del usuario
        codigoRepository.deleteByUsuario(usuario);

        // Generar código de 6 dígitos
        String codigo = generarCodigo();
        
        // Calcular fecha de expiración (15 minutos)
        Instant expiracion = Instant.now().plusMillis(tiempoExpiracion);

        // Guardar código
        CodigoRecuperacion codigoRecuperacion = CodigoRecuperacion.builder()
                .usuario(usuario)
                .codigo(codigo)
                .fechaExpiracion(expiracion)
                .usado(false)
                .build();
        
        codigoRepository.save(codigoRecuperacion);

        // Enviar email
        emailService.enviarCodigoRecuperacion(email, codigo, usuario.getAlias());
        
        log.info("Código de recuperación enviado a: {}", email);
    }

    /**
     * Verifica que el código sea válido (sin cambiar contraseña todavía)
     */
    @Transactional(readOnly = true)
    public void verificarCodigo(String email, String codigo) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email no encontrado"));

        CodigoRecuperacion codigoRecuperacion = codigoRepository
                .findByUsuarioAndCodigoAndUsadoFalseAndFechaExpiracionAfter(usuario, codigo, Instant.now())
                .orElseThrow(() -> new RuntimeException("Código inválido o expirado"));

        log.info("Código verificado correctamente para: {}", email);
    }

    /**
     * Restablece la contraseña si el código es válido
     */
    @Transactional
    public void restablecerContrasena(String email, String codigo, String nuevaContrasena) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email no encontrado"));

        // Buscar código válido
        CodigoRecuperacion codigoRecuperacion = codigoRepository
                .findByUsuarioAndCodigoAndUsadoFalseAndFechaExpiracionAfter(usuario, codigo, Instant.now())
                .orElseThrow(() -> new RuntimeException("Código inválido o expirado"));

        // Cambiar contraseña
        usuario.setContrasena(passwordEncoder.encode(nuevaContrasena));
        usuarioRepository.save(usuario);

        // Marcar código como usado
        codigoRecuperacion.setUsado(true);
        codigoRepository.save(codigoRecuperacion);

        log.info("Contraseña restablecida exitosamente para: {}", email);
    }

    /**
     * Genera código aleatorio de 6 dígitos
     */
    private String generarCodigo() {
        Random random = new Random();
        int codigo = 100000 + random.nextInt(900000); // Entre 100000 y 999999
        return String.valueOf(codigo);
    }
}
