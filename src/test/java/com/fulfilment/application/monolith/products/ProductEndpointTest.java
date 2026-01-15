package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String path = "product";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));

    // Delete the TONSTAD:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, TONSTAD should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString("TONSTAD")), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  public void createProductReturns201AndProductHasId() {
    String json = "{\"name\":\"NewProduct\",\"description\":\"desc\",\"price\":12.5,\"stock\":3}";
    Integer id =
        given()
            .contentType("application/json")
            .body(json)
            .when()
            .post("product")
            .then()
            .statusCode(201)
            .extract()
            .path("id");

    given().when().get("product/" + id).then().statusCode(200).body(containsString("NewProduct"));

    // cleanup
    given().when().delete("product/" + id).then().statusCode(204);
  }

  @Test
  public void createWithIdSetReturns422() {
    String json = "{\"id\":999,\"name\":\"Bad\"}";
    given()
        .contentType("application/json")
        .body(json)
        .when()
        .post("product")
        .then()
        .statusCode(422);
  }

  @Test
  public void getNonExistingProductReturns404() {
    given().when().get("product/999999").then().statusCode(404);
  }

  @Test
  public void updateProductSuccessfully() {
    String create = "{\"name\":\"UpProduct\",\"description\":\"d\",\"price\":5.0,\"stock\":1}";
    Integer id =
        given().contentType("application/json").body(create).when().post("product").then().statusCode(201).extract().path("id");

    String update = "{\"name\":\"UpProduct2\",\"description\":\"dd\",\"price\":6.0,\"stock\":2}";
    given().contentType("application/json").body(update).when().put("product/" + id).then().statusCode(200).body(containsString("UpProduct2"));

    // cleanup
    given().when().delete("product/" + id).then().statusCode(204);
  }

  @Test
  public void updateWithoutNameReturns422() {
    String create = "{\"name\":\"Tmp\",\"stock\":1}";
    Integer id =
        given().contentType("application/json").body(create).when().post("product").then().statusCode(201).extract().path("id");

    String badUpdate = "{\"description\":\"no name\"}";
    given().contentType("application/json").body(badUpdate).when().put("product/" + id).then().statusCode(422);

    // cleanup
    given().when().delete("product/" + id).then().statusCode(204);
  }

  @Test
  public void updateNonExistingReturns404() {
    String update = "{\"name\":\"X\"}";
    given().contentType("application/json").body(update).when().put("product/999999").then().statusCode(404);
  }

  @Test
  public void deleteNonExistingReturns404() {
    given().when().delete("product/999999").then().statusCode(404);
  }
}
