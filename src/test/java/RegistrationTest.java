import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.*;
import org.openqa.selenium.WebDriver;

import java.util.Locale;

@DisplayName("Тесты регистрации пользователя")
public class RegistrationTest {

    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage loginPage;
    private RegisterPage registerPage;
    private String accessToken;
    private Faker faker = new Faker(new Locale("en"));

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
    @Step("Настройка драйвера для браузера")
    public void setUp() {
        String browser = getBrowserFromConfig();
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        loginPage = new LogiPage(driver);
        registerPage = new RegisterPage(driver);
        mainPage.open();
    }

    @Test
    @DisplayName("Проверка успешной регистрации нового пользователя через UI")
    @Description("Тест проверяет сценарий успешной регистрации нового пользователя через пользовательский интерфейс. "
            + "Сценарий: перейти на страницу регистрации, ввести корректные данные (имя, email, пароль), выполнить регистрацию. "
            + "Ожидаемый результат: успешная регистрация, перенаправление на страницу логина. "
            + "После регистрации получаем токен через API для последующего удаления тестового пользователя.")
    public void testSuccessfulRegistration() {
        navigateToRegistrationPage();

        String name = faker.name().fullName();
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 15);

        registerUser(name, email, password);

        loginPage.waitForLoginButtonToBeVisible();

        verifySuccessfulRegistration();

        Response loginResponse = loginToGetToken(email, password);
        ApiAssertions.assertStatusCode(loginResponse, 200);
        accessToken = loginResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Проверка отображения ошибки при вводе короткого пароля (менее 6 символов)")
    @Description("Тест проверяет обработку некорректного ввода пароля (менее 6 символов) при регистрации. "
            + "Сценарий: перейти на страницу регистрации, ввести имя и email, указать пароль длиной менее 6 символов, "
            + "попытаться выполнить регистрацию. "
            + "Ожидаемый результат: система отображает ошибку о некорректном пароле, регистрация не выполняется.")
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

    @Step("Регистрация пользователя через UI")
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
    private Response loginToGetToken(String email, String password) {
        AuthRequest authRequest = new AuthRequest(email, password);

        return io.restassured.RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body(authRequest)
                .post("https://stellarburgers.education-services.ru/api/auth/login");
    }
}
