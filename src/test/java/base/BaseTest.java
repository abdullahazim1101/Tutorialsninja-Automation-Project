package base;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.ConfigReader;
import utils.WaitUtils;

public class BaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    protected String getInitialUrl() {
        return ConfigReader.getProperty("base.url");
    }

    @BeforeMethod
    public void setUp() {

        // Playwright start
        playwright = Playwright.create();

        // Chrome browser open
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(500)
        );

        // New session + new tab
        context = browser.newContext();
        page = context.newPage();

        // Browser maximize (full screen)
        page.setViewportSize(1920, 1080);

        // Navigate to the initial URL provided by the test class.
        String initialUrl = getInitialUrl();
        if (initialUrl != null && !initialUrl.isBlank()) {
            page.navigate(initialUrl);
            WaitUtils.waitForPageLoad(page);
        }
    }

    @AfterMethod
    public void tearDown() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}