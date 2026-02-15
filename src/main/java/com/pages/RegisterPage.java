package com.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Objects;


public class RegisterPage extends BasePage {

    private final By nameField = By.xpath("//label[text()='Имя']/following-sibling::input");
    private final By emailField = By.xpath("//label[text()='Email']/following-sibling::input");
    private final By passwordField = By.xpath("//input[@name='Пароль']");
    private final By registerButton = By.xpath("//button[text()='Зарегистрироваться']");
    private final By errorPasswordMessage = By.xpath("//p[text()='Некорректный пароль']");
    private final By loginLink = By.xpath("//a[text()='Войти']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void register(String name, String email, String password) {
        Objects.requireNonNull(wait.until(ExpectedConditions.visibilityOfElementLocated(nameField))).sendKeys(name);
        driver.findElement(emailField).sendKeys(email);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(registerButton).click();
    }

    public boolean isErrorPasswordDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorPasswordMessage)).isDisplayed();
    }

    public void goToLoginPage() {
        wait.until(ExpectedConditions.elementToBeClickable(loginLink)).click();
    }
}