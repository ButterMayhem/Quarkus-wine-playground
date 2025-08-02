package com.example.localization;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest()
public class LocalizationTest {
    @Test
    public void testGetGreetingWithUserLocale() {
        given()
                .queryParam("locale", "sk")
                .when()
                .get("/translation/WineEnvironmentExistsAlready")
                .then()
                .statusCode(200)
                .contentType(ContentType.TEXT)
                .body(equalTo("Manazovane wine prostredie uz existuje:"));
    }

    @Test
    public void testGetGreetingWithDefaultLocale() {
        given()
                .queryParam("locale", "en")
                .when()
                .get("/translation/WineEnvironmentExistsAlready")
                .then()
                .statusCode(200)
                .contentType(ContentType.TEXT)
                .body(equalTo("A managed environment has already been created for the following wine prefix:"));
    }
}
