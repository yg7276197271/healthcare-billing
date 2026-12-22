package com.healthcare.billing.api;

import com.healthcare.billing.api.dto.ErrorResponse;
import com.healthcare.billing.domain.validation.FieldError;
import com.healthcare.billing.domain.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Turns every client mistake into the same JSON: {"errors":[{"field":"...","message":"..."}]}.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(ValidationException ex) {
        return new ErrorResponse(ex.errors());
    }

    // patient / insurance / doctor block missing entirely
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMissingBlock(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldError(e.getField(), "is required"))
                .toList();
        return new ErrorResponse(errors);
    }

    // broken JSON, a date that is not yyyy-MM-dd, or a specialty we don't have
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadable(HttpMessageNotReadableException ex) {
        return new ErrorResponse(List.of(new FieldError("body",
                "could not be read: dates must be yyyy-MM-dd and specialty must be a known value")));
    }
}
