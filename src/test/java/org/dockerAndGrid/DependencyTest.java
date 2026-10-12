package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.Test;

public class DependencyTest {

    @Test(groups = "dependency")
    public void login() {
        System.out.println("Login step");
        Assert.assertTrue(true);
    }

    @Test(dependsOnMethods = "login", groups = "dependency")
    public void openDashboard() {
        System.out.println("Open dashboard");
        Assert.assertTrue(true);
    }

    @Test(dependsOnMethods = "openDashboard", groups = "dependency")
    public void logout() {
        System.out.println("Logout step");
        Assert.assertTrue(true);
    }
}