package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArchiveWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @InjectMocks
    ArchiveWarehouseUseCase useCase;

    Warehouse existingWarehouse;

    @BeforeEach
    void setup() {
        existingWarehouse = new Warehouse();
        existingWarehouse.businessUnitCode = "BU-1";
        existingWarehouse.archivedAt = null;
    }

    // ------------------------------------------------
    // HAPPY PATH
    // ------------------------------------------------

    @Test
    void shouldArchiveExistingWarehouse() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(existingWarehouse);

        useCase.archive(existingWarehouse);

        ArgumentCaptor<Warehouse> captor =
                ArgumentCaptor.forClass(Warehouse.class);

        verify(warehouseStore).update(captor.capture());

        Warehouse updated = captor.getValue();
        assertNotNull(updated.archivedAt);
        assertTrue(updated.archivedAt.isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    // ------------------------------------------------
    // VALIDATION
    // ------------------------------------------------

    @Test
    void shouldThrowExceptionWhenWarehouseIsNull() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.archive(null));

        assertEquals("Invalid warehouse data", ex.getMessage());
        verifyNoInteractions(warehouseStore);
    }

    @Test
    void shouldThrowExceptionWhenBusinessUnitCodeIsNull() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = null;

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.archive(w));

        assertEquals("Invalid warehouse data", ex.getMessage());
        verifyNoInteractions(warehouseStore);
    }

    @Test
    void shouldThrowExceptionWhenBusinessUnitCodeIsBlank() {
        Warehouse w = new Warehouse();
        w.businessUnitCode = "   ";

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class,
                        () -> useCase.archive(w));

        assertEquals("Invalid warehouse data", ex.getMessage());
        verifyNoInteractions(warehouseStore);
    }

    // ------------------------------------------------
    // NON-EXISTING WAREHOUSE
    // ------------------------------------------------

    @Test
    void shouldThrowExceptionWhenWarehouseDoesNotExist() {
        when(warehouseStore.findByBusinessUnitCode("BU-1"))
                .thenReturn(null);

        IllegalStateException ex =
                assertThrows(IllegalStateException.class,
                        () -> useCase.archive(existingWarehouse));

        assertEquals("Warehouse does not exist", ex.getMessage());
        verify(warehouseStore, never()).update(any());
    }
}
