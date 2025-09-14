package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportManager {
    public static ExtentReports extent;
    private static ExtentTest test;
    private static String reportPath;

    // Initialize report before suite
    public static void initializeReport() {
        try {
            // Create reports folder in project directory
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportsDir = System.getProperty("user.dir") + File.separator + "reports";
            new File(reportsDir).mkdirs(); // ensure folder exists

            reportPath = reportsDir + File.separator + "ExtentReport_" + timeStamp + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("Telecom API Test Report");
            spark.config().setDocumentTitle("API Automation Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Project", "Telecom API Testing");
            extent.setSystemInfo("Tester", "Vyankatesh");
            extent.setSystemInfo("Tool", "RestAssured + TestNG");

            System.out.println("📊 Extent Report will be saved at: " + reportPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void createTest(String testName) {
        test = extent.createTest(testName);
    }

    public static void logInfo(String message) {
        if (test != null) test.info(message);
    }

    public static void logPass(String message) {
        if (test != null) test.pass(message);
    }

    public static void logFail(String message) {
        if (test != null) test.fail(message);
    }

    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            System.out.println("📁 Final report generated at: " + reportPath);
        }
    }
}
