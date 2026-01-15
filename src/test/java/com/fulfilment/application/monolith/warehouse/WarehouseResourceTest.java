package com.fulfilment.application.monolith.warehouse;

import com.fulfilment.application.monolith.location.LocationGateway;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@QuarkusTest
class WarehouseResourceTest {

    @InjectMock
    LocationGateway locationGateway;

    @BeforeEach
    @Transactional
    void setup() {
        Warehouse.deleteAll();

        when(locationGateway.resolveByIdentifier(anyString())).thenReturn(true);
        when(locationGateway.maxCapacityFor(anyString())).thenReturn(1000);
    }

    // ------------------------------------------------
    // GET
    // ------------------------------------------------

    @Test
    void shouldListWarehouses() {
        persistWarehouse("BU1", "LOC1");

        given()
                .when().get("/warehouse")
                .then()
                .statusCode(200)
                .body("$.size()", is(1));
    }

    @Test
    void shouldGetSingleWarehouse() {
        Warehouse w = persistWarehouse("BU2", "LOC2");

        given()
                .when().get("/warehouse/" + w.id)
                .then()
                .statusCode(200)
                .body("businessUnitCode", is("BU2"));
    }

    @Test
    void shouldReturn404ForMissingWarehouse() {
        given()
                .when().get("/warehouse/999")
                .then()
                .statusCode(404);
    }

    // ------------------------------------------------
    // POST
    // ------------------------------------------------

    @Test
    void shouldCreateWarehouse() {
        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU3";
        payload.locationCode = "LOC3";
        payload.capacity = 500;
        payload.stock = 200;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(201)
                .body("businessUnitCode", is("BU3"))
                .body("archived", is(false));
    }

    @Test
    void shouldFailWhenBusinessUnitCodeMissing() {
        Warehouse payload = new Warehouse();
        payload.locationCode = "LOC";
        payload.capacity = 100;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(422);
    }

    @Test
    void shouldFailWhenBusinessUnitCodeDuplicate() {
        persistWarehouse("BU4", "LOC");

        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU4";
        payload.locationCode = "LOC";
        payload.capacity = 100;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(422);
    }

    @Test
    void shouldFailWhenLocationInvalid() {
        when(locationGateway.resolveByIdentifier("BAD")).thenReturn(false);

        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU5";
        payload.locationCode = "BAD";
        payload.capacity = 100;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(422);
    }

    @Test
    void shouldFailWhenCapacityExceedsLocationMax() {
        when(locationGateway.maxCapacityFor("LOC")).thenReturn(300);

        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU6";
        payload.locationCode = "LOC";
        payload.capacity = 500;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(422);
    }

    @Test
    void shouldFailWhenStockExceedsCapacity() {
        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU7";
        payload.locationCode = "LOC";
        payload.capacity = 100;
        payload.stock = 200;

        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/warehouse")
                .then()
                .statusCode(422);
    }

    // ------------------------------------------------
    // PUT
    // ------------------------------------------------

    @Test
    void shouldReplaceWarehouse() {
        Warehouse existing = persistWarehouse("BU8", "LOC");

        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "BU8-NEW";
        payload.locationCode = "LOC";
        payload.capacity = 800;
        payload.stock = existing.stock;

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/warehouse/" + existing.id)
                .then()
                .statusCode(200)
                .body("businessUnitCode", is("BU8-NEW"));
    }

    @Test
    void shouldFailReplaceWhenCapacityBelowExistingStock() {
        Warehouse existing = persistWarehouse("BU9", "LOC");
        existing.stock = 400;

        Warehouse payload = new Warehouse();
        payload.capacity = 200;

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/warehouse/" + existing.id)
                .then()
                .statusCode(422);
    }

    @Test
    void shouldFailReplaceWhenStockChanges() {
        Warehouse existing = persistWarehouse("BU10", "LOC");

        Warehouse payload = new Warehouse();
        payload.stock = existing.stock + 1;

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/warehouse/" + existing.id)
                .then()
                .statusCode(422);
    }

    @Test
    void shouldReturn404OnReplaceMissingWarehouse() {
        Warehouse payload = new Warehouse();
        payload.businessUnitCode = "X";

        given()
                .contentType("application/json")
                .body(payload)
                .when().put("/warehouse/999")
                .then()
                .statusCode(404);
    }

    // ------------------------------------------------
    // DELETE
    // ------------------------------------------------

    @Test
    void shouldArchiveWarehouse() {
        Warehouse existing = persistWarehouse("BU11", "LOC");

        given()
                .when().delete("/warehouse/" + existing.id)
                .then()
                .statusCode(204);

        Warehouse archived = Warehouse.findById(existing.id);
        assert archived.archived;
    }

    @Test
    void shouldReturn404WhenArchivingMissingWarehouse() {
        given()
                .when().delete("/warehouse/999")
                .then()
                .statusCode(404);
    }

    // ------------------------------------------------
    // Helper
    // ------------------------------------------------
    @Transactional
    Warehouse persistWarehouse(String bu, String loc) {
        Warehouse w = new Warehouse();
        w.businessUnitCode = bu;
        w.locationCode = loc;
        w.capacity = 500;
        w.stock = 100;
        w.archived = false;
        w.persist();
        return w;
    }
}
