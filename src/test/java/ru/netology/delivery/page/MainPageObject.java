package ru.netology.delivery.page;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import io.github.cdimascio.dotenv.Dotenv;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.Assertions;
import ru.netology.delivery.data.DataGenerator;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

public class MainPageObject {

    Playwright playwright;
    Browser browser;
    Page page;

    private String baseUrl;

    public String getBaseUrl() {
        return baseUrl;
    }

    public static void setupAllureReports() {
        System.setProperty("allure.results.directory", "build/allure-results");
    }

    public static void tearDownAllureReports() {
    }

    public Page setUP() {
        setupAllureReports();

        Dotenv dotenv = Dotenv.load();
        baseUrl = dotenv.get("BASE_URL");
        //baseUrl = System.getenv("BASE_URL");

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false));

        page = browser.newPage(); /// добавила только что
        page.navigate(baseUrl);
        page.setDefaultTimeout(5000);

        return page;
    }

    // Метод для сохранения HTML страницы
    public void savePageSource(String pageName) {
        if (page != null) {
            try {
                String pageContent = page.content();
                Allure.addAttachment(pageName + ".html", "text/html",
                        new ByteArrayInputStream(pageContent.getBytes()), "html");
            } catch (Exception e) {
                System.err.println("Не удалось сохранить HTML страницы: " + e.getMessage());
            }
        }
    }


    public Page getPage() {
        return page;
    }

    public Browser getBrowser() {
        return browser;
    }

    public Playwright getPlaywright() {
        return playwright;
    }

    public void tearDown() {
        // Сохраняем HTML страницы перед закрытием (если нужно)
        savePageSource("final-page-state");

        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        tearDownAllureReports();
    }

    public DataGenerator.Registration.ApiUser createUserViaApi(String status) {
        APIRequestContext request = playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(baseUrl)
        );

        DataGenerator.Registration.ApiUser user = DataGenerator.Registration.getRegisteredUser(status);

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", user.getLogin());
        requestBody.put("password", user.getPassword());
        requestBody.put("status", user.getStatus());

        APIResponse response = request.post("/api/system/users",
                RequestOptions.create()
                        .setHeader("Content-Type", "application/json")
                        .setData(requestBody)
        );

        System.out.println("User creation status: " + response.status());

        // Простая проверка статуса
        Assertions.assertEquals(200, response.status(), "Пользователь должен быть создан успешно");

        System.out.println("User created successfully: " + user.getLogin());
        System.out.println("User created successfully: " + user.getPassword());

        // Закрываем контекст
        request.dispose();

        return user;
    }
}