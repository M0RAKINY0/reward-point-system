package com.rewardpoint.system.interfaces.rest;

import com.rewardpoint.system.application.exception.RewardApplicationException;
import com.rewardpoint.system.domain.common.DomainRuleException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RewardApplicationException.class)
    public ProblemDetail handleApplicationException(RewardApplicationException exception, HttpServletRequest request) {
        return problem(exception.getHttpStatus(), exception.getCode(), exception.getMessage(), request);
    }

    @ExceptionHandler(DomainRuleException.class)
    public ProblemDetail handleDomainException(DomainRuleException exception, HttpServletRequest request) {
        return problem(422, exception.getCode(), exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return problem(400, "VALIDATION_ERROR", message, request);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail handleMissingHeader(MissingRequestHeaderException exception, HttpServletRequest request) {
        return problem(400, "MISSING_HEADER", exception.getHeaderName() + " header is required", request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrity(DataIntegrityViolationException exception, HttpServletRequest request) {
        return problem(409, "DATA_CONFLICT", "The request conflicts with existing data", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException exception, HttpServletRequest request) {
        return problem(403, "FORBIDDEN", "You are not allowed to access this resource", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Unhandled request failure method={} path={}", request.getMethod(), request.getRequestURI(), exception);
        return problem(500, "INTERNAL_ERROR", "An unexpected error occurred", request);
    }

    private ProblemDetail problem(int status, String code, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail);
        problem.setTitle("Reward API error");
        problem.setProperty("code", code);
        problem.setProperty("path", request.getRequestURI());
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId != null && !correlationId.isBlank()) {
            problem.setProperty("correlationId", correlationId);
        }
        return problem;
    }
}
