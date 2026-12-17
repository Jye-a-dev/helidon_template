package com.template.helidon.modules.example.dto;

import com.template.helidon.common.exception.ApiException;

/**
 * Request DTO for partially updating an existing {@code ExampleItem}.
 */
public record UpdateExampleRequest(String title, String description, Boolean completed) {

    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    /**
     * Validates provided fields for partial update.
     */
    public UpdateExampleRequest validated() {
        if (title == null && description == null && completed == null) {
            throw ApiException.badRequest("At least one field must be provided for update");
        }

        String normalizedTitle = null;
        if (title != null) {
            normalizedTitle = title.trim();
            if (normalizedTitle.isEmpty()) {
                throw ApiException.badRequest("title must not be blank");
            }
            if (normalizedTitle.length() > MAX_TITLE_LENGTH) {
                throw ApiException.badRequest("title must not exceed " + MAX_TITLE_LENGTH + " characters");
            }
        }

        String normalizedDesc = null;
        if (description != null) {
            normalizedDesc = description.trim();
            if (normalizedDesc.length() > MAX_DESCRIPTION_LENGTH) {
                throw ApiException.badRequest("description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
            }
        }

        return new UpdateExampleRequest(normalizedTitle, normalizedDesc, completed);
    }
}
