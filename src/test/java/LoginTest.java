import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.*;
import org.openqa.selenium.WebDriver;
import io.restassured.response.Response;

import java.util.*;

public class LoginTest {

    private String browser;
    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage logiPage;
    private RegisterPage registerPage;
    private String accessToken;
    private AuthRequest testUser; // Используем AuthRequest вместо отдельных полей email/password
    private final Faker faker = new Faker(new Locale("en"));

    /**
     * Получает браузер из внешних настроек:
     * 1. Переменная окружения BROWSER
     * 2. Системская переменная -Dbrowser
     * 3. Файл application.properties
     * 4. Значение по умолчанию — chrome
     */
    private String getBrowserFromConfig() {
        String browser = System.getenv("BROWSER");
        if (browser == null) {
            browser = System.getProperty("browser");
        }
        if (browser == null) {
            browser = utils.PropertiesLoader.getProperty("browser", "chrome");
        }
        return browser;
    }

    @Before
    @Description("Создание тестового пользователя через API и инициализация WebDriver браузера {browser}")
    public void setUp() {
        browser = getBrowserFromConfig();
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        logiPage = new LogiPage(driver);
        registerPage = new RegisterPage(driver);
        mainPage.open();
        testUser = createTestUser(); // Сохраняем созданного пользователя
    }

    private AuthRequest createTestUser() {
        // Создаём объект AuthRequest с полным набором данных
        AuthRequest user = new AuthRequest(
                faker.name().username() + "@example.com",
                "password123",
                faker.name().fullName()
        );

        // Сериализуем объект в JSON для отправки в API
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", user.getEmail());
        userData.put("password", user.getPassword());
        userData.put("name", user.getName());

        Response apiResponse = ApiHelper.registerUser(userData);

        if (apiResponse.statusCode() != 200) {
            throw new RuntimeException("API request failed with status: " + apiResponse.statusCode());
        }

        Map<String, Object> responseData = apiResponse.jsonPath().getMap("");
        if (responseData == null || !responseData.containsKey("accessToken")) {
            throw new RuntimeException("Не удалось создать пользователя через API: " + responseData);
        }

        accessToken = (String) responseData.get("accessToken");
        return user; // Возвращаем объект пользователя для использования в тестах
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Войти в аккаунт' на главной странице")
    @Description("Тест проверяет сценарий входа в систему через кнопку 'Войти в аккаунт', расположенную на главной странице.")
    public void testLoginFromMainButton() {
        mainPage.clickLoginButton();
        logiPage.login(testUser.getEmail(), testUser.getPassword());
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Личный Кабинет'")
    @Description("Тест проверяет сценарий входа через кнопку 'Личный Кабинет'.")
    public void testLoginFromPersonalCabinet() {
        mainPage.clickPersonalCabinet();
        logiPage.login(testUser.getEmail(), testUser.getPassword());
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы регистрации")
    @Description("Тест проверяет возможность входа в систему со страницы регистрации.")
    public void testLoginFromRegisterPage() {
        mainPage.clickLoginButton();
        logiPage.goToRegisterPage();
        registerPage.goToLoginPage();
        logiPage.login(testUser.getEmail(), testUser.getPassword());
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы восстановления пароля")
    @Description("Тест проверяет сценарий входа после перехода с страницы восстановления пароля.")
    public void testLoginFromForgotPasswordPage() {
        mainPage.clickLoginButton();
        logiPage.goToForgotPasswordPage();
        logiPage.goToLoginPage();
        logiPage.login(testUser.getEmail(), testUser.getPassword());
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @After
    @Description("Удаление тестового пользователя через API и закрытие браузера")
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            ApiHelper.deleteCurrentUser(accessToken);
        }
        if (driver != null) {
            driver.quit();
        }
    }
}