package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse == null || newWarehouse.businessUnitCode == null || newWarehouse.businessUnitCode.isBlank()) {
      throw new IllegalArgumentException("Invalid warehouse data");
    }

    Warehouse existing = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw new IllegalStateException("Warehouse does not exist");
    }

    // location validation
    if (newWarehouse.location == null || newWarehouse.location.isBlank()) {
      throw new IllegalArgumentException("Location must be provided");
    }
    Location loc = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (loc == null) {
      throw new IllegalArgumentException("Invalid warehouse location");
    }

    // capacity accommodation: new capacity must be >= existing stock
    int newCapacity = newWarehouse.capacity != null ? newWarehouse.capacity : existing.capacity;
    if (newCapacity < (existing.stock != null ? existing.stock : 0)) {
      throw new IllegalStateException("New capacity cannot accommodate existing stock.");
    }

    // stock matching
    if (newWarehouse.stock != null && !newWarehouse.stock.equals(existing.stock)) {
      throw new IllegalStateException("New warehouse stock must match previous warehouse stock.");
    }

    // apply updates
    existing.location = newWarehouse.location;
    existing.capacity = newCapacity;
    // keep existing stock if not provided
    if (newWarehouse.stock != null) {
      existing.stock = newWarehouse.stock;
    }

    warehouseStore.update(existing);
  }
}
