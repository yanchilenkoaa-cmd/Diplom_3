package com.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Objects;

public class MainPage extends BasePage {

    // Локаторы
    private final By bunsTab = By.xpath("//span[text()='Булки']/ancestor::div[contains(@class, 'tab_tab')]");
    private final By saucesTab = By.xpath("//span[text()='Соусы']/ancestor::div[contains(@class, 'tab_tab')]");
    private final By fillingsTab = By.xpath("//span[text()='Начинки']/ancestor::div[contains(@class, 'tab_tab')]");

    // Локаторы для кнопок
    private final By loginButton = By.xpath("//button[text()='Войти в аккаунт']");
    private final By personalCabinetButton = By.xpath("//p[text()='Личный Кабинет']");

    public MainPage(WebDriver driver) {
        super(driver);
    }
    /**
     * Открывает главную страницу приложения по BASE_URL
     */
    public void open() {
        driver.get(AppConstants.BASE_URL);
        // Ждём полной загрузки страницы
        wait.until(driver -> ((JavascriptExecutor) driver)
                .executeScript("return document.readyState").equals("complete"));
    }

    public void clickLoginButton() {
        Objects.requireNonNull(wait.until(ExpectedConditions.elementToBeClickable(loginButton))).click();
    }

    public void clickPersonalCabinet() {
        Objects.requireNonNull(wait.until(ExpectedConditions.elementToBeClickable(personalCabinetButton))).click();
    }

    public void navigateToSection(String section) {
        By tabLocator = getTabLocator(section);
        WebElement tabElement = wait.until(ExpectedConditions.elementToBeClickable(tabLocator));

        // Скролл элемента
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", tabElement);

        // клик , чтобы обойти ElementClickInterceptedException
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tabElement);

        // Ждем, пока div станет активным
        wait.until(ExpectedConditions.attributeContains(tabLocator, "class", "tab_tab_type_current__"));
    }

    public boolean isSectionActive(String section) {
        By tabLocator = getTabLocator(section);
        String activeClass = "tab_tab_type_current__";

        return Objects.requireNonNull(wait.until(ExpectedConditions.presenceOfElementLocated(tabLocator))
                .getAttribute("class")).contains(activeClass);
    }

    private By getTabLocator(String section) {
        // Возвращаем локатор для род-ого div
        By locator;
        switch (section) {
            case "Булки":
                locator = bunsTab;
                break;
            case "Соусы":
                locator = saucesTab;
                break;
            case "Начинки":
                locator = fillingsTab;
                break;
            default:
                throw new IllegalArgumentException("Unknown section: " + section);
        }
        return locator;
    }
}