package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class WarehouseRepositoryTest {

    @Inject
    WarehouseRepository repository;

    @BeforeEach
    @Transactional
    void setup() {
        DbWarehouse.deleteAll();
    }

    // ------------------------------------------------
    // CREATE
    // ------------------------------------------------

    @Test
    @Transactional
    void shouldCreateWarehouse() {
        Warehouse warehouse = domainWarehouse("BU-1");

        repository.create(warehouse);

        assertEquals(1, DbWarehouse.count());

        DbWarehouse db = DbWarehouse.find("businessUnitCode", "BU-1").firstResult();
        assertNotNull(db);
        assertNotNull(db.createdAt);
        assertEquals("LOC", db.location);
    }

    // ------------------------------------------------
    // GET ALL
    // ------------------------------------------------

    @Test
    @Transactional
    void shouldReturnAllWarehouses() {
        repository.create(domainWarehouse("BU-1"));
        repository.create(domainWarehouse("BU-2"));

        List<Warehouse> warehouses = repository.getAll();

        assertEquals(2, warehouses.size());
        assertTrue(
                warehouses.stream().anyMatch(w -> w.businessUnitCode.equals("BU-1"))
        );
    }

    // ------------------------------------------------
    // FIND BY BUSINESS UNIT CODE
    // ------------------------------------------------

    @Test
    @Transactional
    void shouldFindWarehouseByBusinessUnitCode() {
        repository.create(domainWarehouse("BU-FIND"));

        Warehouse found = repository.findByBusinessUnitCode("BU-FIND");

        assertNotNull(found);
        assertEquals("BU-FIND", found.businessUnitCode);
    }

    @Test
    @Transactional
    void shouldReturnNullWhenWarehouseNotFound() {
        Warehouse found = repository.findByBusinessUnitCode("UNKNOWN");
        assertNull(found);
    }

    // ------------------------------------------------
    // UPDATE
    // ------------------------------------------------

    @Test
    @Transactional
    void shouldUpdateExistingWarehouse() {
        repository.create(domainWarehouse("BU-UPD"));

        Warehouse updated = domainWarehouse("BU-UPD");
        updated.location = "NEW-LOC";
        updated.capacity = 2000;

        repository.update(updated);

        DbWarehouse db = DbWarehouse.find("businessUnitCode", "BU-UPD").firstResult();
        assertEquals("NEW-LOC", db.location);
        assertEquals(2000, db.capacity);
    }

    @Test
    @Transactional
    void shouldCreateWarehouseWhenUpdateTargetDoesNotExist() {
        Warehouse warehouse = domainWarehouse("BU-FALLBACK");

        repository.update(warehouse);

        assertEquals(1, DbWarehouse.count());
    }

    // ------------------------------------------------
    // REMOVE (SOFT DELETE)
    // ------------------------------------------------

    @Test
    @Transactional
    void shouldArchiveWarehouseOnRemove() {
        repository.create(domainWarehouse("BU-DEL"));

        Warehouse warehouse = domainWarehouse("BU-DEL");
        repository.remove(warehouse);

        DbWarehouse db = DbWarehouse.find("businessUnitCode", "BU-DEL").firstResult();
        assertNotNull(db.archivedAt);
    }

    @Test
    @Transactional
    void removeShouldDoNothingWhenWarehouseDoesNotExist() {
        Warehouse warehouse = domainWarehouse("BU-NOT-EXIST");

        repository.remove(warehouse);

        assertEquals(0, DbWarehouse.count());
    }

    // ------------------------------------------------
    // Helper
    // ------------------------------------------------
    Warehouse domainWarehouse(String bu) {
        Warehouse w = new Warehouse();
        w.businessUnitCode = bu;
        w.location = "LOC";
        w.capacity = 1000;
        w.stock = 100;
        w.archivedAt = null;
        return w;
    }
}
