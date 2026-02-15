import com.drive.DriverFactory;
import com.pages.MainPage;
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
        // Создаем драйвер для заданного браузера через com.drive.DriverFactory
        driver = DriverFactory.createDriver(browser);
        mainPage = new MainPage(driver);
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Булки'")
    public void testNavigateToBuns() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));

        mainPage.navigateToSection("Булки");
        Assert.assertTrue("Вкладка 'Булки' не стала активной после переключения", mainPage.isSectionActive("Булки"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Соусы'")
    public void testNavigateToSauces() {
        mainPage.navigateToSection("Соусы");
        Assert.assertTrue("Вкладка 'Соусы' не стала активной", mainPage.isSectionActive("Соусы"));
    }

    @Test
    @DisplayName("Проверка переключения на вкладку 'Начинки'")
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