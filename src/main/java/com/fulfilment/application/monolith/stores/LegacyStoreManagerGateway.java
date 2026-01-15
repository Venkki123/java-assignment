package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Files;
import java.nio.file.Path;
import jakarta.annotation.Resource;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.transaction.Synchronization;
import jakarta.transaction.Status;

@ApplicationScoped
public class LegacyStoreManagerGateway {

  @Resource
  private TransactionSynchronizationRegistry tsr;

  public void createStoreOnLegacySystem(Store store) {
    // Defer writing to legacy until after successful transaction commit when possible
    if (tsr != null) {
      try {
        Object txKey = null;
        try {
          txKey = tsr.getTransactionKey();
        } catch (Exception e) {
          // ignore, treat as no active transaction
        }

        if (txKey != null) {
          final Store snapshot = store; // capture reference for lambda
          tsr.registerInterposedSynchronization(
              new Synchronization() {
                @Override
                public void beforeCompletion() {
                  // no-op
                }

                @Override
                public void afterCompletion(int status) {
                  if (status == Status.STATUS_COMMITTED) {
                    writeToFile(snapshot);
                  } else {
                    // transaction rolled back or unknown - skip notifying legacy
                    String name = (snapshot != null && snapshot.name != null) ? snapshot.name : "<unknown>";
                    System.out.println("Transaction not committed; skipping legacy notification for store: " + name);
                  }
                }
              });
          return;
        }
      } catch (Exception e) {
        // Fall back to immediate write if registry not usable
        e.printStackTrace();
      }
    }

    // No active transaction or registry unavailable -> write immediately
    writeToFile(store);
  }

  public void updateStoreOnLegacySystem(Store store) {
    // Defer writing to legacy until after successful transaction commit when possible
    if (tsr != null) {
      try {
        Object txKey = null;
        try {
          txKey = tsr.getTransactionKey();
        } catch (Exception e) {
          // ignore, treat as no active transaction
        }

        if (txKey != null) {
          final Store snapshot = store;
          tsr.registerInterposedSynchronization(
              new Synchronization() {
                @Override
                public void beforeCompletion() {
                  // no-op
                }

                @Override
                public void afterCompletion(int status) {
                  if (status == Status.STATUS_COMMITTED) {
                    writeToFile(snapshot);
                  } else {
                    String name = (snapshot != null && snapshot.name != null) ? snapshot.name : "<unknown>";
                    System.out.println("Transaction not committed; skipping legacy update for store: " + name);
                  }
                }
              });
          return;
        }
      } catch (Exception e) {
        // Fall back to immediate write if registry not usable
        e.printStackTrace();
      }
    }

    // No active transaction or registry unavailable -> write immediately
    writeToFile(store);
  }

  private void writeToFile(Store store) {
    if (store == null) {
      System.out.println("No store provided; skipping legacy write.");
      return;
    }

    Path tempFile = null;
    try {
      // Sanitize prefix for createTempFile (must be at least 3 chars, no control chars)
      String rawName = (store.name == null) ? "store" : store.name;
      String prefix = rawName.replaceAll("[^A-Za-z0-9_-]", "-");
      if (prefix.length() < 3) {
        prefix = (prefix + "store").substring(0, 3);
      }

      tempFile = Files.createTempFile(prefix, ".txt");
      System.out.println("Temporary file created at: " + tempFile.toString());

      String content =
          "Store created. [ name ="
              + rawName
              + " ] [ items on stock ="
              + store.quantityProductsInStock
              + "]";
      Files.write(tempFile, content.getBytes());
      System.out.println("Data written to temporary file.");

      String readContent = new String(Files.readAllBytes(tempFile));
      System.out.println("Data read from temporary file: " + readContent);

    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      if (tempFile != null) {
        try {
          Files.deleteIfExists(tempFile);
          System.out.println("Temporary file deleted.");
        } catch (Exception ex) {
          // best-effort cleanup
          ex.printStackTrace();
        }
      }
    }
  }
}
