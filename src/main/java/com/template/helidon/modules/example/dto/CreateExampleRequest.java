package com.template.helidon.modules.example.dto;

import com.template.helidon.common.exception.ApiException;

/**
 * Request DTO for creating a new {@code ExampleItem}.
 */
public record CreateExampleRequest(String title, String description, Boolean completed) {

    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    /**
     * Validates and normalizes payload fields.
     */
    public CreateExampleRequest validated() {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("title is required and must not be blank");
        }
        String trimmedTitle = title.trim();
        if (trimmedTitle.length() > MAX_TITLE_LENGTH) {
            throw ApiException.badRequest("title must not exceed " + MAX_TITLE_LENGTH + " characters");
        }
        String normalizedDesc = description == null ? "" : description.trim();
        if (normalizedDesc.length() > MAX_DESCRIPTION_LENGTH) {
            throw ApiException.badRequest("description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        return new CreateExampleRequest(trimmedTitle, normalizedDesc, Boolean.TRUE.equals(completed));
    }
}
