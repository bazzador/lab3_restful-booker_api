package org.example;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class GetBookingIdsTest {

    private final String filterByCheckinCheckout = "checkin=2023-03-13&checkout=2025-05-21";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void getRequestGetBookingIds() {
        Response response = given()
                .contentType(ContentType.JSON)
                .get("/booking?" + filterByCheckinCheckout)
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertFalse(response.jsonPath().getList("bookingid").isEmpty());
    }

    @Test
    public void getRequestGetBookingIds_InvalidQuery() {
        Response response = given()
                .contentType(ContentType.JSON)
                .get("/booking?checkin=aaaa")
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(500, response.statusCode());
    }

}