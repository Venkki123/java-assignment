package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject private WarehouseRepository warehouseRepository;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream().map(this::toWarehouseResponse).toList();
  }

  @Override
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    var domain = toDomain(data);
    warehouseRepository.create(domain);
    return toWarehouseResponse(domain);
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    var domain = warehouseRepository.findByBusinessUnitCode(id);
    if (domain == null) {
      return null;
    }
    return toWarehouseResponse(domain);
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {
    var domain = warehouseRepository.findByBusinessUnitCode(id);
    if (domain != null) {
      domain.archivedAt = java.time.LocalDateTime.now();
      warehouseRepository.update(domain);
    }
  }

  @Override
  public Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode, @NotNull Warehouse data) {
    var existing = warehouseRepository.findByBusinessUnitCode(businessUnitCode);
    if (existing == null) {
      return null;
    }
    var newDomain = toDomain(data);
    // keep business unit code consistent
    newDomain.businessUnitCode = existing.businessUnitCode;
    warehouseRepository.update(newDomain);
    return toWarehouseResponse(newDomain);
  }

  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(
      Warehouse source) {
    var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    domain.businessUnitCode = source.getBusinessUnitCode();
    domain.location = source.getLocation();
    domain.capacity = source.getCapacity();
    domain.stock = source.getStock();
    return domain;
  }
}
