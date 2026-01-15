package com.fulfilment.application.monolith.warehouse;

import static org.junit.jupiter.api.Assertions.*;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseTest {

    @BeforeEach
    @Transactional
    void setup() {
        Warehouse.deleteAll();
    }

    /**
     * Persist warehouse successfully
     */
    @Test
    @Transactional
    void shouldPersistWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU001";
        warehouse.locationCode = "LOC-HYD";
        warehouse.capacity = 1000;
        warehouse.stock = 200;
        warehouse.archived = false;

        warehouse.persist();

        assertNotNull(warehouse.id);
        assertEquals(1, Warehouse.count());
    }

    /**
     * Unique constraint on businessUnitCode
     */
    @Test
    @Transactional
    void shouldFailWhenBusinessUnitCodeIsDuplicate() {
        Warehouse w1 = createWarehouse("BU001", "LOC1");
        assertNotNull(w1.id);

        Warehouse w2 = new Warehouse();
        w2.businessUnitCode = "BU001"; // duplicate
        w2.locationCode = "LOC2";
        w2.capacity = 500;
        w2.stock = 100;

        assertThrows(PersistenceException.class, w2::persist);
    }

    /**
     * businessUnitCode must not be null
     */
    @Test
    @Transactional
    void shouldFailWhenBusinessUnitCodeIsNull() {
        Warehouse warehouse = new Warehouse();
        warehouse.locationCode = "LOC1";
        warehouse.capacity = 100;
        warehouse.stock = 10;

        assertThrows(PersistenceException.class, warehouse::persist);
    }

    /**
     * locationCode must not be null
     */
    @Test
    @Transactional
    void shouldFailWhenLocationCodeIsNull() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU002";
        warehouse.capacity = 100;
        warehouse.stock = 10;

        assertThrows(PersistenceException.class, warehouse::persist);
    }

    /**
     * Find warehouse by ID
     */
    @Test
    @Transactional
    void shouldFindWarehouseById() {
        Warehouse warehouse = createWarehouse("BU003", "LOC-BLR");

        Warehouse found = Warehouse.findById(warehouse.id);

        assertNotNull(found);
        assertEquals("BU003", found.businessUnitCode);
    }

    /**
     * List only active (non-archived) warehouses
     */
    @Test
    @Transactional
    void shouldFilterArchivedWarehouses() {
        Warehouse active = createWarehouse("BU004", "LOC1");
        active.archived = false;

        Warehouse archived = createWarehouse("BU005", "LOC2");
        archived.archived = true;

        long activeCount =
                Warehouse.count("archived = false");

        assertEquals(1, activeCount);
    }

    /**
     * Update warehouse stock
     */
    @Test
    @Transactional
    void shouldUpdateStock() {
        Warehouse warehouse = createWarehouse("BU006", "LOC-CHN");

        warehouse.stock = 300;
        warehouse.persist();

        Warehouse updated = Warehouse.findById(warehouse.id);
        assertEquals(300, updated.stock);
    }

    /**
     * Delete warehouse
     */
    @Test
    @Transactional
    void shouldDeleteWarehouse() {
        Warehouse warehouse = createWarehouse("BU007", "LOC-DEL");

        boolean deleted = Warehouse.deleteById(warehouse.id);

        assertTrue(deleted);
        assertEquals(0, Warehouse.count());
    }

    // ------------------------------------------------
    // Helper method
    // ------------------------------------------------
    @Transactional
    Warehouse createWarehouse(String buCode, String location) {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = buCode;
        warehouse.locationCode = location;
        warehouse.capacity = 1000;
        warehouse.stock = 100;
        warehouse.archived = false;
        warehouse.persist();
        return warehouse;
    }
}
