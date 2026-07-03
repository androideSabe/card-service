package com.haulmer.card_service.infrastructure.web;

import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de salud  
 */
@RestController
public class HealthController {

    @Value("${HOSTNAME:unknown}")
    private String hostname;

    /**
     * Devuelvo el estado de la instancia con su identificador
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "instance", resolveInstanceIp(),
                "hostname", hostname,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Resuelvo la IP del contenedor para identificar la réplica.
     */
    private String resolveInstanceIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return hostname;
        }
    }
}