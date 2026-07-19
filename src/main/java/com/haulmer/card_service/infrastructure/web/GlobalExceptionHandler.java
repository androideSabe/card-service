package com.haulmer.card_service.infrastructure.web;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.haulmer.card_service.domain.exception.DomainException;

/**
 * Manejo centralizado de excepciones para toda la API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException e) {
        HttpStatus status = mapErrorCodeToStatus(e.getErrorCode());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setProperty("errorCode", e.getErrorCode());
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception e, WebRequest request) {
        String traceId = UUID.randomUUID().toString();
        log.error("Unhandled exception [traceId={}] on {}", traceId, request.getDescription(false), e);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An internal error occurred");
        problem.setProperty("traceId", traceId);
        return problem;
    }
    /**
     * Mapea errores 
     */
    private HttpStatus mapErrorCodeToStatus(String errorCode) {
        return switch (errorCode) {
            case "CARD_NOT_FOUND" ->
                HttpStatus.NOT_FOUND;
            case "INVALID_PAN", "INVALID_EXPIRATION", "INVALID_SEARCH_PARAMETER" ->
                HttpStatus.BAD_REQUEST;
            case "IDEMPOTENCY_CONFLICT" ->
                HttpStatus.CONFLICT;
            default ->
                HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }
}
