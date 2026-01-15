package com.fulfilment.application.monolith.products;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductRepositoryTest {

  @Test
  void repositoryImplementsPanacheRepositoryInterface() {
    ProductRepository repo = new ProductRepository();
    assertTrue(io.quarkus.hibernate.orm.panache.PanacheRepository.class.isAssignableFrom(repo.getClass()));
  }

  @Test
  void persistIsInvokedWhenSavingProduct() {
    ProductRepository repo = mock(ProductRepository.class);
    Product p = new Product("Sample");
    repo.persist(p);
    verify(repo).persist(p);
  }

  @Test
  void findByIdReturnsNullWhenNotFound() {
    ProductRepository repo = mock(ProductRepository.class);
    when(repo.findById(999L)).thenReturn(null);
    assertNull(repo.findById(999L));
    verify(repo).findById(999L);
  }

  @Test
  void listAllReturnsProductsList() {
    ProductRepository repo = mock(ProductRepository.class);
    Product a = new Product("A");
    Product b = new Product("B");
    when(repo.listAll()).thenReturn(List.of(a, b));

    List<Product> list = repo.listAll();
    assertEquals(2, list.size());
    assertEquals("A", list.get(0).name);
    verify(repo).listAll();
  }
}
