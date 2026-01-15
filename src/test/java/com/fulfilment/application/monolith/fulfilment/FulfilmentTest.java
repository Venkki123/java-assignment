package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouse.Warehouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FulfilmentTest {

  @Test
  void creatingFulfilmentSetsProductWarehouseAndStore() {
    Product product = new Product("P1");
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "W1";
    Store store = new Store("S1");

    Fulfilment f = new Fulfilment(product, warehouse, store);

    assertSame(product, f.product);
    assertSame(warehouse, f.warehouse);
    assertSame(store, f.store);
  }

  @Test
  void creatingFulfilmentAllowsNullComponents() {
    Fulfilment f = new Fulfilment(null, null, null);
    assertNull(f.product);
    assertNull(f.warehouse);
    assertNull(f.store);
  }

  @Test
  void multipleFulfilmentsCanReferenceSameEntities() {
    Product product = new Product("Shared");
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = "W-SH";
    Store store = new Store("StoreShared");

    Fulfilment f1 = new Fulfilment(product, warehouse, store);
    Fulfilment f2 = new Fulfilment(product, warehouse, store);

    assertNotSame(f1, f2);
    assertSame(f1.product, f2.product);
    assertSame(f1.warehouse, f2.warehouse);
    assertSame(f1.store, f2.store);
  }
}
