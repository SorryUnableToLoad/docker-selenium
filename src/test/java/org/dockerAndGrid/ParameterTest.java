package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

public class ParameterTest {

    @Test(groups = "parameter")
    @Parameters("browser")
    public void browserParameterTest(String browser) {
        Assert.assertNotNull(browser, "Browser parameter should not be null");
        System.out.println("Running for browser: " + browser);
    }
}