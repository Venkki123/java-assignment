package com.fulfilment.application.monolith.fulfilment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouse.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import jakarta.transaction.Transactional;

@QuarkusTest
public class FulfilmentResourceTest {

  @Test
  @Transactional
  public void createFulfilmentSuccessfully() {
    Product p = new Product("FP1");
    p.persist();
    Store s = new Store("FS1");
    s.persist();
    Warehouse w = new Warehouse();
    w.businessUnitCode = "FW1";
    w.location = "LOC-A";
    w.capacity = 100;
    w.stock = 10;
    w.persist();

    String payload = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w.id);

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("fulfilment")
        .then()
        .statusCode(201)
        .body(containsString("FW1"));
  }

  @Test
  @Transactional
  public void createFulfilmentFailsWhenProductMissing() {
    Store s = new Store("FS2");
    s.persist();
    Warehouse w = new Warehouse();
    w.businessUnitCode = "FW2";
    w.location = "LOC-A";
    w.capacity = 100;
    w.stock = 0;
    w.persist();

    String payload = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", 999999, s.id, w.id);

    given()
        .contentType("application/json")
        .body(payload)
        .when()
        .post("fulfilment")
        .then()
        .statusCode(404);
  }

  @Test
  @Transactional
  public void createFailsWhenProductAlreadyHasTwoWarehousesForStore() {
    Product p = new Product("FP-P2");
    p.persist();
    Store s = new Store("FS-P2");
    s.persist();

    Warehouse w1 = new Warehouse(); w1.businessUnitCode = "FW-P2-1"; w1.location = "LOC-A"; w1.capacity = 100; w1.stock = 0; w1.persist();
    Warehouse w2 = new Warehouse(); w2.businessUnitCode = "FW-P2-2"; w2.location = "LOC-A"; w2.capacity = 100; w2.stock = 0; w2.persist();
    Warehouse w3 = new Warehouse(); w3.businessUnitCode = "FW-P2-3"; w3.location = "LOC-A"; w3.capacity = 100; w3.stock = 0; w3.persist();

    String payload1 = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w1.id);
    String payload2 = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w2.id);
    String payload3 = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w3.id);

    given().contentType("application/json").body(payload1).when().post("fulfilment").then().statusCode(201);
    given().contentType("application/json").body(payload2).when().post("fulfilment").then().statusCode(201);
    given().contentType("application/json").body(payload3).when().post("fulfilment").then().statusCode(422);
  }

  @Test
  @Transactional
  public void createFailsWhenStoreAlreadyHasThreeDistinctWarehouses() {
    Store s = new Store("FS-3W"); s.persist();

    Product p1 = new Product("FP-S1"); p1.persist();
    Product p2 = new Product("FP-S2"); p2.persist();
    Product p3 = new Product("FP-S3"); p3.persist();
    Product p4 = new Product("FP-S4"); p4.persist();

    Warehouse wa = new Warehouse(); wa.businessUnitCode = "FW-S-1"; wa.location = "LOC-A"; wa.capacity = 100; wa.stock = 0; wa.persist();
    Warehouse wb = new Warehouse(); wb.businessUnitCode = "FW-S-2"; wb.location = "LOC-A"; wb.capacity = 100; wb.stock = 0; wb.persist();
    Warehouse wc = new Warehouse(); wc.businessUnitCode = "FW-S-3"; wc.location = "LOC-A"; wc.capacity = 100; wc.stock = 0; wc.persist();
    Warehouse wd = new Warehouse(); wd.businessUnitCode = "FW-S-4"; wd.location = "LOC-A"; wd.capacity = 100; wd.stock = 0; wd.persist();

    String pwa = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p1.id, s.id, wa.id);
    String pwb = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p2.id, s.id, wb.id);
    String pwc = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p3.id, s.id, wc.id);
    String pwd = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p4.id, s.id, wd.id);

    given().contentType("application/json").body(pwa).when().post("fulfilment").then().statusCode(201);
    given().contentType("application/json").body(pwb).when().post("fulfilment").then().statusCode(201);
    given().contentType("application/json").body(pwc).when().post("fulfilment").then().statusCode(201);
    given().contentType("application/json").body(pwd).when().post("fulfilment").then().statusCode(422);
  }

  @Test
  @Transactional
  public void createFailsWhenWarehouseStoresMoreThanFiveProducts() {
    Store s = new Store("FS-W5"); s.persist();
    Warehouse w = new Warehouse(); w.businessUnitCode = "FW-W5"; w.location = "LOC-A"; w.capacity = 1000; w.stock = 0; w.persist();

    for (int i = 1; i <= 5; i++) {
      Product p = new Product("WP" + i); p.persist();
      String payload = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w.id);
      given().contentType("application/json").body(payload).when().post("fulfilment").then().statusCode(201);
    }

    Product p6 = new Product("WP6"); p6.persist();
    String payload6 = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p6.id, s.id, w.id);
    given().contentType("application/json").body(payload6).when().post("fulfilment").then().statusCode(422);
  }

  @Test
  @Transactional
  public void listAndDeleteFulfilmentLifecycle() {
    Product p = new Product("FPL1"); p.persist();
    Store s = new Store("FSL1"); s.persist();
    Warehouse w = new Warehouse(); w.businessUnitCode = "FW-L1"; w.location = "LOC-A"; w.capacity = 100; w.stock = 0; w.persist();

    String payload = String.format("{\"product\":{\"id\":%d},\"store\":{\"id\":%d},\"warehouse\":{\"id\":%d}}", p.id, s.id, w.id);
    Integer fid = given().contentType("application/json").body(payload).when().post("fulfilment").then().statusCode(201).extract().path("id");

    given().when().get("fulfilment/store/" + s.id + "/product/" + p.id).then().statusCode(200).body(containsString("FW-L1"));

    given().when().delete("fulfilment/" + fid).then().statusCode(204);

    given().when().get("fulfilment/store/" + s.id + "/product/" + p.id).then().statusCode(200).body("size()", org.hamcrest.Matchers.equalTo(0));
  }
}
