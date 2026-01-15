package com.fulfilment.application.monolith.warehouse;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * Warehouse entity used by the WarehouseResource.
 */
@Entity
public class Warehouse extends PanacheEntity {

  @Column(unique = true, nullable = false)
  public String businessUnitCode;

  @Column(nullable = false)
  public String locationCode;

  // total capacity of the warehouse
  public int capacity;

  // total current stock (sum of all items)
  public int stock;

  // archived flag
  public boolean archived;

  // ...existing code...
}

