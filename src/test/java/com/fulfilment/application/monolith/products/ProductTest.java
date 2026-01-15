package com.fulfilment.application.monolith.products;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

  @Test
  void createProductWithNameSetsName() {
    Product p = new Product("Widget");
    assertEquals("Widget", p.name);
    assertNull(p.description);
    assertNull(p.price);
    assertEquals(0, p.stock);
  }

  @Test
  void defaultConstructorCreatesEmptyProduct() {
    Product p = new Product();
    assertNull(p.name);
    assertNull(p.description);
    assertNull(p.price);
    assertEquals(0, p.stock);
  }

  @Test
  void priceCanBeSetAndRetrievedWithPrecision() {
    Product p = new Product("Gadget");
    p.price = new BigDecimal("19.99");
    assertEquals(new BigDecimal("19.99"), p.price);
  }

  @Test
  void stockCanBeUpdatedAndReflected() {
    Product p = new Product("Gadget");
    p.stock = 5;
    assertEquals(5, p.stock);
    p.stock += 10;
    assertEquals(15, p.stock);
  }

  @Test
  void descriptionCanBeSetAndRetrieved() {
    Product p = new Product("Thing");
    p.description = "A useful thing";
    assertEquals("A useful thing", p.description);
  }

  @Test
  void priceValueComparisonIgnoresScale() {
    Product p = new Product("Gizmo");
    p.price = new BigDecimal("19.990");
    assertEquals(0, p.price.compareTo(new BigDecimal("19.99")));
  }

  @Test
  void negativeStockCanBeAssignedAndRetrieved() {
    Product p = new Product("OddItem");
    p.stock = -5;
    assertEquals(-5, p.stock);
  }

  @Test
  void largePriceCanBeHandledWithoutLoss() {
    Product p = new Product("Enterprise");
    BigDecimal large = new BigDecimal("123456789012345.67");
    p.price = large;
    assertEquals(0, p.price.compareTo(large));
  }
}
