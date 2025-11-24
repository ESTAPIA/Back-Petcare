package com.petcarecompany.petcare_backend.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        log.info("Configurando Cloudinary con cloud-name: {}", cloudName);
        
        if (cloudName == null || cloudName.contains("tu-cloud-name")) {
            log.error("⚠️ CLOUDINARY NO CONFIGURADO: Debes cambiar las credenciales en application.properties");
            throw new IllegalStateException("Cloudinary no está configurado correctamente. " +
                    "Por favor configura cloudinary.cloud-name, cloudinary.api-key y cloudinary.api-secret en application.properties");
        }
        
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }
}
