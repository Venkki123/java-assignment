package com.fulfilment.application.monolith.warehouses.domain.ports;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class LocationResolverTest {

    @Test
    void shouldResolveLocationByIdentifier() {
        LocationResolver resolver = mock(LocationResolver.class);

        Location location = new Location("LOC-1", 5, 10_000);
        when(resolver.resolveByIdentifier("LOC-1")).thenReturn(location);

        Location resolved = resolver.resolveByIdentifier("LOC-1");

        assertNotNull(resolved);
        assertEquals("LOC-1", resolved.identification);
        assertEquals(5, resolved.maxNumberOfWarehouses);
        assertEquals(10_000, resolved.maxCapacity);

        verify(resolver).resolveByIdentifier("LOC-1");
    }
}
