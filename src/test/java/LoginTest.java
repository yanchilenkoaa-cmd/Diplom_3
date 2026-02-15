import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.*;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.openqa.selenium.WebDriver;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RunWith(Parameterized.class)
public class LoginTest {

    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage loginPage;
    private RegisterPage registerPage;

    private String email;
    private String password;
    private String accessToken;
    private final Faker faker = new Faker(new Locale("en"));

    private final String browser;

    // Конструктор принимает параметр браузера
    public LoginTest(String browser) {
        this.browser = browser;
    }

    // Указываем список браузеров для параметризации
    @Parameterized.Parameters(name = "Browser: {0}")
    public static Collection<Object[]> browsers() {
        return Arrays.asList(new Object[][]{
                {"chrome"},
                {"yandex"}
        });
    }

    @Before
    @Description("Создание тестового пользователя через API и инициализация WebDriver браузера {browser}")
    public void setUp() {
        String userName = faker.name().username();
        email = userName + "@example.com";
        password = "password123";

        createTestUser(email, password);

        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        loginPage = new LogiPage(driver);
        registerPage = new RegisterPage(driver);
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Войти в аккаунт' на главной странице")
    public void testLoginFromMainButton() {
        mainPage.clickLoginButton();
        loginPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа через кнопку 'Личный Кабинет'")
    public void testLoginFromPersonalCabinet() {
        mainPage.clickPersonalCabinet();
        loginPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы регистрации")
    public void testLoginFromRegisterPage() {
        mainPage.clickLoginButton();
        loginPage.goToRegisterPage();
        registerPage.goToLoginPage();
        loginPage.login(email, password);
        Assert.assertEquals("После входа пользователь не был перенаправлен на главную страницу.",
                AppConstants.BASE_URL, driver.getCurrentUrl());
    }

    @Test
    @DisplayName("Проверка входа с страницы восстановления пароля")
    public void testLoginFromForgotPasswordPage() {
        mainPage.clickLoginButton();
        loginPage.goToForgotPasswordPage();
        loginPage.goToLoginPage();
        loginPage.login(email, password);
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

        Map<String, Object> apiResponse = ApiHelper.registerUser(userData);

        if (apiResponse == null || !apiResponse.containsKey("accessToken")) {
            throw new RuntimeException("Не удалось создать пользователя через API: " + apiResponse);
        }

        accessToken = (String) apiResponse.get("accessToken");
    }
}