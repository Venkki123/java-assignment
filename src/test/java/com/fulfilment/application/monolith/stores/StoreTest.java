package com.fulfilment.application.monolith.stores;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StoreTest {

  @Test
  void createStoreWithNameSetsName() {
    Store s = new Store("MyStore");
    assertEquals("MyStore", s.name);
    assertEquals(0, s.quantityProductsInStock);
  }

  @Test
  void defaultConstructorCreatesEmptyStore() {
    Store s = new Store();
    assertNull(s.name);
    assertEquals(0, s.quantityProductsInStock);
  }

  @Test
  void quantityProductsInStockCanBeUpdated() {
    Store s = new Store("StockStore");
    s.quantityProductsInStock = 5;
    assertEquals(5, s.quantityProductsInStock);
    s.quantityProductsInStock += 10;
    assertEquals(15, s.quantityProductsInStock);
  }

  @Test
  void multipleStoresAreIndependent() {
    Store a = new Store("A");
    Store b = new Store("B");
    a.quantityProductsInStock = 3;
    b.quantityProductsInStock = 7;
    assertEquals(3, a.quantityProductsInStock);
    assertEquals(7, b.quantityProductsInStock);
  }
}
