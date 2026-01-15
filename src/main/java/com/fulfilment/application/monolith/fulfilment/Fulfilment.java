package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouse.Warehouse;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class Fulfilment extends PanacheEntity {

  @ManyToOne public Product product;

  @ManyToOne public Warehouse warehouse;

  @ManyToOne public Store store;

  public Fulfilment() {}

  public Fulfilment(Product product, Warehouse warehouse, Store store) {
    this.product = product;
    this.warehouse = warehouse;
    this.store = store;
  }
}
