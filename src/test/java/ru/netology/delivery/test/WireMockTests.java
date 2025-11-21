package ru.netology.delivery.test;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import ru.netology.delivery.data.DataGenerator;
import ru.netology.delivery.page.DeliveryForm;
import ru.netology.delivery.page.MainPageObject;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.response.Response;

import java.io.File;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static io.restassured.RestAssured.given;

public class WireMockTests {

    private static MainPageObject mainPage;
    DeliveryForm deliveryForm;
    WireMockServer wireMockServer;
    private DataGenerator.Registration.ApiUser user;

    @BeforeAll
    static void setupAll() {
        mainPage = new MainPageObject();
    }

    @BeforeEach
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    public void setup() {

        Page page = mainPage.setUP();
        deliveryForm = new DeliveryForm(page);
        user = mainPage.createUserViaApi("active");
        assertThat(mainPage.getPage()).hasURL(mainPage.getBaseUrl());
        wireMockServer = new WireMockServer(8090);
        wireMockServer.start() ;
        setupStub() ;
    }

    public void setupStub() {
        wireMockServer.stubFor(get(urlEqualTo("/an/endpoint"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "text/plain")
                        .withStatus(200)
                        .withBodyFile("json/glossary.json")));

        wireMockServer.stubFor(post(urlEqualTo("/api/auth"))
                .withHeader("x-test-scenario", equalTo("500-error"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withStatus(500)
                        .withBody("{\"error\": \"Internal Server Error\", \"message\": \"Oops, 500 Internal Server Error\"}")));

        wireMockServer.stubFor(post(urlEqualTo("/api/auth"))
                .withRequestBody(containing("\"login\": \"thea.farrell\""))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withStatus(400)
                        .withBody("{\"error\": \"Bad Request\", \"message\": \"Invalid request\"}")));

        wireMockServer.stubFor(post(urlEqualTo("/api/auth"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withStatus(200)
                        .withBodyFile("json/this.json")));
    }

    @AfterEach
    public void teardown() {
        wireMockServer.stop() ;
    }

    @Test
    public void testStatusCodePositive() {
        given().
                when().
                get("http://localhost:8090/an/endpoint").
                then().
                assertThat().statusCode(200);
    }

    @Test
    public void testStatusCodeNegative() {
        given().
                when().
                get("http://localhost:8090/another/endpoint").
                then().
                assertThat().statusCode(404);
    }

    @Test
    public void testResponseContents() {
        Response response =  given().when().get("http://localhost:8090/an/endpoint");
        String title = response.jsonPath().get("glossary.title");
        System.out.println(title);
        Assertions.assertEquals("example glossary", title);
    }

    @Test
    @DisplayName("Test 1: 200 Response")
    public void testValidLogin() {
        File requestBodyFile = new File("src/test/resources/__files/json/this.json");

        Response response = given()
                .contentType("application/json")
                .body(requestBodyFile)
                .when()
                .post("http://localhost:8090/api/auth")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assertions.assertEquals(200, response.getStatusCode());
    }

    @Test
    @DisplayName("Test 2: 400 Bad Request")
    public void testRequest400() {
        Response response = given()
                .contentType("application/json")
                .body("\"login\": \"thea.farrell\"")
                .when()
                .post("http://localhost:8090/api/auth")
                .then()
                .statusCode(400)
                .extract()
                .response();

        Assertions.assertEquals(400, response.getStatusCode());
        String responseBody = response.getBody().asString();
        Assertions.assertTrue(responseBody.contains("Bad Request"));
    }

    @Test
    @DisplayName("Test 3: 500 Server Error")
    public void testResponse500() {
        File requestBodyFile = new File("src/test/resources/__files/json/this.json");

        Response response = given()
                .contentType("application/json")
                .header("x-test-scenario", "500-error")
                .body(requestBodyFile)
                .when()
                .post("http://localhost:8090/api/auth")
                .then()
                .statusCode(500)
                .extract()
                .response();

        Assertions.assertEquals(500, response.getStatusCode());
        String responseBody = response.getBody().asString();
        Assertions.assertTrue(responseBody.contains("Server Error"));
    }
}
