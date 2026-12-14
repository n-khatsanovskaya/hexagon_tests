package com.hexagon.ui.tests;

import com.hexagon.common.Config;
import com.hexagon.ui.driver.BrowserFactory;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import io.qameta.allure.Epic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Base class for UI tests.
 * <p>
 * One browser is started per test class. Every test method gets a brand-new {@link BrowserContext},
 * so it starts with empty local storage, session storage, cookies and cache. This matters for this app:
 * it saves user settings (e.g. the unit system) in local storage, and a saved value overrides the URL.
 * <p>
 * When a test fails, a screenshot and a Playwright trace are saved to {@code target/playwright/} and attached
 * to the test in the Allure report. Open a trace by dropping the zip file on https://trace.playwright.dev.
 * They are taken in {@link #run} (still inside the test), so Allure shows them on the test, not in its tear-down.
 * <p>
 * Configuration methods use {@code alwaysRun = true} so they also run when tests are filtered by group.
 */
@Epic("UI")
public abstract class UiTestBase implements IHookable {

    private static final Logger LOG = LoggerFactory.getLogger(UiTestBase.class);
    private static final Path ARTIFACTS_DIR = Paths.get("target", "playwright");
    private static final int VIEWPORT_WIDTH = 1280;
    private static final int VIEWPORT_HEIGHT = 800;

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private boolean traceSaved;

    /** A page in a fresh, isolated browser context; new for every test method. */
    protected Page page;

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        playwright = Playwright.create();
        browser = BrowserFactory.launch(playwright);
        LOG.info("Started {} {} (headless={})", Config.browser(), browser.version(), Config.headless());
    }

    @BeforeMethod(alwaysRun = true)
    public void openCleanContext() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(VIEWPORT_WIDTH, VIEWPORT_HEIGHT));
        context.setDefaultTimeout(Config.timeoutMs());
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(false));
        page = context.newPage();
    }

    /** Runs the test method; if it failed, saves and attaches a screenshot and the trace. */
    @Override
    public void run(IHookCallBack callBack, ITestResult result) {
        callBack.runTestMethod(result);
        if (result.getThrowable() != null && context != null) {
            saveFailureArtifacts(result);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeContext() {
        if (context == null) {
            return;
        }
        try {
            if (!traceSaved) {
                context.tracing().stop();
            }
        } finally {
            context.close();
            context = null;
            page = null;
            traceSaved = false;
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    private void saveFailureArtifacts(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName()
                + "-" + System.currentTimeMillis();
        Path screenshot = ARTIFACTS_DIR.resolve(name + ".png");
        Path trace = ARTIFACTS_DIR.resolve(name + "-trace.zip");
        try {
            byte[] png = page.screenshot(new Page.ScreenshotOptions().setPath(screenshot).setFullPage(true));
            Allure.attachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png),
                    AttachmentOptions.withFileExtension(".png"));
        } catch (RuntimeException e) {
            LOG.warn("Could not take a failure screenshot: {}", e.getMessage());
        }
        context.tracing().stop(new Tracing.StopOptions().setPath(trace));
        traceSaved = true;
        try (InputStream zip = Files.newInputStream(trace)) {
            Allure.attachment("Playwright trace (open on trace.playwright.dev)", "application/zip", zip,
                    AttachmentOptions.withFileExtension(".zip"));
        } catch (IOException e) {
            LOG.warn("Could not attach the trace: {}", e.getMessage());
        }
        LOG.error("Test failed. Screenshot: {}  Trace: {}", screenshot.toAbsolutePath(), trace.toAbsolutePath());
    }
}
