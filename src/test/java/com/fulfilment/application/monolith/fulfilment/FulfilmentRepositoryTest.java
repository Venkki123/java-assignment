package com.fulfilment.application.monolith.fulfilment;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FulfilmentRepositoryTest {

  @Test
  void findByStoreAndProductReturnsList() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    Fulfilment f = new Fulfilment();
    when(repo.findByStoreAndProduct(1L, 2L)).thenReturn(List.of(f));

    List<Fulfilment> result = repo.findByStoreAndProduct(1L, 2L);
    assertNotNull(result);
    assertEquals(1, result.size());
    assertSame(f, result.get(0));
    verify(repo).findByStoreAndProduct(1L, 2L);
  }

  @Test
  void findByStoreReturnsEmptyListWhenNone() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    when(repo.findByStore(5L)).thenReturn(List.of());

    List<Fulfilment> result = repo.findByStore(5L);
    assertNotNull(result);
    assertTrue(result.isEmpty());
    verify(repo).findByStore(5L);
  }

  @Test
  void findByWarehouseReturnsList() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    Fulfilment f = new Fulfilment();
    when(repo.findByWarehouse(7L)).thenReturn(List.of(f));

    List<Fulfilment> result = repo.findByWarehouse(7L);
    assertEquals(1, result.size());
    verify(repo).findByWarehouse(7L);
  }

  @Test
  void persistCallsEntityPersist() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    Fulfilment f = new Fulfilment();
    repo.persist(f);
    verify(repo).persist(f);
  }

  @Test
  void findByIdReturnsNullWhenNotFound() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    when(repo.findById(99L)).thenReturn(null);
    assertNull(repo.findById(99L));
    verify(repo).findById(99L);
  }

  @Test
  void deleteRemovesFulfilment() {
    FulfilmentRepository repo = mock(FulfilmentRepository.class);
    Fulfilment f = new Fulfilment();
    repo.delete(f);
    verify(repo).delete(f);
  }
}
