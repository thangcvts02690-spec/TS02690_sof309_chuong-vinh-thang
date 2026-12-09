package com.demo.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MiniShopSeleniumTest {
    private static final String BASE_URL =
            System.getProperty("baseUrl", "http://localhost:8080");
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "Admin@123";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1440,1000");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void loginAsAdmin() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("username")).sendKeys(USERNAME);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.id("btn-login")).click();
        wait.until(ExpectedConditions.urlContains("/products"));
    }

    @Test
    void TC_SE_01_loginPageDisplaysRequiredFields() {
        driver.get(BASE_URL + "/login");

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).isDisplayed());
        assertTrue(driver.findElement(By.id("password")).isDisplayed());
        assertTrue(driver.findElement(By.id("btn-login")).isDisplayed());
    }

    @Test
    void TC_SE_02_invalidLoginShowsErrorMessage() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("username")).sendKeys("unknown_user");
        driver.findElement(By.id("password")).sendKeys("Wrong@123");
        driver.findElement(By.id("btn-login")).click();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("error-msg")));
        assertTrue(error.isDisplayed());
        assertFalse(error.getText().isBlank());
    }

    @Test
    void TC_SE_03_validLoginOpensProductPage() {
        loginAsAdmin();

        assertTrue(driver.findElement(By.id("welcome-user")).getText().contains(USERNAME));
        assertTrue(driver.findElement(By.id("product-table")).isDisplayed());
    }

    @Test
    void TC_SE_04_guestIsRedirectedToLoginWhenOpeningProducts() {
        driver.get(BASE_URL + "/products");

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    void TC_SE_05_searchFindsProductByCode() {
        loginAsAdmin();
        driver.findElement(By.id("search-input")).sendKeys("SP001");
        driver.findElement(By.id("btn-search")).click();

        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#product-table tr[data-product-code='SP001']")));
        assertTrue(row.isDisplayed());
    }

    @Test
    void TC_SE_06_addProductDisplaysSuccessAndNewRow() {
        loginAsAdmin();
        String code = "UI" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        driver.findElement(By.id("product-code")).sendKeys(code);
        driver.findElement(By.id("product-name")).sendKeys("Selenium Test Product");
        driver.findElement(By.id("product-price")).sendKeys("150000");
        driver.findElement(By.id("product-quantity")).sendKeys("5");
        driver.findElement(By.id("product-category")).sendKeys("Test");
        driver.findElement(By.id("btn-save")).click();

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")))
                .getText().contains("thanh cong"));
        assertTrue(driver.findElement(
                By.cssSelector("#product-table tr[data-product-code='" + code + "']")).isDisplayed());
    }

    @Test
    void TC_SE_07_deleteProductRemovesItsRow() {
        loginAsAdmin();
        String code = "DEL" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        driver.findElement(By.id("product-code")).sendKeys(code);
        driver.findElement(By.id("product-name")).sendKeys("Product To Delete");
        driver.findElement(By.id("product-price")).sendKeys("99000");
        driver.findElement(By.id("product-quantity")).sendKeys("2");
        driver.findElement(By.id("product-category")).sendKeys("Test");
        driver.findElement(By.id("btn-save")).click();

        By rowLocator = By.cssSelector("#product-table tr[data-product-code='" + code + "']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
        String productId = driver.findElement(rowLocator).findElement(By.tagName("td")).getText();

        driver.findElement(By.id("btn-delete-" + productId)).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowLocator));
        assertTrue(driver.findElements(rowLocator).isEmpty());
    }

    @Test
    void TC_SE_08_logoutReturnsUserToLoginPage() {
        loginAsAdmin();
        driver.findElement(By.id("btn-logout")).click();

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
