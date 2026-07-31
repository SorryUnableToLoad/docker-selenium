package org.example;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

public class ChromeTest2 {

    @Test
    public void test() {
        WebDriver driver = DriverFactory.createDriver();
        driver.get("https://www.gmail.com");
        System.out.println(driver.getTitle());
        driver.quit();
    }
}
