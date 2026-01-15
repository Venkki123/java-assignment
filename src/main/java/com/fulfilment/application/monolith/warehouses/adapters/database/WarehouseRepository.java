package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse db = new DbWarehouse();
    db.businessUnitCode = warehouse.businessUnitCode;
    db.location = warehouse.location;
    db.capacity = warehouse.capacity;
    db.stock = warehouse.stock;
    db.createdAt = LocalDateTime.now();
    db.archivedAt = warehouse.archivedAt;
    persist(db);
  }

  @Override
  public void update(Warehouse warehouse) {
    // find by business unit code and update fields
    DbWarehouse existing = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (existing == null) {
      // if not found, create as fallback
      create(warehouse);
      return;
    }
    existing.location = warehouse.location;
    existing.capacity = warehouse.capacity;
    existing.stock = warehouse.stock;
    existing.archivedAt = warehouse.archivedAt;
    // Panache will persist changes automatically for managed entities
    persist(existing);
  }

  @Override
  public void remove(Warehouse warehouse) {
    // Archive instead of hard delete: set archivedAt timestamp
    DbWarehouse existing = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (existing != null) {
      existing.archivedAt = LocalDateTime.now();
      persist(existing);
    }
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse db = find("businessUnitCode", buCode).firstResult();
    if (db == null) {
      return null;
    }
    return db.toWarehouse();
  }
}
