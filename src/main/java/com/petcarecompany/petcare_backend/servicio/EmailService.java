package com.petcarecompany.petcare_backend.servicio;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void enviarCodigoRecuperacion(String destinatario, String codigo, String alias) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(destinatario);
            mensaje.setSubject("🐾 Código de Recuperación - PetCare");
            mensaje.setText(construirMensaje(codigo, alias));
            
            mailSender.send(mensaje);
            log.info("✅ Email enviado a: {}", destinatario);
            
        } catch (Exception e) {
            log.error("❌ Error al enviar email a {}: {}", destinatario, e.getMessage());
            throw new RuntimeException("No se pudo enviar el código de recuperación. Verifica tu email.");
        }
    }

    private String construirMensaje(String codigo, String alias) {
        return String.format("""
            Hola %s,
            
            Recibimos una solicitud para recuperar tu contraseña en PetCare.
            
            Tu código de verificación es:
            
            %s
            
            Este código expirará en 15 minutos.
            
            Si no solicitaste este código, ignora este mensaje.
            
            Saludos,
            Equipo PetCare 🐾
            """, alias, codigo);
    }
}
