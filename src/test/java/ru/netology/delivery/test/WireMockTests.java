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

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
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
}
