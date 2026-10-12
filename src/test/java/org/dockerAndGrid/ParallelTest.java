package org.dockerAndGrid;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ParallelTest {

    @Test(invocationCount = 3, threadPoolSize = 3, groups = "parallel")
    public void parallelExecutionDemo() {
        System.out.println("Running in thread: " + Thread.currentThread().getName());
        Assert.assertTrue(true);
    }
}