package com.idfinance.credit_scoring_service.exception;

import com.idfinance.credit_scoring_service.dto.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuleNotFoundException.class)
    public ProblemDetail handleRuleNotFound(RuleNotFoundException ex, HttpServletRequest request) {
        var pd = problem(ErrorCode.NOT_FOUND);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var pd = problem(ErrorCode.VALIDATION_ERROR);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setDetail("Validation failed for one or more fields");

        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleConflict(DataIntegrityViolationException ex, HttpServletRequest request) {
        var pd = problem(ErrorCode.CONFLICT);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setDetail(ErrorCode.CONFLICT.message);
        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception", ex);
        var pd = problem(ErrorCode.INTERNAL_ERROR);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setDetail(ErrorCode.INTERNAL_ERROR.message);
        return pd;
    }

    private static ProblemDetail problem(ErrorCode code) {
        var pd = ProblemDetail.forStatus(code.status);
        pd.setTitle(code.status.getReasonPhrase());
        pd.setProperty("code", code.name());
        return pd;
    }
}
