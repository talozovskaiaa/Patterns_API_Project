package ru.netology.delivery.test;

import com.microsoft.playwright.Page;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import ru.netology.delivery.data.DataGenerator;
import ru.netology.delivery.page.DeliveryForm;
import ru.netology.delivery.page.MainPageObject;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class DeliveryTests {

    private static MainPageObject mainPage;
    private DataGenerator.Registration.ApiUser user;

    DeliveryForm deliveryForm;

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
    }

    @AfterEach
    public void tearDown() {
        mainPage.tearDown();

    }

    @Test
    @ResourceLock("browser")
    @DisplayName("1 case: check Log In With Valid Data")
    void checkLogAndPasswordFromFileENV() {
        Dotenv dotenv = Dotenv.load();
        String login = dotenv.get("USER_LOGIN");
        String password = dotenv.get("USER_PASSWORD");

        deliveryForm.loginWithUser(login, password);
        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
    }

    @Test
    @ResourceLock("browser")
    @DisplayName("2 case: check Log In With Valid Data")
    void checkLogInWithValidData() {
        var registeredUser = mainPage.createUserViaApi("active");
        deliveryForm.loginWithUser(registeredUser.getLogin(), registeredUser.getPassword());
        deliveryForm.validationText("h2:has-text('Личный кабинет')", "Личный кабинет");
    }

//    @Test
//    @DisplayName("3 case: check With Empty Login Field")
//    void checkWithEmptyLoginField() {
//        var registeredUser = mainPage.createUserViaApi("active");
//        deliveryForm.loginWithUser("", registeredUser.getPassword());
//        deliveryForm.validationText(".input__sub:has-text('Поле обязательно для заполнения')", "Поле обязательно для заполнения");
//    }
//
//    @Test
//    @DisplayName("4 case: check With Empty Password Field")
//    void checkWithEmptyPasswordField() {
//        var registeredUser = mainPage.createUserViaApi("active");
//        deliveryForm.loginWithUser(registeredUser.getLogin(), "");
//        deliveryForm.validationText(".input__sub:has-text('Поле обязательно для заполнения')", "Поле обязательно для заполнения");
//    }

//    @Test
//    @DisplayName("5 case: check Valid Log And Invalid Password")
//    void checkValidLogAndInvalidPassword() {
//        var registeredUser = mainPage.createUserViaApi("active");
//        deliveryForm.loginWithUser(registeredUser.getLogin(), "12345");
//        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
//    }
//
//    @Test
//    @DisplayName("6 case: check Valid Password And Invalid login")
//    void checkValidPasswordAndInvalidlogin() {
//        var registeredUser = mainPage.createUserViaApi("active");
//        deliveryForm.loginWithUser("loginTest", registeredUser.getPassword());
//        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
//    }
//
//    @Test
//    @DisplayName("7 case: check With Blocked Account")
//    void checkWithBlockedAccount() {
//        var registeredUser = mainPage.createUserViaApi("blocked");
//        deliveryForm.loginWithUser(registeredUser.getLogin(), registeredUser.getPassword());
//        deliveryForm.validationText("[data-test-id=error-notification]", "Пользователь заблокирован");
//    }

//    // Попытка достучаться до апи get-запросов перед написанием основных тестов
//    @Test
//    @DisplayName("check get-request")
//    void checkGetRequest() {
//        Playwright playwright = mainPage.getPlaywright();
//
//        APIRequestContext request = playwright.request().newContext(
//                new APIRequest.NewContextOptions().setBaseURL("http://localhost:9999")
//        );
//
//        APIResponse response = request.get("/api/system/users");
//        System.out.println("Status: " + response.status());
//        Assertions.assertEquals(404, response.status(), "Статус ответа должен быть 404");
//
//        request.dispose();
//    }

//    // Попытка отправить post-запрос для проверки работоспособности метода
//    @Test
//    @DisplayName("Api test post")
//    void apiTestPost() {
//        Playwright playwright = mainPage.getPlaywright();
//
//        APIRequestContext request = playwright.request().newContext(
//                new APIRequest.NewContextOptions().setBaseURL("http://localhost:9999")
//        );
//
//        // Создаем объект для тела запроса
//        Map<String, String> requestData = new HashMap<>();
//        requestData.put("login", "vasya");
//        requestData.put("password", "password");
//        requestData.put("status", "active");
//
//        // Конвертируем в JSON с помощью Gson
//        Gson gson = new Gson();
//        String requestBody = gson.toJson(requestData);
//
//        APIResponse response = request.post("/api/system/users",
//                RequestOptions.create()
//                        .setHeader("Content-Type", "application/json")
//                        .setHeader("Accept", "application/json")
//                        .setData(requestBody)
//        );
//
//        System.out.println("Status: " + response.status());
//
//        Assertions.assertEquals(200, response.status(), "Статус должен быть 200");
//
//        request.dispose();
//    }

//    @Test
//    @DisplayName("Playwright Test in Page Object")
//    void shouldSuccessfulPlanAndReplanMeetingInPageObject() {
//        DataGenerator.UserInfo validUser = DataGenerator.Registration.generateUser("ru");
//        var daysToAddForFirstMeeting = 4;
//        var firstMeetingDate = DataGenerator.generateDate(daysToAddForFirstMeeting);
//        var daysToAddForSecondMeeting = 7;
//        var secondMeetingDate = DataGenerator.generateDate(daysToAddForSecondMeeting);
//
//        deliveryForm.fillingAndSendingForm(validUser, firstMeetingDate);
//        // Проверка первого уведомления
//        deliveryForm.checkSuccessNotification("Встреча успешно запланирована");
//
//        deliveryForm.clearDataField();
//        deliveryForm.setDate(secondMeetingDate);
//        deliveryForm.submitForm();
//
//        // Проверка второго уведомления
//        deliveryForm.checkReplanNotification("У вас уже запланирована встреча");
//
//        deliveryForm.clickReplanButton();
//
//        // Проверка третьего уведомления
//        deliveryForm.checkSuccessNotification("Встреча успешно запланирована");
//
//    }
}