package tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

public class ApiTest {

    private static final String BASE_URL = "https://demoqa.com";

    @BeforeClass
    public void setup() {
        // Set base URI once for all tests in this class
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void testGetAllBooksReturns200() {
        given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200);
    }

    @Test
    public void testGetAllBooksListIsNotEmpty() {
        given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .body("books", notNullValue())
                .body("books.size()", greaterThan(0));
    }

    @Test
    public void testBooksHaveRequiredFields() {
        given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .body("books[0].isbn", notNullValue())
                .body("books[0].title", notNullValue())
                .body("books[0].author", notNullValue());
    }

    @Test
    public void testGetSingleBookByIsbn() {
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .extract().response();

        String firstIsbn = response.jsonPath().getString("books[0].isbn");
        String firstTitle = response.jsonPath().getString("books[0].title");

        given()
                .header("Content-Type", "application/json")
                .queryParam("ISBN", firstIsbn)
        .when()
                .get("/BookStore/v1/Book")
        .then()
                .statusCode(200)
                .body("title", equalTo(firstTitle));
    }

    @Test
    public void testGetBookWithInvalidIsbnReturns400() {
        given()
                .header("Content-Type", "application/json")
                .queryParam("ISBN", "INVALID-ISBN-000")
        .when()
                .get("/BookStore/v1/Book")
        .then()
                .statusCode(400);
    }
}