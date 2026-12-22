package com.healthcare.billing.api.dto;

import com.healthcare.billing.domain.validation.FieldError;

import java.util.List;

public record ErrorResponse(List<FieldError> errors) {
}
