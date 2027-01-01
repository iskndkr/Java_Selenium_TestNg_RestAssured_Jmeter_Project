package com.iskender.tests;

import com.iskender.utils.ConfigurationReader;
import io.restassured.RestAssured;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.*;

/**
 * Base class for API test automation
 * Contains common setup/teardown methods and utilities for API testing
 */
public class ApiTestBase extends TestBase {

    private static final Logger logger = LogManager.getLogger(ApiTestBase.class);

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        RestAssured.baseURI = ConfigurationReader.getApiBaseUrl();
        logger.info("API Base URI set to: " + RestAssured.baseURI);
        logInfo("API test class started: " + this.getClass().getSimpleName());
    }

    @AfterClass(alwaysRun = true)
    public void tearDownApi() {
        logger.info("API test class completed: " + this.getClass().getSimpleName());
        logInfo("API test class completed");
    }

    // API-specific utility methods
    protected void logApiStep(String step) {
        logger.info("API STEP: " + step);
        logInfo("API STEP: " + step);
    }

    protected void logApiInfo(String message) {
        logger.info("API: " + message);
        logInfo("API: " + message);
    }
}
