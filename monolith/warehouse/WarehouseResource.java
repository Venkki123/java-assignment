package com.fulfilment.application.monolith.warehouse;

import com.fulfilment.application.monolith.location.LocationGateway;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("warehouse")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class WarehouseResource {

  @Inject LocationGateway locationGateway;

  // ...existing code...

  @POST
  @Transactional
  public Response create(Warehouse payload) {
    if (payload == null) {
      throw new WebApplicationException("Invalid payload", 422);
    }
    if (payload.businessUnitCode == null || payload.businessUnitCode.isBlank()) {
      throw new WebApplicationException("Business Unit Code must be provided.", 422);
    }

    // Trim and normalize for uniqueness check (case-insensitive, only non-archived)
    String normalizedCode = payload.businessUnitCode.trim();
    long existingCount =
        Warehouse.count("lower(businessUnitCode) = ?1 and archived = false", normalizedCode.toLowerCase());
    if (existingCount > 0) {
      throw new WebApplicationException("Business Unit Code already exists.", 422);
    }

    // ...existing validation and persist logic...
    payload.businessUnitCode = normalizedCode;
    // ...existing code continues...
    // location validation
    if (payload.locationCode == null || !locationGateway.resolveByIdentifier(payload.locationCode)) {
      throw new WebApplicationException("Invalid warehouse location.", 422);
    }
    int maxForLocation = locationGateway.maxCapacityFor(payload.locationCode);
    if (maxForLocation < 0) {
      throw new WebApplicationException("Unknown location max capacity.", 422);
    }
    if (payload.capacity > maxForLocation) {
      throw new WebApplicationException(
          "Warehouse capacity exceeds maximum for location (" + maxForLocation + ")", 422);
    }
    if (payload.stock > payload.capacity) {
      throw new WebApplicationException("Stock cannot exceed capacity.", 422);
    }

    payload.archived = false;
    payload.persist();
    return Response.status(201).entity(payload).build();
  }

  // ...existing code...

  @PUT
  @Path("{id}")
  @Transactional
  public Warehouse replace(@PathParam("id") Long id, Warehouse payload) {
    if (payload == null) {
      throw new WebApplicationException("Invalid payload", 422);
    }

    Warehouse existing = Warehouse.findById(id);
    if (existing == null) {
      throw new WebApplicationException("Warehouse with id of " + id + " does not exist.", 404);
    }

    // business unit code uniqueness (allow if same id / same code)
    if (payload.businessUnitCode != null) {
      String newCode = payload.businessUnitCode.trim();
      if (!newCode.equalsIgnoreCase(existing.businessUnitCode)) {
        long count =
            Warehouse.count("lower(businessUnitCode) = ?1 and archived = false", newCode.toLowerCase());
        if (count > 0) {
          throw new WebApplicationException("Business Unit Code already exists.", 422);
        }
      }
      payload.businessUnitCode = newCode;
    }

    // ...existing validation and replace logic...
    // location validation (if changed)
    String newLocation = (payload.locationCode != null) ? payload.locationCode : existing.locationCode;
    if (!locationGateway.resolveByIdentifier(newLocation)) {
      throw new WebApplicationException("Invalid warehouse location.", 422);
    }
    int maxForLocation = locationGateway.maxCapacityFor(newLocation);
    if (payload.capacity > maxForLocation) {
      throw new WebApplicationException(
          "Warehouse capacity exceeds maximum for location (" + maxForLocation + ")", 422);
    }

    // Ensure new capacity can handle existing stock
    int newCapacity = (payload.capacity != 0) ? payload.capacity : existing.capacity;
    if (newCapacity < existing.stock) {
      throw new WebApplicationException("New capacity cannot accommodate existing stock.", 422);
    }

    // Ensure stock matches previous warehouse's stock (business rule)
    int newStock = payload.stock;
    if (newStock != 0 && newStock != existing.stock) {
      throw new WebApplicationException("New warehouse stock must match previous warehouse stock.", 422);
    }

    // Apply changes
    if (payload.businessUnitCode != null) {
      existing.businessUnitCode = payload.businessUnitCode;
    }
    existing.locationCode = newLocation;
    existing.capacity = newCapacity;
    // keep existing stock if payload.stock == 0 (no change)
    if (payload.stock != 0) {
      existing.stock = payload.stock;
    }

    existing.persist();
    return existing;
  }

  // ...existing code...
}

