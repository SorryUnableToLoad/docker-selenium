package org.example;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

import java.net.MalformedURLException;
import java.net.URL;

public class ChromeTest3 {

    @Test
    public void test() throws MalformedURLException, InterruptedException {
        String grid = System.getProperty("grid.url", "http://localhost:4444");
        GridUtils.waitForGridReady(grid, 60);
        
        ChromeOptions options = new ChromeOptions();
        URL url = new URL(grid.endsWith("/") ? grid + "wd/hub" : grid + "/wd/hub");

        WebDriver driver = new RemoteWebDriver(url, options);
        driver.get("https://www.google.com");
        Thread.sleep(3000);
        System.out.println(driver.getTitle());

        driver.quit();
    }
}
