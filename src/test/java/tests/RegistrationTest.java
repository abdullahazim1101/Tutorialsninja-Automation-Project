package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import pages.RegistrationPage;
import utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("User Account Management")
@Feature("Registration")
public class RegistrationTest extends BaseTest {

    RegistrationPage registrationPage;

    @BeforeMethod
    public void goToRegistrationPage() {
        registrationPage = new RegistrationPage(page);
        registrationPage.clickMyAccount();
        registrationPage.clickRegister();
        WaitUtils.waitForPageLoad(page);
    }

    @Test
    @Story("Mandatory Field Validation")
    @Description("Submitting the form without First Name should display a validation error message")
    public void testMandatoryFieldEmptyShowsError() {
        registrationPage.enterLastName("Hasan");
        registrationPage.enterEmail("test_empty@example.com");
        registrationPage.enterTele("01700000000");
        registrationPage.enterPassword("Test@1234");
        registrationPage.enterConfirmPassword("Test@1234");
        registrationPage.checkPolicy();
        registrationPage.clickContinue();

        boolean errorVisible = page.isVisible("text=First Name must be between 1 and 32 characters!");
        Assert.assertTrue(errorVisible, "Mandatory field error message should be visible when First Name is empty!");
    }

    @Test
    @Story("Privacy Policy Validation")
    @Description("Submitting the form without accepting Privacy Policy should show a warning message")
    public void testWithoutPolicyCheckShowsError() {
        registrationPage.enterFirstName("Rahim");
        registrationPage.enterLastName("Hasan");
        registrationPage.enterEmail("test_policy@example.com");
        registrationPage.enterTele("01700000000");
        registrationPage.enterPassword("Test@1234");
        registrationPage.enterConfirmPassword("Test@1234");
        // Policy checkbox intentionally left unchecked
        registrationPage.clickContinue();

        boolean errorVisible = page.isVisible("text=Warning: You must agree to the Privacy Policy!");
        Assert.assertTrue(errorVisible, "Privacy Policy warning should be visible when policy is not checked!");
    }

    @Test
    @Story("Password Mismatch Validation")
    @Description("Entering a different Confirm Password should display a mismatch error message")
    public void testPasswordMismatchShowsError() {
        registrationPage.enterFirstName("Rahim");
        registrationPage.enterLastName("Hasan");
        registrationPage.enterEmail("test_pass@example.com");
        registrationPage.enterTele("01700000000");
        registrationPage.enterPassword("Test@1234");
        registrationPage.enterConfirmPassword("WrongPass@999");
        registrationPage.checkPolicy();
        registrationPage.clickContinue();

        boolean errorVisible = page.isVisible("text=Password confirmation does not match password!");
        Assert.assertTrue(errorVisible, "Password mismatch error should be visible!");
    }

    @Test
    @Story("Successful Registration")
    @Description("Providing all valid details should successfully create a new user account")
    public void testSuccessfulRegistration() {
        String uniqueEmail = "testuser_" + System.currentTimeMillis() + "@example.com";

        registrationPage.enterFirstName("Rahim");
        registrationPage.enterLastName("Hasan");
        registrationPage.enterEmail(uniqueEmail);
        registrationPage.enterTele("01700000000");
        registrationPage.enterPassword("Test@1234");
        registrationPage.enterConfirmPassword("Test@1234");
        registrationPage.checkPolicy();
        registrationPage.clickContinue();

        boolean successVisible = page.isVisible("text=Your Account Has Been Created!");
        Assert.assertTrue(successVisible, "Success message should be visible after successful registration!");
    }
}