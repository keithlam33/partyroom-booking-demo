package com.woodenstudio.backend.pricing.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateActiveStatusRequest(
    @NotNull(message = "Active flag is required.") Boolean active) {
}
