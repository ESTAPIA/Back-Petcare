package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.RecordatorioPlan;
import com.petcarecompany.petcare_backend.repositorio.RecordatorioPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecordatorioPlanScheduler {

    private final RecordatorioPlanRepository recordatorioPlanRepository;

    /**
     * Se ejecuta cada hora para actualizar flags de recordatorios planes
     * Cron: "0 0 * * * *" = cada hora en punto (ej: 10:00, 11:00, 12:00)
     */
    @Scheduled(cron = "0 */10 * * * *")
    @Transactional
    public void actualizarFlagsRecordatoriosPlanes() {
        log.info("🔄 Iniciando actualización automática de flags de recordatorios de PLANES...");

        Instant ahora = Instant.now();
        Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);

        // Obtener todos los recordatorios de planes NO completados
        List<RecordatorioPlan> recordatorios = recordatorioPlanRepository.findRecordatoriosNoCompletados();

        int actualizados = 0;
        int ahoraVencidos = 0;
        int ahoraCercanos = 0;

        for (RecordatorioPlan recordatorio : recordatorios) {
            if (recordatorio.getEsCompletado()) {
                continue; // No tocar los completados
            }

            boolean cambio = false;
            Instant fechaHora = recordatorio.getFechaHora();

            if (fechaHora.isBefore(ahora)) {
                // Ya pasó → VENCIDO
                if (!recordatorio.getEsVencido()) {
                    recordatorio.setEsVencido(true);
                    recordatorio.setEsCercano(false);
                    ahoraVencidos++;
                    cambio = true;
                    log.info("🔴 Recordatorio de Plan VENCIDO: '{}' (ID: {}) - Plan: '{}'", 
                            recordatorio.getTitulo(), 
                            recordatorio.getIdRecordatorioPlan(),
                            recordatorio.getPlan().getNombre());
                }
            } else if (fechaHora.isBefore(dentro24h)) {
                // Próximas 24h → CERCANO
                if (!recordatorio.getEsCercano()) {
                    recordatorio.setEsCercano(true);
                    recordatorio.setEsVencido(false);
                    ahoraCercanos++;
                    cambio = true;
                    log.info("🟠 Recordatorio de Plan CERCANO: '{}' (ID: {}) - Plan: '{}'", 
                            recordatorio.getTitulo(), 
                            recordatorio.getIdRecordatorioPlan(),
                            recordatorio.getPlan().getNombre());
                }
            } else {
                // Más de 24h → Normal (sin flags especiales)
                if (recordatorio.getEsCercano() || recordatorio.getEsVencido()) {
                    recordatorio.setEsCercano(false);
                    recordatorio.setEsVencido(false);
                    cambio = true;
                }
            }

            if (cambio) {
                recordatorioPlanRepository.save(recordatorio);
                actualizados++;
            }
        }

        log.info("✅ Actualización de recordatorios de PLANES completada: {} actualizados ({} vencidos, {} cercanos)", 
                actualizados, ahoraVencidos, ahoraCercanos);
    }
}
