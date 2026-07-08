package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import pages.HomePage;
import utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("User Account Management")
@Feature("Home Page")
public class HomePageTest extends BaseTest {

    @Test
    @Story("Page Content Verification")
    @Description("After loading the home page, the Qafox.com text should be visible")
    public void verifyQafoxTextExists() {
        HomePage homePage = new HomePage(page);
        WaitUtils.waitForPageLoad(page);
        Assert.assertTrue(homePage.isQafoxTextVisible(), "Qafox.com text is not visible!");
    }

    @Test
    @Story("Navigation Bar Verification")
    @Description("After loading the home page, the My Account button should be visible in the navigation bar")
    public void verifyMyAccountButtonExists() {
        HomePage homePage = new HomePage(page);
        WaitUtils.waitForPageLoad(page);
        Assert.assertTrue(homePage.isMyAccountVisible(), "My Account button is not visible!");
    }
}