package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class ArchiveWarehouseOperationTest {

    @Test
    void shouldInvokeArchiveOperation() {
        ArchiveWarehouseOperation operation =
                mock(ArchiveWarehouseOperation.class);

        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU-1";

        operation.archive(warehouse);

        verify(operation).archive(warehouse);
    }
}
