import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.ApiHelper;
import com.pages.MainPage;
import com.pages.LogiPage;
import com.pages.RegisterPage;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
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
public class RegistrationTest {

    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage loginPage;
    private RegisterPage registerPage;
    private String accessToken;
    private Faker faker = new Faker(new Locale("en"));

    private String browser;

    public RegistrationTest(String browser) {
        this.browser = browser;
    }

    @Parameterized.Parameters(name = "Test on browser: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {"chrome"},
                {"yandex"}
        });
    }

    @Before
    @Step("Настройка драйвера для браузера: {browser}")
    public void setUp() {
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        loginPage = new LogiPage(driver);
        registerPage = new RegisterPage(driver);
    }

    @Test
    @DisplayName("Проверка успешной регистрации нового пользователя через UI")
    public void testSuccessfulRegistration() {
        navigateToRegistrationPage();

        String name = faker.name().fullName();
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 15);

        registerUser(name, email, password);

        loginPage.waitForLoginButtonToBeVisible();

        verifySuccessfulRegistration();

        loginToGetToken(email, password);
    }

    @Test
    @DisplayName("Проверка отображения ошибки при вводе короткого пароля (менее 6 символов)")
    public void testInvalidPasswordError() {
        navigateToRegistrationPage();

        String name = faker.name().fullName();
        String email = faker.internet().emailAddress();
        String shortPassword = "123";

        registerPage.register(name, email, shortPassword);

        verifyPasswordErrorDisplayed();
    }

    @After
    @Step("Завершение работы: удаление пользователя через API и закрытие драйвера")
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            ApiHelper.deleteCurrentUser(accessToken);
        }
        if (driver != null) {
            driver.quit();
        }
    }

    @Step("Переход на страницу регистрации")
    private void navigateToRegistrationPage() {
        mainPage.clickLoginButton();
        loginPage.goToRegisterPage();
    }

    @Step("Регистрация пользователя через UI: имя={name}, email={email}")
    private void registerUser(String name, String email, String password) {
        registerPage.register(name, email, password);
    }

    @Step("Проверка успешной регистрации: проверяем что находимся на странице логина")
    private void verifySuccessfulRegistration() {
        Assert.assertTrue(
                "После регистрации пользователь не был перенаправлен на страницу логина. Текущий URL: " + driver.getCurrentUrl(),
                driver.getCurrentUrl().contains("/login") || loginPage.isLoginButtonDisplayed()
        );
    }

    @Step("Проверка отображения ошибки о некорректном пароле")
    private void verifyPasswordErrorDisplayed() {
        Assert.assertTrue("Ошибка о коротком пароле не отображается", registerPage.isErrorPasswordDisplayed());
    }

    @Step("Получение токена пользователя через API для удаления")
    private void loginToGetToken(String email, String password) {
        Map<String, Object> loginData = new HashMap<>();
        loginData.put("email", email);
        loginData.put("password", password);

        Response response = io.restassured.RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body(loginData)
                .post("https://stellarburgers.nomoreparties.site/api/auth/login");

        if (response.statusCode() == 200) {
            accessToken = response.jsonPath().getString("accessToken");
        } else {
            System.out.println("Не удалось получить токен для удаления пользователя: " + response.asString());
        }
    }
}