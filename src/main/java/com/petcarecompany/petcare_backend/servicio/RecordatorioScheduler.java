package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.modelo.RecordatorioGeneral;
import com.petcarecompany.petcare_backend.repositorio.RecordatorioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;  // ✅ Nuevo import
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecordatorioScheduler {

    private final RecordatorioRepository recordatorioRepository;

    /**
     * Se ejecuta cada hora para actualizar flags de recordatorios
     * Cron: "0 0 * * * *" = cada hora en punto (ej: 10:00, 11:00, 12:00)
     */
    @Scheduled(cron = "0 */10 * * * *")  // Cada 10 minutos
    @Transactional
    public void actualizarFlagsRecordatorios() {
        log.info("🔄 Iniciando actualización automática de flags de recordatorios...");

        // ✅ Usar Instant en lugar de LocalDateTime
        Instant ahora = Instant.now();
        Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);

        // Obtener todos los recordatorios NO completados
        List<RecordatorioGeneral> recordatorios = recordatorioRepository.findRecordatoriosNoCompletados();

        int actualizados = 0;
        int ahoraVencidos = 0;
        int ahoraCercanos = 0;

        for (RecordatorioGeneral recordatorio : recordatorios) {
            if (recordatorio.getEsCompletado()) {
                continue; // No tocar los completados
            }

            boolean cambio = false;
            Instant fechaHora = recordatorio.getFechaHora();  // ✅ Ya es Instant

            if (fechaHora.isBefore(ahora)) {
                // Ya pasó → VENCIDO
                if (!recordatorio.getEsVencido()) {
                    recordatorio.setEsVencido(true);
                    recordatorio.setEsPendiente(false);
                    recordatorio.setEsCercano(false);
                    ahoraVencidos++;
                    cambio = true;
                    log.info("🔴 Recordatorio VENCIDO: '{}' (ID: {})", recordatorio.getTitulo(), recordatorio.getIdRecordatorio());
                }
            } else if (fechaHora.isBefore(dentro24h)) {
                // Próximas 24h → PENDIENTE + CERCANO
                if (!recordatorio.getEsCercano() || !recordatorio.getEsPendiente()) {
                    recordatorio.setEsPendiente(true);
                    recordatorio.setEsCercano(true);
                    recordatorio.setEsVencido(false);
                    ahoraCercanos++;
                    cambio = true;
                    log.info("🟠 Recordatorio CERCANO: '{}' (ID: {})", recordatorio.getTitulo(), recordatorio.getIdRecordatorio());
                }
            } else {
                // Más de 24h → solo PENDIENTE
                if (!recordatorio.getEsPendiente() || recordatorio.getEsCercano()) {
                    recordatorio.setEsPendiente(true);
                    recordatorio.setEsCercano(false);
                    recordatorio.setEsVencido(false);
                    cambio = true;
                }
            }

            if (cambio) {
                recordatorioRepository.save(recordatorio);
                actualizados++;
            }
        }

        log.info("✅ Actualización completada: {} recordatorios actualizados ({} vencidos, {} cercanos)", 
                 actualizados, ahoraVencidos, ahoraCercanos);
    }
}
