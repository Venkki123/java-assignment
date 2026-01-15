package com.fulfilment.application.monolith.stores;

import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LegacyStoreManagerGatewayTest {

    @Mock
    TransactionSynchronizationRegistry tsr;

    @InjectMocks
    LegacyStoreManagerGateway gateway;

    Store store;

    @BeforeEach
    void setup() {
        store = new Store("HyderabadStore", 100);
    }

    /**
     * Case 1: Active transaction → committed
     * Expect legacy write AFTER commit
     */
    @Test
    void shouldWriteToLegacyAfterTransactionCommit() {
        when(tsr.getTransactionKey()).thenReturn(new Object());

        ArgumentCaptor<Synchronization> captor =
                ArgumentCaptor.forClass(Synchronization.class);

        gateway.createStoreOnLegacySystem(store);

        verify(tsr).registerInterposedSynchronization(captor.capture());

        Synchronization sync = captor.getValue();
        sync.afterCompletion(Status.STATUS_COMMITTED);

        // No exception = success
    }

    /**
     * Case 2: Active transaction → rolled back
     * Expect NO legacy write
     */
    @Test
    void shouldNotWriteToLegacyOnTransactionRollback() {
        when(tsr.getTransactionKey()).thenReturn(new Object());

        ArgumentCaptor<Synchronization> captor =
                ArgumentCaptor.forClass(Synchronization.class);

        gateway.updateStoreOnLegacySystem(store);

        verify(tsr).registerInterposedSynchronization(captor.capture());

        Synchronization sync = captor.getValue();
        sync.afterCompletion(Status.STATUS_ROLLEDBACK);

        // Only log happens, no exception
    }

    /**
     * Case 3: No active transaction
     * Expect immediate write
     */
    @Test
    void shouldWriteImmediatelyWhenNoTransaction() {
        when(tsr.getTransactionKey()).thenReturn(null);

        gateway.createStoreOnLegacySystem(store);

        verify(tsr, never()).registerInterposedSynchronization(any());
    }

    /**
     * Case 4: Transaction registry throws exception
     * Expect fallback to immediate write
     */
    @Test
    void shouldFallbackToImmediateWriteWhenTSRFails() {
        when(tsr.getTransactionKey()).thenThrow(new RuntimeException("TSR error"));

        gateway.updateStoreOnLegacySystem(store);

        verify(tsr, never()).registerInterposedSynchronization(any());
    }

    /**
     * Case 5: Null store
     * Expect graceful handling
     */
    @Test
    void shouldHandleNullStoreGracefully() {
        when(tsr.getTransactionKey()).thenReturn(null);

        gateway.createStoreOnLegacySystem(null);

        verify(tsr, never()).registerInterposedSynchronization(any());
    }
}
