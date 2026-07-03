package com.haulmer.card_service.application.dto;

import java.util.List;

/**
 * Representa la respuesta paginada cuando listo tarjetas
 * Uso paginación por cursor en lugar de offset es más eficiente para tablas grandes
 * @param data lista de tarjetas de la página actual
 * @param nextCursor ID de la última tarjeta de esta página, se usa para pedir la siguiente
 * @param hasMore indica si hay más páginas disponibles después de esta
 */
public record PagedCardsResponse(
    List<CardResponse> data,
    String nextCursor,
    boolean hasMore
) {}