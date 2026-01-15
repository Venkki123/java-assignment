package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.warehouse.Warehouse;
import com.fulfilment.application.monolith.stores.Store;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("fulfilment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class FulfilmentResource {

  @Inject FulfilmentRepository fulfilmentRepository;
  @Inject ProductRepository productRepository;

  /**
   * Associate a product-store-warehouse fulfilment.
   * Validates constraints:
   * 1) max 2 warehouses per product per store
   * 2) max 3 warehouses per store
   * 3) max 5 products per warehouse
   */
  @POST
  @Transactional
  public Response create(Fulfilment payload) {
    if (payload == null || payload.product == null || payload.store == null || payload.warehouse == null) {
      throw new WebApplicationException("Invalid payload", 422);
    }

    Product product = productRepository.findById(payload.product.id);
    if (product == null) {
      throw new WebApplicationException("Product not found", 404);
    }
    Store store = Store.findById(payload.store.id);
    if (store == null) {
      throw new WebApplicationException("Store not found", 404);
    }
    Warehouse warehouse = Warehouse.findById(payload.warehouse.id);
    if (warehouse == null) {
      throw new WebApplicationException("Warehouse not found", 404);
    }

    // 1) product per store: max 2 warehouses
    List<Fulfilment> byStoreProduct = fulfilmentRepository.findByStoreAndProduct(store.id, product.id);
    boolean alreadyAssociatedWithThisWarehouse = byStoreProduct.stream().anyMatch(f -> f.warehouse.id.equals(warehouse.id));
    if (!alreadyAssociatedWithThisWarehouse && byStoreProduct.size() >= 2) {
      throw new WebApplicationException("Product already fulfilled by max number of warehouses for this store", 422);
    }

    // 2) store: max 3 warehouses
    List<Fulfilment> byStore = fulfilmentRepository.findByStore(store.id);
    long distinctWarehousesForStore = byStore.stream().map(f -> f.warehouse.id).distinct().count();
    boolean warehouseAlreadyInStore = byStore.stream().anyMatch(f -> f.warehouse.id.equals(warehouse.id));
    if (!warehouseAlreadyInStore && distinctWarehousesForStore >= 3) {
      throw new WebApplicationException("Store already fulfilled by max number of warehouses", 422);
    }

    // 3) warehouse: max 5 products
    List<Fulfilment> byWarehouse = fulfilmentRepository.findByWarehouse(warehouse.id);
    long distinctProductsInWarehouse = byWarehouse.stream().map(f -> f.product.id).distinct().count();
    boolean productAlreadyInWarehouse = byWarehouse.stream().anyMatch(f -> f.product.id.equals(product.id));
    if (!productAlreadyInWarehouse && distinctProductsInWarehouse >= 5) {
      throw new WebApplicationException("Warehouse already storing max number of different products", 422);
    }

    // Create association
    Fulfilment created = new Fulfilment(product, warehouse, store);
    fulfilmentRepository.persist(created);
    return Response.status(201).entity(created).build();
  }

  @GET
  @Path("store/{storeId}/product/{productId}")
  public List<Fulfilment> listForStoreProduct(@PathParam("storeId") Long storeId, @PathParam("productId") Long productId) {
    return fulfilmentRepository.findByStoreAndProduct(storeId, productId);
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(@PathParam("id") Long id) {
    Fulfilment f = fulfilmentRepository.findById(id);
    if (f == null) {
      throw new WebApplicationException("Fulfilment not found", 404);
    }
    fulfilmentRepository.delete(f);
    return Response.status(204).build();
  }
}
