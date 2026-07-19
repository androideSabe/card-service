package com.haulmer.card_service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.haulmer.card_service.domain.port.in.CardUseCase;
import com.haulmer.card_service.domain.port.out.CardRepositoryPort;
import com.haulmer.card_service.domain.service.CardDomainService;

/**
 * Configuración de beans — aquí conecto los puertos con sus implementaciones.
 * Este es el único lugar donde Spring sabe qué implementación usar para cada
 * puerto. El dominio nunca ve esta clase — es un detalle de infraestructura.
 */
@Configuration
public class BeanConfig {

    /**
     * Creo el servicio de dominio inyectando el repositorio como puerto de
     * salida. Si mañana se cambia de PostgreSQL a DynamoDB, solo cambio el
     * adaptador aquí sin tocar nada del dominio.
     */
    @Bean
    public CardUseCase cardUseCase(CardRepositoryPort cardRepositoryPort) {
        return new CardDomainService(cardRepositoryPort);
    }
}
