package com.fulfilment.application.monolith.warehouses.domain.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseTest {

    @Test
    void shouldCreateWarehouseAndAssignFields() {
        Warehouse warehouse = new Warehouse();

        warehouse.businessUnitCode = "BU-001";
        warehouse.location = "HYD";
        warehouse.capacity = 1000;
        warehouse.stock = 200;
        LocalDateTime created = LocalDateTime.now();
        warehouse.createdAt = created;
        warehouse.archivedAt = null;

        assertEquals("BU-001", warehouse.businessUnitCode);
        assertEquals("HYD", warehouse.location);
        assertEquals(1000, warehouse.capacity);
        assertEquals(200, warehouse.stock);
        assertEquals(created, warehouse.createdAt);
        assertNull(warehouse.archivedAt);
    }

    @Test
    void shouldAllowNullValues() {
        Warehouse warehouse = new Warehouse();

        assertNull(warehouse.businessUnitCode);
        assertNull(warehouse.location);
        assertNull(warehouse.capacity);
        assertNull(warehouse.stock);
        assertNull(warehouse.createdAt);
        assertNull(warehouse.archivedAt);
    }

    @Test
    void shouldAllowArchivedWarehouse() {
        Warehouse warehouse = new Warehouse();

        LocalDateTime archivedTime = LocalDateTime.now();

        warehouse.businessUnitCode = "BU-ARCH";
        warehouse.archivedAt = archivedTime;

        assertEquals("BU-ARCH", warehouse.businessUnitCode);
        assertEquals(archivedTime, warehouse.archivedAt);
    }

    @Test
    void shouldSupportUpdatingFields() {
        Warehouse warehouse = new Warehouse();

        warehouse.businessUnitCode = "BU-OLD";
        warehouse.capacity = 500;

        warehouse.businessUnitCode = "BU-NEW";
        warehouse.capacity = 1500;

        assertEquals("BU-NEW", warehouse.businessUnitCode);
        assertEquals(1500, warehouse.capacity);
    }
}
