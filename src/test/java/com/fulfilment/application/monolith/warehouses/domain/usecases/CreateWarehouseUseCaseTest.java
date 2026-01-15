package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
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
class CreateWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    LocationResolver locationResolver;

    @InjectMocks
    CreateWarehouseUseCase useCase;

    Warehouse validWarehouse;
    Location location;

    @BeforeEach
    void setup() {
        validWarehouse = new Warehouse();
        validWarehouse.businessUnitCode = "BU-1";
        validWarehouse.location = "LOC";
        validWarehouse.capacity = 1000;
        validWarehouse.stock = 200;

        location = new Location("LOC", 3, 5000);

        when(warehouseStore.getAll()).thenReturn(List.of());
    }

    // ------------------------------------------------
    // HAPPY PATH
    // ------------------------------------------------

    @Test
    void shouldCreateWarehouseSuccessfully() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC"))
                .thenReturn(location);

        useCase.create(validWarehouse);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(warehouseStore).create(captor.capture());

        Warehouse created = captor.getValue();
        assertNotNull(created.createdAt);
        assertNull(created.archivedAt);
        assertEquals("BU-1", created.businessUnitCode);
    }

    // ------------------------------------------------
    // VALIDATION: WAREHOUSE DATA
    // ------------------------------------------------

    @Test
    void shouldFailWhenWarehouseIsNull() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.create(null));

        assertEquals("Invalid warehouse data", ex.getMessage());
        verifyNoInteractions(warehouseStore, locationResolver);
    }

    @Test
    void shouldFailWhenBusinessUnitCodeIsBlank() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "   ";

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.create(w));

        assertEquals("Invalid warehouse data", ex.getMessage());
    }

    // ------------------------------------------------
    // UNIQUENESS
    // ------------------------------------------------

    @Test
    void shouldFailWhenBusinessUnitCodeAlreadyExists() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(new Warehouse());

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals("Business Unit Code already exists", ex.getMessage());
        verify(warehouseStore, never()).create(any());
    }

    // ------------------------------------------------
    // LOCATION VALIDATION
    // ------------------------------------------------

    @Test
    void shouldFailWhenLocationIsMissing() {
        validWarehouse.location = " ";

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals("Location must be provided", ex.getMessage());
    }

    @Test
    void shouldFailWhenLocationIsInvalid() {
        when(locationResolver.resolveByIdentifier("LOC"))
                .thenReturn(null);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals("Invalid warehouse location", ex.getMessage());
    }

    // ------------------------------------------------
    // LOCATION BUSINESS RULES
    // ------------------------------------------------

    @Test
    void shouldFailWhenMaxWarehousesReachedForLocation() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC"))
                .thenReturn(location);

        Warehouse existing = new Warehouse();
        existing.location = "LOC";
        existing.archivedAt = null;

        when(warehouseStore.getAll())
                .thenReturn(List.of(existing, existing, existing));

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals(
                "Maximum number of warehouses reached for location",
                ex.getMessage());
    }

    @Test
    void shouldFailWhenLocationMaxCapacityExceeded() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC"))
                .thenReturn(location);

        Warehouse existing = new Warehouse();
        existing.location = "LOC";
        existing.capacity = 4500;
        existing.archivedAt = null;

        when(warehouseStore.getAll())
                .thenReturn(List.of(existing));

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals(
                "Location max capacity exceeded by adding this warehouse",
                ex.getMessage());
    }

    // ------------------------------------------------
    // STOCK VS CAPACITY
    // ------------------------------------------------

    @Test
    void shouldFailWhenStockExceedsCapacity() {
        validWarehouse.stock = 2000;
        validWarehouse.capacity = 1000;

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC"))
                .thenReturn(location);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.create(validWarehouse));

        assertEquals("Stock cannot exceed capacity", ex.getMessage());
    }
}
