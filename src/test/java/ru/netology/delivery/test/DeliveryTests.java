package ru.netology.delivery.test;

import com.google.gson.Gson;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.delivery.data.DataGenerator;
import ru.netology.delivery.page.DeliveryForm;
import ru.netology.delivery.page.MainPageObject;

import java.util.HashMap;
import java.util.Map;

class DeliveryTests {

    MainPageObject mainPageObject;
    DeliveryForm deliveryForm;
    Page page;


    @BeforeEach
    public void setup() {

        mainPageObject = new MainPageObject();
        page = mainPageObject.setUP();
        deliveryForm = new DeliveryForm(page);
    }

    @AfterEach
    public void tearDown() {

        mainPageObject.tearDown();
    }

    @Test
    @DisplayName("1 case: check Log In With Valid Data")
    void checkLogAndPasswordFromFileENV() {
        Dotenv dotenv = Dotenv.load();
        String login = dotenv.get("USER_LOGIN");
        String password = dotenv.get("USER_PASSWORD");

        deliveryForm.loginWithUser(login, password);
        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
    }

    @Test
    @DisplayName("2 case: check Log In With Valid Data")
    void checkLogInWithValidData() {
        var registeredUser = mainPageObject.createUserViaApi("active");
        deliveryForm.loginWithUser(registeredUser.getLogin(), registeredUser.getPassword());
        deliveryForm.validationText("h2:has-text('Личный кабинет')", "Личный кабинет");
    }

    @Test
    @DisplayName("3 case: check With Empty Login Field")
    void checkWithEmptyLoginField() {
        var registeredUser = mainPageObject.createUserViaApi("active");
        deliveryForm.loginWithUser("", registeredUser.getPassword());
        deliveryForm.validationText(".input__sub:has-text('Поле обязательно для заполнения')", "Поле обязательно для заполнения");
    }

    @Test
    @DisplayName("4 case: check With Empty Password Field")
    void checkWithEmptyPasswordField() {
        var registeredUser = mainPageObject.createUserViaApi("active");
        deliveryForm.loginWithUser(registeredUser.getLogin(), "");
        deliveryForm.validationText(".input__sub:has-text('Поле обязательно для заполнения')", "Поле обязательно для заполнения");
    }

    @Test
    @DisplayName("5 case: check Valid Log And Invalid Password")
    void checkValidLogAndInvalidPassword() {
        var registeredUser = mainPageObject.createUserViaApi("active");
        deliveryForm.loginWithUser(registeredUser.getLogin(), "12345");
        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
    }

    @Test
    @DisplayName("6 case: check Valid Password And Invalid login")
    void checkValidPasswordAndInvalidlogin() {
        var registeredUser = mainPageObject.createUserViaApi("active");
        deliveryForm.loginWithUser("loginTest", registeredUser.getPassword());
        deliveryForm.validationText("[data-test-id=error-notification]", "Неверно указан логин или пароль");
    }

    @Test
    @DisplayName("7 case: check With Blocked Account")
    void checkWithBlockedAccount() {
        var registeredUser = mainPageObject.createUserViaApi("blocked");
        deliveryForm.loginWithUser(registeredUser.getLogin(), registeredUser.getPassword());
        deliveryForm.validationText("[data-test-id=error-notification]", "Пользователь заблокирован");
    }

    // Попытка достучаться до апи get-запросов через проверку статуса 200
    @Test
    @DisplayName("check get-request")
    void checkGetRequest() {
        Playwright playwright = mainPageObject.getPlaywright();

        APIRequestContext request = playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL("http://localhost:9999")
        );

        APIResponse response = request.get("/api/system/users");
        System.out.println("Status: " + response.status());

        request.dispose();
    }

    // Попытка отправить post-запрос для проверки работоспособности метода
    @Test
    @DisplayName("Api test post")
    void apiTestPost() {
        Playwright playwright = mainPageObject.getPlaywright();

        APIRequestContext request = playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL("http://localhost:9999")
        );

        // Создаем объект для тела запроса
        Map<String, String> requestData = new HashMap<>();
        requestData.put("login", "vasya");
        requestData.put("password", "password");
        requestData.put("status", "active");

        // Конвертируем в JSON с помощью Gson
        Gson gson = new Gson();
        String requestBody = gson.toJson(requestData);

        APIResponse response = request.post("/api/system/users",
                RequestOptions.create()
                        .setHeader("Content-Type", "application/json")
                        .setHeader("Accept", "application/json")
                        .setData(requestBody)
        );

        System.out.println("Status: " + response.status());
        System.out.println("Response: " + response.text());

        request.dispose();
    }

    @Test
    @DisplayName("Playwright Test in Page Object")
    void shouldSuccessfulPlanAndReplanMeetingInPageObject() {
        DataGenerator.UserInfo validUser = DataGenerator.Registration.generateUser("ru");
        var daysToAddForFirstMeeting = 4;
        var firstMeetingDate = DataGenerator.generateDate(daysToAddForFirstMeeting);
        var daysToAddForSecondMeeting = 7;
        var secondMeetingDate = DataGenerator.generateDate(daysToAddForSecondMeeting);

        deliveryForm.fillingAndSendingForm(validUser, firstMeetingDate);
        // Проверка первого уведомления
        deliveryForm.checkSuccessNotification("Встреча успешно запланирована");

        deliveryForm.clearDataField();
        deliveryForm.setDate(secondMeetingDate);
        deliveryForm.submitForm();

        // Проверка второго уведомления
        deliveryForm.checkReplanNotification("У вас уже запланирована встреча");

        deliveryForm.clickReplanButton();

        // Проверка третьего уведомления
        deliveryForm.checkSuccessNotification("Встреча успешно запланирована");

    }
}