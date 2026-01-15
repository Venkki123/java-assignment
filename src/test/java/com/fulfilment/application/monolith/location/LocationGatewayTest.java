package com.fulfilment.application.monolith.location;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LocationGatewayTest {

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    // given
    // LocationGateway locationGateway = new LocationGateway();

    // when
    // Location location = locationGateway.resolveByIdentifier("ZWOLLE-001");

    // then
    // assertEquals(location.identification, "ZWOLLE-001");
  }

  @Test
  public void resolveExistingLocationReturnsTrue() {
    LocationGateway locationGateway = new LocationGateway();
    assertTrue(locationGateway.resolveByIdentifier("LOC-A"));
  }

  @Test
  public void resolveIsCaseAndWhitespaceTolerant() {
    LocationGateway locationGateway = new LocationGateway();
    assertTrue(locationGateway.resolveByIdentifier(" loc-a "));
    assertTrue(locationGateway.resolveByIdentifier("loc-b"));
    assertTrue(locationGateway.resolveByIdentifier("LOC-C"));
  }

  @Test
  public void resolveNullOrEmptyReturnsFalse() {
    LocationGateway locationGateway = new LocationGateway();
    assertFalse(locationGateway.resolveByIdentifier(null));
    assertFalse(locationGateway.resolveByIdentifier(""));
    assertFalse(locationGateway.resolveByIdentifier("   "));
  }

  @Test
  public void resolveUnknownLocationReturnsFalse() {
    LocationGateway locationGateway = new LocationGateway();
    assertFalse(locationGateway.resolveByIdentifier("LOC-X"));
  }

  @Test
  public void maxCapacityIsExactMatchOnly() {
    LocationGateway locationGateway = new LocationGateway();
    assertEquals(1000, locationGateway.maxCapacityFor("LOC-A"));
    assertEquals(-1, locationGateway.maxCapacityFor("loc-a"));
  }

  @Test
  public void resolveHandlesTabsAndNewlines() {
    LocationGateway locationGateway = new LocationGateway();
    assertTrue(locationGateway.resolveByIdentifier("\n\tLOC-A\t"));
  }

  @Test
  public void maxCapacityForKnownAndUnknownIdentifiers() {
    LocationGateway locationGateway = new LocationGateway();
    assertEquals(1000, locationGateway.maxCapacityFor("LOC-A"));
    assertEquals(500, locationGateway.maxCapacityFor("LOC-B"));
    assertEquals(-1, locationGateway.maxCapacityFor("UNKNOWN"));
    assertEquals(-1, locationGateway.maxCapacityFor("loc-a"));
  }
}
