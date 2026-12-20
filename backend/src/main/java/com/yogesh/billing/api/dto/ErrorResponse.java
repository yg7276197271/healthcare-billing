package com.yogesh.billing.api.dto;

import com.yogesh.billing.domain.validation.FieldError;

import java.util.List;

public record ErrorResponse(List<FieldError> errors) {
}
