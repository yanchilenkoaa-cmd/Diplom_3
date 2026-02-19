package com.drive;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class DriverFactory {

    public static WebDriver createDriver(String browser) {
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--remote-debugging-port=9222");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                // chromeOptions.addArguments("--headless=new"); // раскомментировать при необходимости
                return new ChromeDriver(chromeOptions);

            case "yandex":
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();

                // Указываем полный путь к бинарнику Яндекс.Браузера в стиле Unix для Mac OS
                options.setBinary("/Applications/Yandex.app/Contents/MacOS/Yandex");

                return new ChromeDriver(options);

            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }
}