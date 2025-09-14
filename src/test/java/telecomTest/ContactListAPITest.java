package telecomTest;

import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import utils.ReportManager;
import utils.TestDataGenerator;
import utils.TokenManager;

public class ContactListAPITest {

    private static String dynamicEmail;
    private static String contactId;

    @BeforeSuite
    public void setupSuite() {
        ReportManager.initializeReport();
    }

    @BeforeMethod
    public void setupTest(ITestResult result) {
        ReportManager.createTest(result.getMethod().getMethodName());
        ReportManager.logInfo("===== Starting test: " + result.getMethod().getMethodName() + " =====");
    }

    @AfterMethod
    public void tearDownTest(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            ReportManager.logFail("❌ TEST FAILED: " + result.getThrowable().getMessage());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            ReportManager.logPass("✅ TEST PASSED");
        } else {
            ReportManager.logInfo("⚠️ TEST SKIPPED");
        }
    }

    @AfterSuite
    public void tearDownSuite() {
        ReportManager.flushReport();
        System.out.println("📊 Extent Report generated successfully!");
    }

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
        System.out.println("=== API Testing Started at " + TestDataGenerator.getCurrentTimestamp() + " ===");

        dynamicEmail = TestDataGenerator.generateUniqueEmail();
        ReportManager.logInfo("Generated unique email: " + dynamicEmail);

        TokenManager.clearToken();
    }

    @Test(priority = 1)
    public void testAddUser() {
        ReportManager.logInfo("Test Case 1: Add New User");

        String requestBody = String.format("""
            {
                "firstName": "Test",
                "lastName": "User", 
                "email": "%s",
                "password": "myPassword"
            }
            """, dynamicEmail);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .post("/users")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 201, "Status code should be 201 Created");
        ReportManager.logPass("Status code validated: 201 Created");

        String token = response.path("token");
        Assert.assertNotNull(token, "Token should not be null");

        TokenManager.setToken(token);
        ReportManager.logPass("User created successfully, token saved.");
    }

    @Test(priority = 2)
    public void testGetUserProfile() {
        ReportManager.logInfo("Test Case 2: Get User Profile");

        String token = TokenManager.getToken();

        Response response = given()
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/users/me")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200, "Status code should be 200 OK");
        ReportManager.logPass("User profile retrieved successfully.");

        Assert.assertEquals(response.path("email"), dynamicEmail, "Email should match");
        ReportManager.logInfo("Validated email: " + dynamicEmail);
    }

    @Test(priority = 3)
    public void testUpdateUser() {
        ReportManager.logInfo("Test Case 3: Update User");

        String token = TokenManager.getToken();
        String updatedEmail = "updated." + dynamicEmail;

        String requestBody = String.format("""
            {
                "firstName": "Vyankatesh",
                "lastName": "Panchal", 
                "email": "%s",
                "password": "myNewPassword"
            }
            """, updatedEmail);

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .patch("/users/me")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("User updated successfully.");

        Assert.assertEquals(response.path("firstName"), "Vyankatesh");
        Assert.assertEquals(response.path("lastName"), "Panchal");
        Assert.assertEquals(response.path("email"), updatedEmail);
        ReportManager.logInfo("Updated user validated.");
    }

    @Test(priority = 4)
    public void testLoginUser() {
        ReportManager.logInfo("Test Case 4: Login User");

        String requestBody = String.format("""
            {
                "email": "%s",
                "password": "myNewPassword"
            }
            """, "updated." + dynamicEmail);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .post("/users/login")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("Login successful with status 200.");

        String newToken = response.path("token");
        TokenManager.setToken(newToken);
        ReportManager.logInfo("Token refreshed after login.");
    }

    @Test(priority = 5)
    public void testAddContact() {
        ReportManager.logInfo("Test Case 5: Add Contact");

        String token = TokenManager.getToken();

        String requestBody = """
            {
                "firstName": "John",
                "lastName": "cena",
                "birthdate": "1970-01-01",
                "email": "jdoe@fake.com",
                "phone": "8005555555",
                "street1": "1 Main St.",
                "street2": "Apartment A",
                "city": "Anytown",
                "stateProvince": "KS",
                "postalCode": "12345",
                "country": "USA"
            }
            """;

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .post("/contacts")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 201);
        ReportManager.logPass("Contact created successfully with status 201.");

        contactId = response.path("_id");
        ReportManager.logInfo("Contact ID saved: " + contactId);
    }

    @Test(priority = 6)
    public void testGetContactList() {
        ReportManager.logInfo("Test Case 6: Get Contact List");

        String token = TokenManager.getToken();

        Response response = given()
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/contacts")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("Contact list fetched successfully.");

        int size = response.jsonPath().getList("$").size();
        ReportManager.logInfo("Total contacts retrieved: " + size);
    }

    @Test(priority = 7)
    public void testGetContact() {
        ReportManager.logInfo("Test Case 7: Get Contact by ID");

        String token = TokenManager.getToken();

        Response response = given()
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/contacts/" + contactId)
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("Specific contact fetched successfully.");

        Assert.assertEquals(response.path("_id"), contactId);
        ReportManager.logInfo("Validated contact ID: " + contactId);
    }

    @Test(priority = 8)
    public void testUpdateContactPut() {
        ReportManager.logInfo("Test Case 8: Update Contact (PUT)");

        String token = TokenManager.getToken();

        String requestBody = """
            {
                "firstName": "Amy",
                "lastName": "Miller",
                "birthdate": "1992-02-02",
                "email": "amiller@fake.com",
                "phone": "8005554242",
                "street1": "13 School St.",
                "street2": "Apt. 5",
                "city": "Washington",
                "stateProvince": "QC",
                "postalCode": "A1A1A1",
                "country": "Canada"
            }
            """;

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .put("/contacts/" + contactId)
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("Contact updated with PUT successfully.");
    }

    @Test(priority = 9)
    public void testUpdateContactPatch() {
        ReportManager.logInfo("Test Case 9: Update Contact (PATCH)");

        String token = TokenManager.getToken();

        String requestBody = """
            {
                "firstName": "Anna"
            }
            """;

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .patch("/contacts/" + contactId)
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("Contact partially updated using PATCH.");
    }

    @Test(priority = 10)
    public void testLogoutUser() {
        ReportManager.logInfo("Test Case 10: Logout User");

        String token = TokenManager.getToken();

        Response response = given()
                .header("Authorization", "Bearer " + token)
            .when()
                .post("/users/logout")
            .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.getStatusCode(), 200);
        ReportManager.logPass("User logged out successfully. ");
    }
}
