import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.*;
import org.openqa.selenium.WebDriver;

import java.util.*;

public class LoginTest {

    private String browser;
    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage logiPage; // Исправлено: было LogiPage
    private RegisterPage registerPage;

    private String email;
    private String password;
    private String accessToken;
    private final Faker faker = new Faker(new Locale("en"));

    /**
     * Получает браузер из внешних настроек:
     * 1. Переменная окружения BROWSER
     * 2. Системская переменная -Dbrowser
     * 3. Файл application.properties
     * 4. Значение по умолчанию — chrome
     */
    private String getBrowserFromConfig() {
        // 1. Переменная окружения
        String browser = System.getenv("BROWSER");
        // 2. Системная переменная
        if (browser == null) {
            browser = System.getProperty("browser");
        }
        // 3. Properties‑файл
        if (browser == null) {
            browser = utils.PropertiesLoader.getProperty("browser", "chrome");
        }
        return browser;
    }
    @Before
    @Description("Создание тестового пользователя через API и инициализация WebDriver браузера {browser}")
    public void setUp() {
        // Сначала получаем браузер из конфигурации
        browser = getBrowserFromConfig();

        // Затем создаём драйвер с корректным браузером
        driver = DriverFactory.createDriver(browser);

        // Инициализируем страницы после создания драйвера
        mainPage = new MainPage(driver);
        logiPage = new LogiPage(driver);
        registerPage = new RegisterPage(driver);

        // Открываем приложение — лучше делать после инициализации страниц
        mainPage.open();

        // Создаём тестового пользователя
        String userName = faker.name().username();
        email = userName + "@example.com";
        password = "password123";
        createTestUser(email, password);
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Войти в аккаунт' на главной странице")
    @Description("Тест проверяет сценарий входа в систему через кнопку 'Войти в аккаунт', расположенную на главной странице. "
            + "Сценарий: открыть главную страницу, нажать кнопку 'Войти в аккаунт', ввести учётные данные, выполнить вход. "
            + "Ожидаемый результат: успешная авторизация и перенаправление на главную страницу приложения. Тест выполняется в браузерах chrome и yandex.")
    public void testLoginFromMainButton() {
        mainPage.clickLoginButton();
        logiPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Личный Кабинет'")
    @Description("Тест проверяет сценарий входа через кнопку 'Личный Кабинет'. "
            + "Сценарий: открыть главную страницу, нажать кнопку 'Личный Кабинет', ввести учётные данные, выполнить вход. "
            + "Ожидаемый результат: успешная авторизация и перенаправление на главную страницу. Тест параметризован — выполняется в chrome и yandex.")
    public void testLoginFromPersonalCabinet() {
        mainPage.clickPersonalCabinet();
        logiPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы регистрации")
    @Description("Тест проверяет возможность входа в систему со страницы регистрации. "
            + "Сценарий: перейти на страницу регистрации через главную страницу, затем перейти на форму входа, ввести учётные данные. "
            + "Ожидаемый результат: успешная авторизация и перенаправление на главную страницу. Тест выполняется в двух браузерах.")
    public void testLoginFromRegisterPage() {
        mainPage.clickLoginButton();
        logiPage.goToRegisterPage();
        registerPage.goToLoginPage();
        logiPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы восстановления пароля")
    @Description("Тест проверяет сценарий входа после перехода с страницы восстановления пароля. "
            + "Сценарий: открыть страницу восстановления пароля через форму входа, затем вернуться на форму входа и выполнить авторизацию. "
            + "Ожидаемый результат: успешная авторизация и перенаправление на главную страницу. Тест прогоняется в chrome и yandex.")
    public void testLoginFromForgotPasswordPage() {
        mainPage.clickLoginButton();
        logiPage.goToForgotPasswordPage();
        logiPage.goToLoginPage();
        logiPage.login(email, password);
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

    private void createTestUser(String email, String password) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", email);
        userData.put("password", password);
        userData.put("name", faker.name().fullName());

        // Исправленная часть — корректная обработка REST‑ответа
        io.restassured.response.Response apiResponse = ApiHelper.registerUser(userData);

        // Проверяем статус ответа
        if (apiResponse.statusCode() != 200) {
            throw new RuntimeException("API request failed with status: " + apiResponse.statusCode());
        }

        // Извлекаем JSON и преобразуем в Map
        Map<String, Object> responseData = apiResponse.jsonPath().getMap("");

        if (responseData == null || !responseData.containsKey("accessToken")) {
            throw new RuntimeException("Не удалось создать пользователя через API: " + responseData);
        }

        accessToken = (String) responseData.get("accessToken");
    }
}