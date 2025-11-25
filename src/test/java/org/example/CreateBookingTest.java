package org.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class CreateBookingTest {

    private static final String requestBody = "{\n" +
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

    private static final String invalidBody = "{ \"firstname\": 123 }";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void postRequestCreateBooking() {
        Response response = given()
                .header("Content-type", "application/json")
                .log().body()
                .body(requestBody)
                .post("/booking")
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals("application/json; charset=utf-8",
                response.getHeader("Content-Type"));

        Assertions.assertEquals("Ivan", response.jsonPath().getString("booking.firstname"));
        Assertions.assertEquals("Latysh", response.jsonPath().getString("booking.lastname"));
        Assertions.assertEquals(310, response.jsonPath().getInt("booking.totalprice"));
    }

    @Test
    public void postRequestCreateBooking_InvalidData() {
        Response response = given()
                .header("Content-type", "application/json")
                .body(invalidBody)
                .post("/booking")
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(500, response.statusCode());
    }
}
