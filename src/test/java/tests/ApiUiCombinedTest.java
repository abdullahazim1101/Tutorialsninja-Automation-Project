package tests;

import base.BaseTest;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestLogManager;

import static io.restassured.RestAssured.given;

public class ApiUiCombinedTest extends BaseTest {

    private static final String API_BASE_URL = "https://demoqa.com";
    private static final String UI_BOOKS_URL = "https://demoqa.com/books";

    @BeforeClass
    public void setupApi() {
        // Configure the API base URL once for this class.
        RestAssured.baseURI = API_BASE_URL;
    }

        @Test(description = "Verify that a book title from API is visible on the UI books page")
    public void testApiBookTitleVisibleOnUI() {
        // Step 1: Fetch books from API.
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .extract().response();

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());

        // Step 2: Extract first title from API payload.
        String firstBookTitle = response.jsonPath().getString("books[0].title");
        Assert.assertNotNull(firstBookTitle, "First book title from API should not be null");
        TestLogManager.info("Extracted API first title: " + firstBookTitle);
        Allure.step("API first book title: " + firstBookTitle);
        Allure.addAttachment("API First Book Title", firstBookTitle);

        // Step 3: Open UI books page and wait for rendering.
        page.navigate(UI_BOOKS_URL);
        page.waitForLoadState();
        page.waitForTimeout(2000);
        TestLogManager.info("Navigated to UI page: " + UI_BOOKS_URL);

        // Capture first visible book title from UI for reporting.
        String firstUiBookTitle = page.locator("a[href*='/books?search=']").first().textContent();
        if (firstUiBookTitle != null) {
            firstUiBookTitle = firstUiBookTitle.trim();
        }
        TestLogManager.info("UI first visible title: " + firstUiBookTitle);
        Allure.step("UI first visible book title: " + firstUiBookTitle);
        Allure.addAttachment("UI First Visible Book Title", String.valueOf(firstUiBookTitle));

        // Step 4: Validate the same title is visible in UI.
        boolean titleVisible = page.isVisible("text=" + firstBookTitle);
        TestLogManager.info("Visibility check for API title on UI: " + titleVisible);
        Allure.step("Is API title visible on UI: " + titleVisible);
        Assert.assertTrue(titleVisible,
                "Book title from API should be visible on UI. Title: " + firstBookTitle);
    }

    @Test(description = "Verify that ISBN, title, and author on UI match API values for the first book")
    public void testBookDetailsIsbnTitleAuthorMatchApi() {
        // Step 1: Get the first book data from API.
        Response response = given()
                .header("Content-Type", "application/json")
        .when()
                .get("/BookStore/v1/Books")
        .then()
                .statusCode(200)
                .extract().response();

        TestLogManager.info("Request: GET /BookStore/v1/Books");
        TestLogManager.info("Response status: " + response.statusCode());

        String apiIsbn = response.jsonPath().getString("books[0].isbn");
        String apiTitle = response.jsonPath().getString("books[0].title");
        String apiAuthor = response.jsonPath().getString("books[0].author");

        TestLogManager.info("Extracted API book: isbn=" + apiIsbn + ", title=" + apiTitle + ", author=" + apiAuthor);

        Assert.assertNotNull(apiIsbn, "API ISBN should not be null");
        Assert.assertNotNull(apiTitle, "API title should not be null");
        Assert.assertNotNull(apiAuthor, "API author should not be null");

        Allure.addAttachment("API ISBN", apiIsbn);
        Allure.addAttachment("API Title", apiTitle);
        Allure.addAttachment("API Author", apiAuthor);

        // Step 2: Open books UI and go to first book details page.
        page.navigate(UI_BOOKS_URL);
        page.waitForLoadState();
        page.waitForTimeout(2000);
        page.locator("a[href*='/books?search=']").first().click();
        page.waitForLoadState();
        TestLogManager.info("Opened first book details page on UI");

        // Step 3: Read ISBN, title and author from details UI.
        String uiIsbn = page.locator("#ISBN-wrapper #userName-value").textContent().trim();
        String uiTitle = page.locator("#title-wrapper #userName-value").textContent().trim();
        String uiAuthor = page.locator("#author-wrapper #userName-value").textContent().trim();

        TestLogManager.info("Captured UI book: isbn=" + uiIsbn + ", title=" + uiTitle + ", author=" + uiAuthor);

        Allure.addAttachment("UI ISBN", uiIsbn);
        Allure.addAttachment("UI Title", uiTitle);
        Allure.addAttachment("UI Author", uiAuthor);

        // Step 4: Validate API and UI values match.
        Assert.assertEquals(uiIsbn, apiIsbn, "UI ISBN should match API ISBN");
        Assert.assertEquals(uiTitle, apiTitle, "UI title should match API title");
        Assert.assertEquals(uiAuthor, apiAuthor, "UI author should match API author");
    }
}
