package com.template.helidon.modules.example.controllers;

import com.template.helidon.common.exception.ApiException;
import com.template.helidon.common.response.ApiResponse;
import com.template.helidon.modules.example.dto.CreateExampleRequest;
import com.template.helidon.modules.example.dto.UpdateExampleRequest;
import com.template.helidon.modules.example.models.ExampleItem;
import com.template.helidon.modules.example.services.ExampleService;
import io.helidon.http.Status;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import java.util.List;

/**
 * HTTP controller exposing REST CRUD endpoints for {@code /api/examples}.
 */
public final class ExampleController implements HttpService {

    private final ExampleService service;

    public ExampleController(ExampleService service) {
        this.service = service;
    }

    @Override
    public void routing(HttpRules rules) {
        rules.get("/", this::listAll)
                .get("/{id}", this::getById)
                .post("/", this::create)
                .patch("/{id}", this::update)
                .delete("/{id}", this::delete);
    }

    private void listAll(ServerRequest req, ServerResponse res) {
        List<ExampleItem> items = service.findAll();
        res.status(Status.OK_200).send(ApiResponse.ok(items, "Examples retrieved successfully"));
    }

    private void getById(ServerRequest req, ServerResponse res) {
        String id = req.path().pathParameters().get("id");
        ExampleItem item = service.findById(id);
        res.status(Status.OK_200).send(ApiResponse.ok(item, "Example retrieved successfully"));
    }

    private void create(ServerRequest req, ServerResponse res) {
        CreateExampleRequest body = readBody(req, CreateExampleRequest.class);
        ExampleItem created = service.create(body);
        res.status(Status.CREATED_201).send(ApiResponse.ok(created, "Example created successfully"));
    }

    private void update(ServerRequest req, ServerResponse res) {
        String id = req.path().pathParameters().get("id");
        UpdateExampleRequest body = readBody(req, UpdateExampleRequest.class);
        ExampleItem updated = service.update(id, body);
        res.status(Status.OK_200).send(ApiResponse.ok(updated, "Example updated successfully"));
    }

    private void delete(ServerRequest req, ServerResponse res) {
        String id = req.path().pathParameters().get("id");
        ExampleItem deleted = service.delete(id);
        res.status(Status.OK_200).send(ApiResponse.ok(deleted, "Example deleted successfully"));
    }

    private <T> T readBody(ServerRequest req, Class<T> type) {
        try {
            T payload = req.content().as(type);
            if (payload == null) {
                throw ApiException.badRequest("Request body must not be empty");
            }
            return payload;
        } catch (ApiException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw ApiException.badRequest("Invalid JSON request body");
        }
    }
}
