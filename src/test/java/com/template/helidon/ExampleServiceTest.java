package com.template.helidon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.template.helidon.common.exception.ApiException;
import com.template.helidon.modules.example.dto.CreateExampleRequest;
import com.template.helidon.modules.example.dto.UpdateExampleRequest;
import com.template.helidon.modules.example.models.ExampleItem;
import com.template.helidon.modules.example.services.ExampleService;
import org.junit.jupiter.api.Test;

class ExampleServiceTest {

    @Test
    void crudLifecycleWorks() {
        ExampleService service = new ExampleService();
        assertFalse(service.findAll().isEmpty());

        ExampleItem created = service.create(new CreateExampleRequest("Write unit tests", "Verify CRUD", false));
        assertNotNull(created.id());
        assertEquals("Write unit tests", created.title());

        ExampleItem fetched = service.findById(created.id());
        assertEquals(created.id(), fetched.id());

        ExampleItem updated = service.update(created.id(), new UpdateExampleRequest("Updated title", null, true));
        assertEquals("Updated title", updated.title());
        assertTrue(updated.completed());

        service.delete(created.id());
        assertThrows(ApiException.class, () -> service.findById(created.id()));
    }

    @Test
    void rejectsBlankTitle() {
        ExampleService service = new ExampleService();
        assertThrows(ApiException.class, () -> service.create(new CreateExampleRequest("   ", "desc", false)));
    }
}
