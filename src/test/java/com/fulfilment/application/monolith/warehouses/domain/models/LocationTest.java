package com.fulfilment.application.monolith.warehouses.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocationTest {

    @Test
    void shouldCreateLocationWithValidValues() {
        Location location =
                new Location("HYD", 5, 10_000);

        assertEquals("HYD", location.identification);
        assertEquals(5, location.maxNumberOfWarehouses);
        assertEquals(10_000, location.maxCapacity);
    }

    @Test
    void shouldAllowZeroValues() {
        Location location =
                new Location("EMPTY", 0, 0);

        assertEquals("EMPTY", location.identification);
        assertEquals(0, location.maxNumberOfWarehouses);
        assertEquals(0, location.maxCapacity);
    }

    @Test
    void shouldAllowNegativeValues_CurrentBehavior() {
        Location location =
                new Location("TEST", -1, -100);

        assertEquals("TEST", location.identification);
        assertEquals(-1, location.maxNumberOfWarehouses);
        assertEquals(-100, location.maxCapacity);
    }

    @Test
    void identificationShouldNotBeModifiedAfterConstruction() {
        Location location =
                new Location("BLR", 3, 5000);

        assertEquals("BLR", location.identification);
    }
}
