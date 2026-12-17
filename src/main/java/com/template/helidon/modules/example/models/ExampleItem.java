package com.template.helidon.modules.example.models;

import java.time.Instant;

/**
 * Domain model representing an example resource item.
 */
public record ExampleItem(
        String id, String title, String description, boolean completed, Instant createdAt, Instant updatedAt) {}
