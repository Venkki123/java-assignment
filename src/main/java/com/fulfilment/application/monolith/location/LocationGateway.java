package com.fulfilment.application.monolith.location;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/**
 * Minimal LocationGateway used for warehouse location validation and capacity limits.
 * If your project already contains a LocationGateway, replace usages or merge logic accordingly.
 */
@ApplicationScoped
public class LocationGateway {

  // Simple in-memory location -> maxCapacity mapping for validations.
  // In real app this should query persisted locations.
  private final Map<String, Integer> maxCapacityByLocation = new HashMap<>();

  public LocationGateway() {
    // sample data; adapt or replace if you have real Location data elsewhere
    maxCapacityByLocation.put("LOC-A", 1000);
    maxCapacityByLocation.put("LOC-B", 500);
    maxCapacityByLocation.put("LOC-C", 2000);
  }

  /**
   * Returns true if a location with the given identifier exists (valid location).
   */
  public boolean resolveByIdentifier(String identifier) {
    if (identifier == null) {
      return false;
    }
    String normalized = identifier.trim();
    if (normalized.isEmpty()) {
      return false;
    }
    // check as-is first, then try an uppercase variant to be tolerant to casing
    if (maxCapacityByLocation.containsKey(normalized)) {
      return true;
    }
    String upper = normalized.toUpperCase(Locale.ROOT);
    return maxCapacityByLocation.containsKey(upper);
  }

  /**
   * Returns the maximum capacity allowed for the specified location.
   * If the location is unknown returns -1.
   */
  public int maxCapacityFor(String identifier) {
    return maxCapacityByLocation.getOrDefault(identifier, -1);
  }
}
