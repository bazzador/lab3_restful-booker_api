package org.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class UpdateBookingTest {

    private static final String requestBodyToken = "{\n" +
            "  \"username\": \"admin\",\n" +
            "  \"password\": \"password123\" \n}";

    private static final String requestBodyCreate = "{\n" +
            "  \"firstname\": \"Ivan\",\n" +
            "  \"lastname\": \"Latysh\",\n" +
            "  \"totalprice\": 310,\n" +
            "  \"depositpaid\": true,\n" +
            "  \"bookingdates\": {\n" +
            "    \"checkin\": \"2025-01-24\",\n" +
            "    \"checkout\": \"2025-02-12\"\n" +
            "  },\n" +
            "  \"additionalneeds\": \"WIFI\"\n" +
            "}";

    private static final String requestBodyUpdate = "{\n" +
            "  \"firstname\": \"Ivan\",\n" +
            "  \"lastname\": \"Latysh\",\n" +
            "  \"totalprice\": 111,\n" +
            "  \"depositpaid\": true,\n" +
            "  \"bookingdates\": {\n" +
            "    \"checkin\": \"2026-01-24\",\n" +
            "    \"checkout\": \"2027-02-12\"\n" +
            "  },\n" +
            "  \"additionalneeds\": \"Minibar\"\n" +
            "}";

    private static final String invalidUpdateBody = "{ \"firstname\": 999 }";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void putRequestUpdateBooking() {

        Response responseToken = given()
                .header("Content-type", "application/json")
                .body(requestBodyToken)
                .post("/auth")
                .then()
                .extract().response();

        String token = responseToken.jsonPath().getString("token");

        Response responseCreate = given()
                .header("Content-type", "application/json")
                .body(requestBodyCreate)
                .post("/booking")
                .then()
                .extract().response();

        int bookingId = responseCreate.jsonPath().getInt("bookingid");

        Response responseUpdate = given()
                .header("Content-Type", "application/json")
                .header("Cookie", "token=" + token)
                .body(requestBodyUpdate)
                .put("/booking/" + bookingId)
                .then()
                .extract().response();

        Assertions.assertEquals(200, responseUpdate.statusCode());
    }

    @Test
    public void putRequestUpdateBooking_NoToken() {
        Response response = given()
                .header("Content-Type", "application/json")
                .body(requestBodyUpdate)
                .put("/booking/1")
                .then()
                .extract().response();

        Assertions.assertEquals(403, response.statusCode());
    }

    @Test
    public void putRequestUpdateBooking_InvalidData() {
        Response responseToken = given()
                .header("Content-type", "application/json")
                .body(requestBodyToken)
                .post("/auth")
                .then()
                .extract().response();

        String token = responseToken.jsonPath().getString("token");

        Response response = given()
                .header("Content-Type", "application/json")
                .header("Cookie", "token=" + token)
                .body(invalidUpdateBody)
                .put("/booking/1")
                .then()
                .extract().response();

        Assertions.assertEquals(500, response.statusCode());
    }
}
