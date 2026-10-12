package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.Test;

public class RegressionTest {

    @Test(groups = "regression")
    public void searchShouldReturnResults() {
        String result = "apple";
        Assert.assertTrue(result.contains("app"), "Search result should contain app");
    }

    @Test(groups = "regression")
    public void cartTotalShouldBePositive() {
        double total = 99.99;
        Assert.assertTrue(total > 0, "Cart total should be positive");
    }
}