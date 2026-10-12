package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SmokeTest {

    @BeforeClass(alwaysRun = true)
    public void setup() {
        System.out.println("Smoke setup");
    }

    @Test(groups = "smoke")
    public void loginShouldSucceed() {
        String username = "admin";
        Assert.assertEquals(username, "admin", "Username should be admin");
    }

    @Test(groups = "smoke")
    public void homePageShouldLoad() {
        String pageTitle = "Dashboard";
        Assert.assertTrue(pageTitle.contains("Dash"), "Title should contain Dash");
    }
}