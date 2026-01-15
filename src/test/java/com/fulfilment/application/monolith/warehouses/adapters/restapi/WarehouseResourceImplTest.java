package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.warehouse.api.beans.Warehouse as ApiWarehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseResourceImplTest {

    @Mock
    WarehouseRepository repository;

    @InjectMocks
    WarehouseResourceImpl resource;

    Warehouse domainWarehouse;

    @BeforeEach
    void setup() {
        domainWarehouse = new Warehouse();
        domainWarehouse.businessUnitCode = "BU-1";
        domainWarehouse.location = "LOC";
        domainWarehouse.capacity = 1000;
        domainWarehouse.stock = 200;
    }

    // ------------------------------------------------
    // LIST
    // ------------------------------------------------

    @Test
    void shouldListAllWarehouses() {
        when(repository.getAll()).thenReturn(List.of(domainWarehouse));

        List<ApiWarehouse> result = resource.listAllWarehousesUnits();

        assertEquals(1, result.size());
        assertEquals("BU-1", result.get(0).getBusinessUnitCode());
    }

    // ------------------------------------------------
    // CREATE
    // ------------------------------------------------

    @Test
    void shouldCreateNewWarehouse() {
        ApiWarehouse api = new ApiWarehouse();
        api.setBusinessUnitCode("BU-NEW");
        api.setLocation("LOC");
        api.setCapacity(500);
        api.setStock(100);

        ApiWarehouse response = resource.createANewWarehouseUnit(api);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(repository).create(captor.capture());

        Warehouse saved = captor.getValue();
        assertEquals("BU-NEW", saved.businessUnitCode);
        assertEquals(500, saved.capacity);

        assertEquals("BU-NEW", response.getBusinessUnitCode());
    }

    // ------------------------------------------------
    // GET BY ID
    // ------------------------------------------------

    @Test
    void shouldReturnWarehouseWhenFound() {
        when(repository.findByBusinessUnitCode("BU-1"))
                .thenReturn(domainWarehouse);

        ApiWarehouse response =
                resource.getAWarehouseUnitByID("BU-1");

        assertNotNull(response);
        assertEquals("BU-1", response.getBusinessUnitCode());
    }

    @Test
    void shouldReturnNullWhenWarehouseNotFound() {
        when(repository.findByBusinessUnitCode("X"))
                .thenReturn(null);

        ApiWarehouse response =
                resource.getAWarehouseUnitByID("X");

        assertNull(response);
    }

    // ------------------------------------------------
    // ARCHIVE
    // ------------------------------------------------

    @Test
    void shouldArchiveWarehouseWhenExists() {
        when(repository.findByBusinessUnitCode("BU-1"))
                .thenReturn(domainWarehouse);

        resource.archiveAWarehouseUnitByID("BU-1");

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(repository).update(captor.capture());

        Warehouse updated = captor.getValue();
        assertNotNull(updated.archivedAt);
    }

    @Test
    void shouldDoNothingWhenArchivingMissingWarehouse() {
        when(repository.findByBusinessUnitCode("X"))
                .thenReturn(null);

        resource.archiveAWarehouseUnitByID("X");

        verify(repository, never()).update(any());
    }

    // ------------------------------------------------
    // REPLACE
    // ------------------------------------------------

    @Test
    void shouldReplaceWarehouseAndPreserveBusinessUnitCode() {
        when(repository.findByBusinessUnitCode("BU-1"))
                .thenReturn(domainWarehouse);

        ApiWarehouse api = new ApiWarehouse();
        api.setBusinessUnitCode("SHOULD-NOT-CHANGE");
        api.setLocation("NEW-LOC");
        api.setCapacity(2000);
        api.setStock(300);

        ApiWarehouse response =
                resource.replaceTheCurrentActiveWarehouse("BU-1", api);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(repository).update(captor.capture());

        Warehouse updated = captor.getValue();

        assertEquals("BU-1", updated.businessUnitCode);
        assertEquals("NEW-LOC", updated.location);

        assertEquals("BU-1", response.getBusinessUnitCode());
    }

    @Test
    void shouldReturnNullWhenReplacingMissingWarehouse() {
        when(repository.findByBusinessUnitCode("X"))
                .thenReturn(null);

        ApiWarehouse api = new ApiWarehouse();
        api.setBusinessUnitCode("X");

        ApiWarehouse response =
                resource.replaceTheCurrentActiveWarehouse("X", api);

        assertNull(response);
        verify(repository, never()).update(any());
    }
}
