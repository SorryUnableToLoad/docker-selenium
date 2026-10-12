package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class DataDrivenTest {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][]{
                {"admin", "pass123"},
                {"qa", "qa123"},
                {"tester", "test@123"}
        };
    }

    @Test(dataProvider = "loginData", groups = "data")
    public void loginWithMultipleUsers(String username, String password) {
        Assert.assertFalse(username.isBlank(), "Username should not be blank");
        Assert.assertFalse(password.isBlank(), "Password should not be blank");
    }
}