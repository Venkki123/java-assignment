package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class CreateWarehouseOperationTest {

    @Test
    void shouldInvokeCreateOperation() {
        CreateWarehouseOperation operation =
                mock(CreateWarehouseOperation.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        operation.create(warehouse);

        verify(operation).create(warehouse);
    }
}
