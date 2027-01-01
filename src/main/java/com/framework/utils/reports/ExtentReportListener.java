package com.framework.utils.reports;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.framework.base.BaseTest;
import com.framework.driver.DriverManager;

public class ExtentReportListener implements ITestListener, ISuiteListener {

    private static final Logger logger = LogManager.getLogger("TEST-LIFECYCLE");
    private static final DateTimeFormatter REPORT_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss.SSS", Locale.ROOT)
                    .withZone(ZoneId.of("America/New_York"));

    private final ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private ExtentReports extent;

    private ExtentTest getTest() {
        return test.get();
    }

    @Override
    public void onStart(ISuite suite) {
        File reportDirectory = new File("./reports");
        if (!reportDirectory.exists() && !reportDirectory.mkdirs()) {
            throw new IllegalStateException(
                    "Could not create report directory: " + reportDirectory.getAbsolutePath());
        }

        String suiteName = suite.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        String timestamp = REPORT_TIMESTAMP.format(Instant.now());
        ExtentSparkReporter spark = new ExtentSparkReporter(
                "./reports/Test-Report-" + suiteName + "-" + timestamp + ".html");

        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Automation Report - " + suite.getName());
        spark.config().setTimeStampFormat("MMM dd, yyyy hh:mm:ss a z");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Suite", suite.getName());
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo(
                "QA Engineer",
                System.getProperty("qa.name", System.getProperty("user.name")));
    }

    @Override
    public void onTestStart(ITestResult result) {

        result.setAttribute("startTime",
                System.currentTimeMillis());

        String name = result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName();

        if (extent == null) {
            throw new IllegalStateException("Extent report was not initialized for the suite.");
        }
        ExtentTest et = extent.createTest(name);
        et.assignCategory(result.getMethod().getGroups());

        test.set(et);

        String browser = DriverManager.getBrowserName();
        String version = DriverManager.getBrowserVersion();

        et.assignDevice(browser + " " + version);
        et.info("<b>" + browser + " " + version + "</b>"
                + getBadges());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        try {
            logResult(result, Status.PASS, null);
        } finally {
            test.remove();
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            logResult(result, Status.FAIL, result.getThrowable());

            String path = BaseTest.captureScreen(result.getMethod().getMethodName());
            if (getTest() != null && path != null && !path.isBlank()) {
                getTest().fail("Screenshot",
                        MediaEntityBuilder.createScreenCaptureFromPath(path).build());
            } else {
                logger.warn("Skipping screenshot attachment because no screenshot path was produced");
            }
        } catch (Exception e) {
            logger.error("Could not add failure details to the Extent report", e);
        } finally {
            test.remove();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        try {
            logResult(result, Status.SKIP, result.getThrowable());
        } finally {
            test.remove();
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
        }
        test.remove();
    }

    private void logResult(
            ITestResult result,
            Status status,
            Throwable error) {

        Object startTime = result.getAttribute("startTime");
        long duration = startTime instanceof Number
                ? System.currentTimeMillis() - ((Number) startTime).longValue()
                : 0L;

        if (getTest() == null) {
            logger.warn("No Extent test exists for {}", result.getMethod().getMethodName());
            return;
        }

        getTest().log(
                status,
                result.getMethod().getMethodName()
                        + " " + status.toString().toLowerCase()
                        + " (" + duration / 1000.0 + " sec)");

        if (error != null) {
            getTest().log(status, error);
        }
    }

    private String getBadges() {

        StringBuilder sb = new StringBuilder();

        if (DriverManager.isHeadless()) {
            sb.append(
                    "<span style='background:#2c3e50;"
                            + "color:white;padding:3px 8px;"
                            + "border-radius:10px;"
                            + "margin-left:8px;'>HEADLESS</span>");
        }

        if (DriverManager.isIncognito()) {
            sb.append(
                    "<span style='background:#8e44ad;"
                            + "color:white;padding:3px 8px;"
                            + "border-radius:10px;"
                            + "margin-left:5px;'>INCOGNITO</span>");
        }
        return sb.toString();
    }
}
