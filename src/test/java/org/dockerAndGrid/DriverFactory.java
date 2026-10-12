package org.dockerAndGrid;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;

public class DriverFactory {

    public static WebDriver createDriver() {
        String gridUrl = System.getProperty("grid.url", "").trim();

        if (gridUrl == null || gridUrl.isEmpty()) {
            ChromeOptions options = new ChromeOptions();
            return new ChromeDriver(options);
        }

        GridUtils.waitForGridReady(gridUrl, 60);
        ChromeOptions options = new ChromeOptions();
        try {
            URL url = new URL(gridUrl.endsWith("/") ? gridUrl + "wd/hub" : gridUrl + "/wd/hub");
            return new RemoteWebDriver(url, options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to create Selenium Grid driver", e);
        }
    }

    public static void quitDriver(WebDriver driver) {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
                // Best-effort cleanup for all driver types
            }
        }
    }
}
