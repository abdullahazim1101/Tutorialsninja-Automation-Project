package tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestLogManager;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

public class ApiTest {

    private static final String BASE_URL = "https://demoqa.com";

    @BeforeClass
    public void setup() {
        // Set base URI once for all tests in this class
        RestAssured.baseURI = BASE_URL;
    }

    @Test(description = "Verify that getting all books returns HTTP 200")
    public void testGetAllBooksReturns200() {
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books");

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());
        TestLogManager.info("Response body (truncated): " + truncate(response.asString(), 500));

        response.then()
                .statusCode(200);
    }

    @Test(description = "Verify that the books list is not empty")
    public void testGetAllBooksListIsNotEmpty() {
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books");

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());

        response.then()
                .statusCode(200)
                .body("books", notNullValue())
                .body("books.size()", greaterThan(0));

        TestLogManager.info("Validation passed: books list exists and size > 0");
    }

    @Test(description = "Verify that every book has required fields like ISBN, title, and author")
    public void testBooksHaveRequiredFields() {
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books");

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());

        response.then()
                .statusCode(200)
                .body("books.isbn", everyItem(notNullValue()))
                .body("books.title", everyItem(notNullValue()))
                .body("books.author", everyItem(notNullValue()));

        TestLogManager.info("Validation passed: isbn/title/author fields are present");
    }

    @Test(description = "Verify that fetching a single book by ISBN returns matching title")
    public void testGetSingleBookByIsbn() {
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .extract().response();

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());

        String firstIsbn = response.jsonPath().getString("books[0].isbn");
        String firstTitle = response.jsonPath().getString("books[0].title");

        TestLogManager.info("Extracted first ISBN: " + firstIsbn);
        TestLogManager.info("Extracted first title: " + firstTitle);

        Response singleBookResponse = given()
                .header("Content-Type", "application/json")
                .queryParam("ISBN", firstIsbn)
        .when()
                .get("/BookStore/v1/Book");

        TestLogManager.info("Request: GET /BookStore/v1/Book?ISBN=" + firstIsbn);
        TestLogManager.info("Response status: " + singleBookResponse.statusCode());

        singleBookResponse.then()
                .statusCode(200)
                .body("title", equalTo(firstTitle));

        TestLogManager.info("Validation passed: single book title matches list title");
    }

    @Test(description = "Verify that an invalid ISBN returns HTTP 400")
    public void testGetBookWithInvalidIsbnReturns400() {
        Response response = given()
                .header("Content-Type", "application/json")
                .queryParam("ISBN", "INVALID-ISBN-000")
        .when()
                .get("/BookStore/v1/Book");

        TestLogManager.info("Request: GET /BookStore/v1/Book?ISBN=INVALID-ISBN-000");
        TestLogManager.info("Response status: " + response.statusCode());
        TestLogManager.info("Response body (truncated): " + truncate(response.asString(), 500));

        response.then()
                .statusCode(400);

        TestLogManager.info("Validation passed: invalid ISBN returns 400");
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength) + "...";
    }
}