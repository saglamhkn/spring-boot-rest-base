package com.example.springbase.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WidgetRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 4000) String description
) {}
