package com.demoblaze.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    @Step("Navegar al home de demoblaze")
    public void navigate() {
        driver.get("https://www.demoblaze.com");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("tbodyid")));
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
            By.cssSelector("#tbodyid .card"), 0
        ));
    }

    @Step("Agregar producto al carrito: {productName}")
    public String addProductToCart(String productName) {
        navigate();

        WebElement product = wait.until(
            ExpectedConditions.elementToBeClickable(By.linkText(productName))
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", product);

        WebElement addToCartBtn = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.xpath("//a[text()='Add to cart']")
            )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addToCartBtn);

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.accept();

        return alertText;
    }

    @Step("Ir al carrito")
    public void goToCart() {
        WebElement cartLink = wait.until(
            ExpectedConditions.elementToBeClickable(By.id("cartur"))
        );
        cartLink.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("tbodyid")));
    }
}
