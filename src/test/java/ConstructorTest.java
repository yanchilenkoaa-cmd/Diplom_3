import com.drive.DriverFactory;
import com.pages.MainPage;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;

@DisplayName("Тесты переключения вкладок в конструкторе бургеров")
public class ConstructorTest {

    private WebDriver driver;
    private MainPage mainPage;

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
    public void setUp() {
        String browser = getBrowserFromConfig();
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
        mainPage.open();
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Булки'")
    @Description("Тест проверяет корректность переключения между секциями конструктора бургеров. "
            + "Сценарий: перейти на вкладку 'Соусы', убедиться, что она активна, затем перейти на вкладку 'Булки', "
            + "проверить её активность.")
    public void testNavigateToBuns() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));

        mainPage.navigateToSection("Булки");
        Assert.assertTrue("Вкладка 'Булки' не стала активной после переключения", mainPage.isSectionActive("Булки"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Соусы'")
    @Description("Тест проверяет, что при переходе на вкладку 'Соусы' она становится активной. "
            + "Проверяется корректность визуального состояния секции.")
    public void testNavigateToSauces() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Начинки'")
    @Description("Тест проверяет активацию вкладки 'Начинки' после перехода на неё. "
            + "Убеждается, что интерфейс корректно отображает выбранную секцию.")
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
