package pages;

import base.BasePage;
import com.microsoft.playwright.Page;
import utils.LocatorReader;

public class RegistrationPage extends BasePage {

    // Selectors loaded from locators.properties
    private final String myAccountBtn = LocatorReader.get("registration.myAccountBtn");
    private final String registerLink = LocatorReader.get("registration.registerLink");
    private final String firstName = LocatorReader.get("registration.firstName");
    private final String lastName = LocatorReader.get("registration.lastName");
    private final String email = LocatorReader.get("registration.email");
    private final String password = LocatorReader.get("registration.password");
    private final String policyCheckbox = LocatorReader.get("registration.policyCheckbox");
    private final String finalContinueBtn = LocatorReader.get("registration.finalContinueBtn");
    private final String telephone = LocatorReader.get("registration.telephone");
    private final String confirmPassword = LocatorReader.get("registration.confirmPassword");
    private final String continueBtn = LocatorReader.get("registration.continueBtn");

    public RegistrationPage(Page page) {
        super(page);
    }

    public void clickMyAccount() {
        click(myAccountBtn);
    }

    public void clickRegister() {
        click(registerLink);
    }

    public void enterFirstName(String fName) {
        fill(firstName, fName);
    }

    public void enterLastName(String lName) {
        fill(lastName, lName);
    }

    public void enterEmail(String emailText) {
        fill(email, emailText);
    }

    public void enterTele(String teleph) {
        fill(telephone, teleph);
    }

    public void enterPassword(String pass) {
        fill(password, pass);
    }

    public void enterConfirmPassword(String confirmPas) {
        fill(confirmPassword, confirmPas);
    }

    public void checkPolicy() {
        click(policyCheckbox);
    }

    public void clickContinue() {
        click(continueBtn);
    }

    public void clickFinalContinue() {
        click(finalContinueBtn);
    }
}