package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()) {
      throw new IllegalArgumentException("Invalid warehouse data");
    }

    String buCode = warehouse.businessUnitCode.trim();
    // uniqueness
    if (warehouseStore.findByBusinessUnitCode(buCode) != null) {
      throw new IllegalStateException("Business Unit Code already exists");
    }

    // validate location
    if (warehouse.location == null || warehouse.location.isBlank()) {
      throw new IllegalArgumentException("Location must be provided");
    }
    Location loc = locationResolver.resolveByIdentifier(warehouse.location);
    if (loc == null) {
      throw new IllegalArgumentException("Invalid warehouse location");
    }

    // check max number of warehouses in location
    long existingAtLocation = warehouseStore.getAll().stream()
        .filter(w -> w.location != null && w.location.equals(loc.identification) && w.archivedAt == null)
        .count();
    if (existingAtLocation >= loc.maxNumberOfWarehouses) {
      throw new IllegalStateException("Maximum number of warehouses reached for location");
    }

    // capacity checks: new total capacity must not exceed location maxCapacity
    int existingTotalCapacity = warehouseStore.getAll().stream()
        .filter(w -> w.location != null && w.location.equals(loc.identification) && w.archivedAt == null)
        .mapToInt(w -> w.capacity != null ? w.capacity : 0)
        .sum();
    int newCapacity = warehouse.capacity != null ? warehouse.capacity : 0;
    if (existingTotalCapacity + newCapacity > loc.maxCapacity) {
      throw new IllegalStateException("Location max capacity exceeded by adding this warehouse");
    }

    // stock <= capacity
    int stock = warehouse.stock != null ? warehouse.stock : 0;
    if (stock > newCapacity) {
      throw new IllegalArgumentException("Stock cannot exceed capacity");
    }

    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;

    // TODO implement this method

    // if all went well, create the warehouse
    warehouseStore.create(warehouse);
  }
}
