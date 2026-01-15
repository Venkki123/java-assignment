package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DbWarehouseTest {

    @Test
    void shouldCreateDbWarehouseUsingDefaultConstructor() {
        DbWarehouse dbWarehouse = new DbWarehouse();
        assertNotNull(dbWarehouse);
    }

    @Test
    void shouldMapDbWarehouseToDomainWarehouse() {
        LocalDateTime now = LocalDateTime.now();

        DbWarehouse db = new DbWarehouse();
        db.id = 1L;
        db.businessUnitCode = "BU-001";
        db.location = "HYD";
        db.capacity = 1000;
        db.stock = 250;
        db.createdAt = now;
        db.archivedAt = null;

        Warehouse domain = db.toWarehouse();

        assertNotNull(domain);
        assertEquals("BU-001", domain.businessUnitCode);
        assertEquals("HYD", domain.location);
        assertEquals(1000, domain.capacity);
        assertEquals(250, domain.stock);
        assertEquals(now, domain.createdAt);
        assertNull(domain.archivedAt);
    }

    @Test
    void shouldMapArchivedWarehouseCorrectly() {
        LocalDateTime created = LocalDateTime.now().minusDays(10);
        LocalDateTime archived = LocalDateTime.now();

        DbWarehouse db = new DbWarehouse();
        db.businessUnitCode = "BU-ARCH";
        db.location = "BLR";
        db.capacity = 500;
        db.stock = 0;
        db.createdAt = created;
        db.archivedAt = archived;

        Warehouse domain = db.toWarehouse();

        assertEquals("BU-ARCH", domain.businessUnitCode);
        assertEquals("BLR", domain.location);
        assertEquals(500, domain.capacity);
        assertEquals(0, domain.stock);
        assertEquals(created, domain.createdAt);
        assertEquals(archived, domain.archivedAt);
    }

    @Test
    void shouldHandleNullFieldsGracefully() {
        DbWarehouse db = new DbWarehouse();

        Warehouse domain = db.toWarehouse();

        assertNotNull(domain);
        assertNull(domain.businessUnitCode);
        assertNull(domain.location);
        assertNull(domain.capacity);
        assertNull(domain.stock);
        assertNull(domain.createdAt);
        assertNull(domain.archivedAt);
    }

    @Test
    void toWarehouseShouldReturnNewInstanceEachTime() {
        DbWarehouse db = new DbWarehouse();
        db.businessUnitCode = "BU-X";

        Warehouse w1 = db.toWarehouse();
        Warehouse w2 = db.toWarehouse();

        assertNotSame(w1, w2);
        assertEquals(w1.businessUnitCode, w2.businessUnitCode);
    }
}
