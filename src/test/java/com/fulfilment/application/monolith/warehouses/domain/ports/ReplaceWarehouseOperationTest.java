package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class ReplaceWarehouseOperationTest {

    @Test
    void shouldInvokeReplaceOperation() {
        ReplaceWarehouseOperation operation =
                mock(ReplaceWarehouseOperation.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        operation.replace(warehouse);

        verify(operation).replace(warehouse);
    }
}
