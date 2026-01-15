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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReplaceWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    LocationResolver locationResolver;

    @InjectMocks
    ReplaceWarehouseUseCase useCase;

    Warehouse existing;

    @BeforeEach
    void setup() {
        existing = new Warehouse();
        existing.businessUnitCode = "BU-1";
        existing.location = "OLD-LOC";
        existing.capacity = 1000;
        existing.stock = 400;
    }

    // ------------------------------------------------
    // HAPPY PATH
    // ------------------------------------------------

    @Test
    void shouldReplaceWarehouseSuccessfully() {
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "BU-1";
        newWarehouse.location = "NEW-LOC";
        newWarehouse.capacity = 1500;
        newWarehouse.stock = 400;

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("NEW-LOC"))
                .thenReturn(new Location("NEW-LOC", 10, 10_000));

        useCase.replace(newWarehouse);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(warehouseStore).update(captor.capture());

        Warehouse updated = captor.getValue();
        assertEquals("NEW-LOC", updated.location);
        assertEquals(1500, updated.capacity);
        assertEquals(400, updated.stock);
    }

    // ------------------------------------------------
    // INPUT VALIDATION
    // ------------------------------------------------

    @Test
    void shouldFailWhenWarehouseIsNull() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.replace(null));

        assertEquals("Invalid warehouse data", ex.getMessage());
        verifyNoInteractions(warehouseStore, locationResolver);
    }

    @Test
    void shouldFailWhenBusinessUnitCodeIsBlank() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = " ";

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.replace(w));

        assertEquals("Invalid warehouse data", ex.getMessage());
    }

    // ------------------------------------------------
    // EXISTENCE CHECK
    // ------------------------------------------------

    @Test
    void shouldFailWhenWarehouseDoesNotExist() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-X";

        when(warehouseStore.findByBusinessUnitCode("BU-X"))
                .thenReturn(null);

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.replace(w));

        assertEquals("Warehouse does not exist", ex.getMessage());
        verify(warehouseStore, never()).update(any());
    }

    // ------------------------------------------------
    // LOCATION VALIDATION
    // ------------------------------------------------

    @Test
    void shouldFailWhenLocationIsMissing() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = " ";

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.replace(w));

        assertEquals("Location must be provided", ex.getMessage());
    }

    @Test
    void shouldFailWhenLocationIsInvalid() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = "BAD";

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("BAD"))
                .thenReturn(null);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.replace(w));

        assertEquals("Invalid warehouse location", ex.getMessage());
    }

    // ------------------------------------------------
    // CAPACITY & STOCK RULES
    // ------------------------------------------------

    @Test
    void shouldFailWhenNewCapacityBelowExistingStock() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = "NEW-LOC";
        w.capacity = 200; // less than existing stock

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("NEW-LOC"))
                .thenReturn(new Location("NEW-LOC", 10, 10_000));

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.replace(w));

        assertEquals(
                "New capacity cannot accommodate existing stock.",
                ex.getMessage());
    }

    @Test
    void shouldFailWhenStockDoesNotMatchExistingStock() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = "NEW-LOC";
        w.capacity = 1500;
        w.stock = 999; // mismatch

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("NEW-LOC"))
                .thenReturn(new Location("NEW-LOC", 10, 10_000));

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.replace(w));

        assertEquals(
                "New warehouse stock must match previous warehouse stock.",
                ex.getMessage());
    }

    // ------------------------------------------------
    // DEFAULT CAPACITY & STOCK BEHAVIOR
    // ------------------------------------------------

    @Test
    void shouldKeepExistingCapacityWhenNewCapacityIsNull() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = "NEW-LOC";
        w.capacity = null;
        w.stock = 400;

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("NEW-LOC"))
                .thenReturn(new Location("NEW-LOC", 10, 10_000));

        useCase.replace(w);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(warehouseStore).update(captor.capture());

        Warehouse updated = captor.getValue();
        assertEquals(1000, updated.capacity);
    }

    @Test
    void shouldKeepExistingStockWhenNewStockIsNull() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "BU-1";
        w.location = "NEW-LOC";
        w.capacity = 1200;
        w.stock = null;

        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existing);
        when(locationResolver.resolveByIdentifier("NEW-LOC"))
                .thenReturn(new Location("NEW-LOC", 10, 10_000));

        useCase.replace(w);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(warehouseStore).update(captor.capture());

        Warehouse updated = captor.getValue();
        assertEquals(400, updated.stock);
    }
}
