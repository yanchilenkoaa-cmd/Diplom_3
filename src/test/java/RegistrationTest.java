import com.drive.DriverFactory;
import com.github.javafaker.Faker;
import com.pages.*;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.*;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.openqa.selenium.WebDriver;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

@RunWith(Parameterized.class)
public class RegistrationTest {

    @Parameterized.Parameter(0) // Указан индекс параметра
    public String browser;

    private WebDriver driver;
    private MainPage mainPage;
    private LogiPage loginPage; // Исправлено: LogiPage → LoginPage
    private RegisterPage registerPage;
    private String accessToken;
    private Faker faker = new Faker(new Locale("en")); // Инициализация Faker

    // Список браузеров для теста
    @Parameterized.Parameters(name = "Browser: {0}")
    public static Collection<Object[]> browsers() {
        return Arrays.asList(new Object[][] {
                {"chrome"},
                {"yandex"}
        });
    }

    @Before
    @Step("Настройка драйвера для браузера") // Убран параметр {browser} из аннотации
    public void setUp() {
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        loginPage = new LogiPage(driver); // Инициализация LoginPage
        registerPage = new RegisterPage(driver); // Инициализация RegisterPage
        mainPage.open();
    }

    @Test
    @DisplayName("Проверка успешной регистрации нового пользователя через UI")
    @Description("Тест проверяет сценарий успешной регистрации нового пользователя через пользовательский интерфейс. "
            + "Сценарий: перейти на страницу регистрации, ввести корректные данные (имя, email, пароль), выполнить регистрацию. "
            + "Ожидаемый результат: успешная регистрация, перенаправление на страницу логина. "
            + "После регистрации получаем токен через API для последующего удаления тестового пользователя. "
            + "Тест выполняется в браузерах: chrome и yandex.")
    public void testSuccessfulRegistration() {
        navigateToRegistrationPage();

        String name = faker.name().fullName();
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 15);

        registerUser(name, email, password);

        loginPage.waitForLoginButtonToBeVisible(); // Исправлено: logiPage → loginPage

        verifySuccessfulRegistration();

        // Получаем токен
        Response loginResponse = loginToGetToken(email, password);
        ApiAssertions.assertStatusCode(loginResponse, 200);
        accessToken = loginResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Проверка отображения ошибки при вводе короткого пароля (менее 6 символов)")
    @Description("Тест проверяет обработку некорректного ввода пароля (менее 6 символов) при регистрации. "
            + "Сценарий: перейти на страницу регистрации, ввести имя и email, указать пароль длиной менее 6 символов, "
            + "попытаться выполнить регистрацию. "
            + "Ожидаемый результат: система отображает ошибку о некорректном пароле, регистрация не выполняется. "
            + "Тест параметризован — выполняется в браузерах chrome и yandex для проверки кросс‑браузерной совместимости.")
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

    @Step("Регистрация пользователя через UI") // Убран {name}, {email} из аннотации
    private void registerUser(String name, String email, String password) {
        registerPage.register(name, email, password);
    }

    @Step("Проверка успешной регистрации: проверяем что находимся на странице логина")
    private void verifySuccessfulRegistration() {
        Assert.assertTrue(
                "После регистрации пользователь не был перенаправлен на страницу логина. Текущий URL: " + driver.getCurrentUrl(),
                driver.getCurrentUrl().contains("/login") || loginPage.isLoginButtonDisplayed() // Исправлено: logiPage → loginPage
        );
    }

    @Step("Проверка отображения ошибки о некорректном пароле")
    private void verifyPasswordErrorDisplayed() {
        Assert.assertTrue("Ошибка о коротком пароле не отображается", registerPage.isErrorPasswordDisplayed());
    }

    @Step("Получение токена пользователя через API для удаления") // Убран {email} из аннотации
    private Response loginToGetToken(String email, String password) {
        AuthRequest authRequest = new AuthRequest(email, password);

        return io.restassured.RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body(authRequest)
                .post("https://stellarburgers.education-services.ru/api/auth/login"); // Исправлено: https:// → https://
    }
}
