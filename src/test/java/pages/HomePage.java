package pages;

import base.BasePage;
import com.microsoft.playwright.Page;
import utils.LocatorReader;

public class HomePage extends BasePage {

    // Selectors loaded from locators.properties
    private final String myAccountBtn = LocatorReader.get("home.myAccountBtn");
    private final String qafoxText = LocatorReader.get("home.qafoxText");

    public HomePage(Page page) {
        super(page);
    }

    public String getTitle() {
        return page.title();
    }

    public boolean isQafoxTextVisible() {
        return page.isVisible(qafoxText);
    }

    public boolean isMyAccountVisible() {
        return page.isVisible(myAccountBtn);
    }
}