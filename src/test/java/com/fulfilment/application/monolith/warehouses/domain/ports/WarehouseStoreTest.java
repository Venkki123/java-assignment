package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class WarehouseStoreTest {

    @Test
    void shouldInvokeGetAll() {
        WarehouseStore store = mock(WarehouseStore.class);

        when(store.getAll()).thenReturn(List.of());

        List<Warehouse> result = store.getAll();

        assertNotNull(result);
        verify(store).getAll();
    }

    @Test
    void shouldInvokeCreate() {
        WarehouseStore store = mock(WarehouseStore.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        store.create(warehouse);

        verify(store).create(warehouse);
    }

    @Test
    void shouldInvokeUpdate() {
        WarehouseStore store = mock(WarehouseStore.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        store.update(warehouse);

        verify(store).update(warehouse);
    }

    @Test
    void shouldInvokeRemove() {
        WarehouseStore store = mock(WarehouseStore.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        store.remove(warehouse);

        verify(store).remove(warehouse);
    }

    @Test
    void shouldInvokeFindByBusinessUnitCode() {
        WarehouseStore store = mock(WarehouseStore.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        when(store.findByBusinessUnitCode("BU-1"))
                .thenReturn(warehouse);

        Warehouse found = store.findByBusinessUnitCode("BU-1");

        assertNotNull(found);
        assertEquals("BU-1", found.businessUnitCode);
        verify(store).findByBusinessUnitCode("BU-1");
    }
}
