package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.mockito.Mockito.*;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StoreResourceTest {

    @InjectMock
    LegacyStoreManagerGateway legacyGateway;

    @BeforeEach
    @Transactional
    void setup() {
        Store.deleteAll();
    }

    /**
     * GET /store
     */
    @Test
    void shouldReturnEmptyStoreList() {
        given()
                .when().get("/store")
                .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    /**
     * POST /store
     */
    @Test
    void shouldCreateStore() {
        Store store = new Store();
        store.name = "Bangalore";
        store.quantityProductsInStock = 50;

        given()
                .contentType("application/json")
                .body(store)
                .when().post("/store")
                .then()
                .statusCode(201)
                .body("name", is("Bangalore"))
                .body("quantityProductsInStock", is(50));

        verify(legacyGateway, times(1))
                .createStoreOnLegacySystem(any(Store.class));
    }

    /**
     * POST /store with ID (invalid)
     */
    @Test
    void shouldFailCreateWhenIdProvided() {
        Store store = new Store();
        store.id = 1L;
        store.name = "Invalid";

        given()
                .contentType("application/json")
                .body(store)
                .when().post("/store")
                .then()
                .statusCode(422)
                .body("error", containsString("Id was invalidly set"));
    }

    /**
     * GET /store/{id}
     */
    @Test
    void shouldGetSingleStore() {
        Store store = persistStore("Hyderabad", 20);

        given()
                .when().get("/store/" + store.id)
                .then()
                .statusCode(200)
                .body("name", is("Hyderabad"));
    }

    /**
     * GET /store/{id} not found
     */
    @Test
    void shouldReturn404ForMissingStore() {
        given()
                .when().get("/store/999")
                .then()
                .statusCode(404);
    }

    /**
     * PUT /store/{id}
     */
    @Test
    void shouldUpdateStore() {
        Store store = persistStore("OldName", 10);

        Store updated = new Store();
        updated.name = "NewName";
        updated.quantityProductsInStock = 99;

        given()
                .contentType("application/json")
                .body(updated)
                .when().put("/store/" + store.id)
                .then()
                .statusCode(200)
                .body("name", is("NewName"))
                .body("quantityProductsInStock", is(99));

        verify(legacyGateway, times(1))
                .updateStoreOnLegacySystem(any(Store.class));
    }

    /**
     * PATCH /store/{id}
     */
    @Test
    void shouldPatchStore() {
        Store store = persistStore("PatchStore", 30);

        Store patch = new Store();
        patch.name = "PatchedName";
        patch.quantityProductsInStock = 40;

        given()
                .contentType("application/json")
                .body(patch)
                .when().patch("/store/" + store.id)
                .then()
                .statusCode(200)
                .body("name", is("PatchedName"));

        verify(legacyGateway, times(1))
                .updateStoreOnLegacySystem(any(Store.class));
    }

    /**
     * DELETE /store/{id}
     */
    @Test
    void shouldDeleteStore() {
        Store store = persistStore("DeleteMe", 5);

        given()
                .when().delete("/store/" + store.id)
                .then()
                .statusCode(204);

        given()
                .when().get("/store/" + store.id)
                .then()
                .statusCode(404);
    }

    /**
     * DELETE /store/{id} not found
     */
    @Test
    void shouldReturn404WhenDeletingMissingStore() {
        given()
                .when().delete("/store/1234")
                .then()
                .statusCode(404);
    }

    // --------------------------------------------------
    // Helper
    // --------------------------------------------------
    @Transactional
    Store persistStore(String name, int qty) {
        Store store = new Store();
        store.name = name;
        store.quantityProductsInStock = qty;
        store.persist();
        return store;
    }
}
