package com.healthcare.billing.api;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.healthcare.billing.api.dto.ErrorResponse;
import com.healthcare.billing.domain.model.Specialty;
import com.healthcare.billing.domain.validation.FieldError;
import com.healthcare.billing.domain.validation.ValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Every error leaves the API in the same JSON: {"errors":[{"field":"...","message":"..."}]}.
 * The base class covers Spring's own errors (404, 405, 415 and so on).
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(ValidationException ex) {
        return new ErrorResponse(ex.errors());
    }

    // patient / insurance / doctor block missing entirely
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldError(e.getField(), "is required"))
                .toList();
        return handleExceptionInternal(ex, new ErrorResponse(errors), headers, status, request);
    }

    // broken JSON, or a value of the wrong kind (bad date, unknown specialty)
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ErrorResponse body = new ErrorResponse(List.of(unreadableField(ex.getCause())));
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    // Everything the base class handles passes through here, so the shape is set in one place.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                             Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode status,
                                                             WebRequest request) {
        Object errorBody = body instanceof ErrorResponse ? body : new ErrorResponse(List.of(
                new FieldError("request", HttpStatus.valueOf(status.value()).getReasonPhrase())));
        return super.handleExceptionInternal(ex, errorBody, headers, status, request);
    }

    private FieldError unreadableField(Throwable cause) {
        if (cause instanceof MismatchedInputException mismatch) {
            String field = mismatch.getPath().stream()
                    .map(JsonMappingException.Reference::getFieldName)
                    .collect(Collectors.joining("."));
            if (!field.isEmpty()) {
                return new FieldError(field, expected(mismatch.getTargetType()));
            }
        }
        return new FieldError("body", "is not valid JSON");
    }

    private String expected(Class<?> type) {
        if (LocalDate.class.equals(type)) {
            return "must be a date as yyyy-MM-dd";
        }
        if (Specialty.class.equals(type)) {
            return "must be one of " + Arrays.toString(Specialty.values());
        }
        return "has an invalid value";
    }
}
