package ru.netology.delivery.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import ru.netology.delivery.data.DataGenerator;

public class DeliveryForm {

    private final Page page;

    private final Locator cityInputField;
    private final Locator dateInputField;
    private final Locator nameInputField;
    private final Locator phoneInputField;
    private final Locator agreementCheckbox;
    private final Locator submitButton;
    private final Locator notifications;
    private final Locator replanNotifications;
    private final Locator replanButton;
    private final Locator loginButton;
    private final Locator passwordButton;
    private final Locator buttonContinue;


    public DeliveryForm(Page page) {
        this.page = page;

        this.cityInputField = page.locator("[data-test-id=city] input");
        this.dateInputField = page.locator("[data-test-id=date] input");
        this.nameInputField = page.locator("[data-test-id=name] input");
        this.phoneInputField = page.locator("[data-test-id=phone] input");
        this.agreementCheckbox = page.locator("[data-test-id=agreement]");
        this.submitButton = page.locator("button:has-text('Запланировать')");
        this.notifications = page.locator("[data-test-id='success-notification'] .notification__content");
        this.replanNotifications = page.locator("[data-test-id='replan-notification'] .notification__content");
        this.replanButton = page.locator("[data-test-id='replan-notification'] button:has-text('Перепланировать')");
        this.loginButton = page.locator("[data-test-id=login] input");
        this.passwordButton = page.locator("[data-test-id=password] input");
        this.buttonContinue = page.locator("button:has-text('Продолжить')");


    }

    // Метод для авторизации
    public void loginWithUser(String login, String password) {
        loginButton.fill(login);
        passwordButton.fill(password);
        buttonContinue.click();
    }

    // Метод для проверки заголовка после авторизации
    public void validationText(String locator, String text) {
        Locator personalAccountHeader = page.locator(locator);
        personalAccountHeader.waitFor();

        String headerText = personalAccountHeader.textContent();
        Assertions.assertTrue(headerText.contains(text),
                "Фактический текст: " + headerText);
    }

    // Метод заполнения формы заявки
    public void fillingAndSendingForm(DataGenerator.UserInfo user, String meetingDate) {
        cityInputField.fill(user.getCity());
        clearDataField();
        dateInputField.fill(meetingDate);
        nameInputField.fill(user.getName());
        phoneInputField.fill(user.getPhone());
        agreementCheckbox.click();
        submitForm();
    }

    // Метод для удаления поля даты
    public void clearDataField() {
        dateInputField.fill("");
    }

    // Метод нажатия на кнопку "Продолжить"
    public void submitForm() {
        submitButton.click();
    }

    // Проверка успешного уведомления
    public void checkSuccessNotification(String expectedMessage) {
        notifications.waitFor();
        String actualText = notifications.innerText();
        Assertions.assertTrue(actualText.contains(expectedMessage));
    }

    // Заполнения поля Даты
    public void setDate(String data) {
        dateInputField.fill(data);
    }

    // Проверка уведомления при перепланировании
    public void checkReplanNotification(String expectedMessage) {
        replanNotifications.waitFor();
        String actualText = replanNotifications.innerText();
        Assertions.assertTrue(actualText.contains(expectedMessage));
    }

    // Нажатие на кнопку "Продолжить" в уведомлении на перепланирование
    public void clickReplanButton() {
        replanButton.click();
    }
}