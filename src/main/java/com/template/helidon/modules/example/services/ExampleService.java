package com.template.helidon.modules.example.services;

import com.template.helidon.common.exception.ApiException;
import com.template.helidon.modules.example.dto.CreateExampleRequest;
import com.template.helidon.modules.example.dto.UpdateExampleRequest;
import com.template.helidon.modules.example.models.ExampleItem;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory service managing {@link ExampleItem} CRUD operations.
 */
public final class ExampleService {

    private final ConcurrentHashMap<String, ExampleItem> store = new ConcurrentHashMap<>();

    public ExampleService() {
        Instant now = Instant.now();
        String seedId = "550e8400-e29b-41d4-a716-446655440000";
        store.put(
                seedId,
                new ExampleItem(
                        seedId,
                        "Explore Helidon SE 4 Virtual Threads",
                        "High-concurrency non-blocking microservice template on Java 21.",
                        false,
                        now,
                        now));
    }

    public List<ExampleItem> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(ExampleItem::createdAt))
                .toList();
    }

    public ExampleItem findById(String id) {
        ExampleItem item = store.get(id);
        if (item == null) {
            throw ApiException.notFound("Example not found with id: " + id);
        }
        return item;
    }

    public ExampleItem create(CreateExampleRequest request) {
        CreateExampleRequest valid = request.validated();
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();
        ExampleItem item = new ExampleItem(
                id, valid.title(), valid.description(), Boolean.TRUE.equals(valid.completed()), now, now);
        store.put(id, item);
        return item;
    }

    public ExampleItem update(String id, UpdateExampleRequest request) {
        UpdateExampleRequest valid = request.validated();
        ExampleItem updated = store.computeIfPresent(
                id,
                (ignored, existing) -> new ExampleItem(
                        existing.id(),
                        valid.title() != null ? valid.title() : existing.title(),
                        valid.description() != null ? valid.description() : existing.description(),
                        valid.completed() != null ? valid.completed() : existing.completed(),
                        existing.createdAt(),
                        Instant.now()));
        if (updated == null) {
            throw ApiException.notFound("Example not found with id: " + id);
        }
        return updated;
    }

    public ExampleItem delete(String id) {
        ExampleItem removed = store.remove(id);
        if (removed == null) {
            throw ApiException.notFound("Example not found with id: " + id);
        }
        return removed;
    }
}
