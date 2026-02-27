package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SauceDemoTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // 4 productos a agregar al carrito
    private static final List<String> PRODUCTOS = Arrays.asList(
        "Sauce Labs Backpack",
        "Sauce Labs Bike Light",
        "Sauce Labs Bolt T-Shirt",
        "Sauce Labs Fleece Jacket"
    );

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // Necesario para Codespaces (entorno sin display)
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void testAgregarCuatroProductosAlCarrito() {
        driver.get("https://www.saucedemo.com/");

        // Login exitoso
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Esperar inventario
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));
        assertTrue(driver.getTitle().contains("Swag Labs"), "El título no contiene 'Swag Labs'");
        System.out.println("✅ Login exitoso");

        // Esperar que se carguen los productos
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("inventory_item_name")));

        // Agregar los 4 productos al carrito
        for (String nombreProducto : PRODUCTOS) {
            WebElement productContainer = driver.findElement(By.xpath(
                "//div[text()='" + nombreProducto + "']/ancestor::div[@class='inventory_item']"
            ));

            String precio = productContainer
                .findElement(By.className("inventory_item_price"))
                .getText();

            System.out.println("🛒 Agregando: " + nombreProducto + " | Precio: " + precio);

            // Clic con JavaScript para mayor confiabilidad en headless
            WebElement addButton = productContainer.findElement(By.tagName("button"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addButton);
        }

        // Validar que el carrito tiene 4 productos
        WebElement badge = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge"))
        );
        String cartBadge = badge.getText();

        assertEquals("4", cartBadge, "El badge del carrito debería ser '4'");
        System.out.println("✅ Badge del carrito: " + cartBadge + " productos");

        // Ir al carrito y verificar los productos
        driver.findElement(By.className("shopping_cart_link")).click();
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("cart_item")));

        List<WebElement> itemsEnCarrito = driver.findElements(By.className("cart_item"));
        assertEquals(4, itemsEnCarrito.size(), "Debe haber 4 productos en el carrito");

        System.out.println("\n📦 Productos en el carrito:");
        for (WebElement item : itemsEnCarrito) {
            String nombre = item.findElement(By.className("inventory_item_name")).getText();
            String precio = item.findElement(By.className("inventory_item_price")).getText();
            System.out.println("   - " + nombre + " | " + precio);
        }

        System.out.println("\n✅ Test completado: 4 productos agregados y verificados en el carrito");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}