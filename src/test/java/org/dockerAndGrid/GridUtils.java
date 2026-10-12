package org.dockerAndGrid;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Utility class to wait for Selenium Grid readiness before running tests.
 * Polls the Grid /status endpoint until it returns "ready": true.
 */
public class GridUtils {

    /**
     * Wait for Selenium Grid to be ready by polling its /status endpoint.
     *
     * @param gridUrl      Base URL of the Selenium Grid (e.g., http://localhost:4444)
     * @param timeoutSeconds Maximum time to wait in seconds
     * @throws IllegalStateException if Grid does not become ready within the timeout
     */
    public static void waitForGridReady(String gridUrl, int timeoutSeconds) {
        String statusUrl = gridUrl.endsWith("/") ? gridUrl + "status" : gridUrl + "/status";
        long end = System.currentTimeMillis() + timeoutSeconds * 1000L;
        
        System.out.println("Waiting for Selenium Grid to be ready at: " + statusUrl);
        
        while (System.currentTimeMillis() < end) {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(statusUrl).openConnection();
                con.setConnectTimeout(3000);
                con.setReadTimeout(3000);
                con.setRequestMethod("GET");
                
                int code = con.getResponseCode();
                if (code == 200) {
                    String body = new String(con.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    if (body.matches("(?s).*\\\"ready\\\"\\s*:\\s*true.*")) {
                        System.out.println("Selenium Grid is ready!");
                        con.disconnect();
                        return;
                    }
                }
                con.disconnect();
            } catch (Exception ignored) {
                // Connection failed, retry
            }
            
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        throw new IllegalStateException("Selenium Grid not ready at " + gridUrl + " after " + timeoutSeconds + " seconds");
    }
}
