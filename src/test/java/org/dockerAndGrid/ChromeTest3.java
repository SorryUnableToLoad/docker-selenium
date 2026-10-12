package org.dockerAndGrid;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

public class ChromeTest3 {

    @Test
    public void test() throws InterruptedException {
        WebDriver driver = null;
        try {
            driver = DriverFactory.createDriver();
            driver.get("https://www.google.com");
            Thread.sleep(3000);
            System.out.println(driver.getTitle());
        } finally {
            DriverFactory.quitDriver(driver);
        }
    }
}
