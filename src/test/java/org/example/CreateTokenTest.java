package org.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class CreateTokenTest {

    private static final String requestBody = "{\n" +
            "  \"username\": \"admin\",\n" +
            "  \"password\": \"password123\" \n}";

    private static final String invalidRequestBody = "{\n" +
            "  \"username\": \"wrong\",\n" +
            "  \"password\": \"incorrect\" \n}";

    @BeforeAll
    public static void setup(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void postRequestCreateToken() {
        Response response = given()
                .header("Content-type", "application/json")
                .log().body()
                .body(requestBody)
                .post("/auth")
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals("application/json; charset=utf-8",
                response.getHeader("Content-Type"));

        String token = response.jsonPath().getString("token");
        Assertions.assertTrue(token.matches(".+"));
    }

    @Test
    public void postRequestCreateToken_InvalidData() {
        Response response = given()
                .header("Content-type", "application/json")
                .body(invalidRequestBody)
                .post("/auth")
                .then()
                .log().body()
                .extract().response();

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals("Bad credentials", response.jsonPath().getString("reason"));
    }
}