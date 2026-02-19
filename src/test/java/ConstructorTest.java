import com.drive.DriverFactory;
import com.pages.MainPage;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.openqa.selenium.WebDriver;

@RunWith(Parameterized.class)
public class ConstructorTest {

    // Параметр беграузера
    @Parameterized.Parameter
    public String browser;

    private WebDriver driver;
    private MainPage mainPage;

    // Список браузеров для теста
    @Parameterized.Parameters(name = "Browser: {0}")
    public static Object[] browsers() {
        return new Object[] {"chrome", "yandex"};
    }

    @Before
    public void setUp() {
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        mainPage.open(); // открываем веб‑приложение после инициализации страницы
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Булки'")
    @Description("Тест проверяет корректность переключения между секциями конструктора бургеров. "
            + "Сценарий: перейти на вкладку 'Соусы', убедиться, что она активна, затем перейти на вкладку 'Булки', "
            + "проверить её активность. Тест выполняется в разных браузерах (chrome, yandex).")
    public void testNavigateToBuns() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));

        mainPage.navigateToSection("Булки");
        Assert.assertTrue("Вкладка 'Булки' не стала активной после переключения", mainPage.isSectionActive("Булки"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Соусы'")
    @Description("Тест проверяет, что при переходе на вкладку 'Соусы' она становится активной. "
            + "Проверяется корректность визуального состояния секции. Тест параметризован — выполняется в chrome и yandex.")
    public void testNavigateToSauces() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Начинки'")
    @Description("Тест проверяет активацию вкладки 'Начинки' после перехода на неё. "
            + "Убеждается, что интерфейс корректно отображает выбранную секцию. Тест прогоняется в двух браузерах.")
    public void testNavigateToFillings() {
        mainPage.navigateToSection("Начинки");
        Assert.assertTrue("Вкладка 'Начинки' не стала активной", mainPage.isSectionActive("Начинки"));
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}