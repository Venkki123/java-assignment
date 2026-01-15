package com.fulfilment.application.monolith.fulfilment;

import java.util.List;

@jakarta.enterprise.context.ApplicationScoped
public class FulfilmentRepository {

  public List<Fulfilment> findByStoreAndProduct(Long storeId, Long productId) {
    return Fulfilment.list("store.id = ?1 and product.id = ?2", storeId, productId);
  }

  public List<Fulfilment> findByStore(Long storeId) {
    return Fulfilment.list("store.id = ?1", storeId);
  }

  public List<Fulfilment> findByWarehouse(Long warehouseId) {
    return Fulfilment.list("warehouse.id = ?1", warehouseId);
  }

  public void persist(Fulfilment f) {
    f.persist();
  }

  public Fulfilment findById(Long id) {
    return Fulfilment.findById(id);
  }

  public void delete(Fulfilment f) {
    f.delete();
  }
}
