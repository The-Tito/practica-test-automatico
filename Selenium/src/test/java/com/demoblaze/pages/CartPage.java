package com.demoblaze.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.util.List;
import java.util.stream.Collectors;

public class CartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    @Step("Obtener lista de productos en el carrito")
    public List<String> getProductNames() {
        return driver.findElements(By.xpath("//tbody[@id='tbodyid']/tr/td[2]"))
                     .stream()
                     .map(WebElement::getText)
                     .collect(Collectors.toList());
    }

    @Step("Verificar si '{productName}' está en el carrito")
    public boolean isProductInCart(String productName) {
        return getProductNames().stream()
               .anyMatch(name -> name.equalsIgnoreCase(productName));
    }

    public boolean isCartEmpty() {
        return driver.findElements(By.xpath("//tbody[@id='tbodyid']/tr")).isEmpty();
    }

    @Step("Eliminar producto del carrito: {productName}")
    public void deleteProduct(String productName) {
        WebElement deleteLink = wait.until(
            ExpectedConditions.elementToBeClickable(
                By.xpath("//td[text()='" + productName + "']/following-sibling::td/a[text()='Delete']")
            )
        );
        deleteLink.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.xpath("//td[text()='" + productName + "']")
        ));
    }
}
