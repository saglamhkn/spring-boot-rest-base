package com.example.springbase.web.dto;

import com.example.springbase.domain.Widget;

import java.time.OffsetDateTime;

public record WidgetResponse(
        Long id,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static WidgetResponse from(Widget w) {
        return new WidgetResponse(w.getId(), w.getName(), w.getDescription(), w.getCreatedAt(), w.getUpdatedAt());
    }
}
