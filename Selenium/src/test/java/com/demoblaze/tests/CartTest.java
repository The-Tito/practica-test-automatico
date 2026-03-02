package com.demoblaze.tests;

import com.demoblaze.base.BaseTest;
import com.demoblaze.pages.CartPage;
import com.demoblaze.pages.HomePage;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Carrito de Compras")
@Feature("Gestión del carrito - demoblaze.com")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartTest extends BaseTest {

    private HomePage homePage;
    private CartPage cartPage;

    private static final String PRODUCT_1 = "Samsung galaxy s6";
    private static final String PRODUCT_2 = "Nokia lumia 1520";

    @BeforeEach
    public void initPages() {
        homePage = new HomePage(driver, wait);
        cartPage = new CartPage(driver, wait);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-CART-01
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @Order(1)
    @Story("Agregar producto")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Agrega un producto, valida la alerta de confirmación y verifica su presencia en el carrito.")
    @DisplayName("TC-CART-01: Agregar producto al carrito")
    public void testAgregarProducto() {
        Allure.step("Agregar producto: " + PRODUCT_1, () -> {
            String alertText = homePage.addProductToCart(PRODUCT_1);

            assertNotNull(alertText, "La alerta no debe ser nula");
            assertTrue(alertText.toLowerCase().contains("product added"),
                    "La alerta debe confirmar el producto agregado. Recibida: " + alertText);

            Allure.addAttachment("Texto de alerta recibida", alertText);
            System.out.println("✅ TC-CART-01: Alerta recibida → " + alertText);
        });

        Allure.step("Verificar producto en carrito", () -> {
            homePage.goToCart();
            cartPage = new CartPage(driver, wait);
            wait.until(d -> !cartPage.isCartEmpty());

            List<String> productos = cartPage.getProductNames();
            Allure.addAttachment("Productos en carrito", String.join(", ", productos));

            assertTrue(cartPage.isProductInCart(PRODUCT_1),
                    "El producto '" + PRODUCT_1 + "' debe estar en el carrito");

            takeScreenshot("TC-CART-01 carrito");
            System.out.println("✅ TC-CART-01: Producto verificado en carrito");
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-CART-02
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @Order(2)
    @Story("Agregar múltiples productos")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Agrega 2 productos distintos y verifica que ambos aparecen en el carrito.")
    @DisplayName("TC-CART-02: Agregar múltiples productos al carrito")
    public void testAgregarMultiplesProductos() {
        Allure.step("Agregar primer producto: " + PRODUCT_1, () ->
            homePage.addProductToCart(PRODUCT_1)
        );

        Allure.step("Agregar segundo producto: " + PRODUCT_2, () ->
            homePage.addProductToCart(PRODUCT_2)
        );

        Allure.step("Verificar ambos productos en carrito", () -> {
            homePage.goToCart();
            cartPage = new CartPage(driver, wait);
            wait.until(d -> cartPage.getProductNames().size() >= 2);

            List<String> productosEnCarrito = cartPage.getProductNames();
            Allure.addAttachment("Productos en carrito", String.join(", ", productosEnCarrito));

            assertTrue(cartPage.isProductInCart(PRODUCT_1),
                    "El producto '" + PRODUCT_1 + "' debe estar en el carrito");
            assertTrue(cartPage.isProductInCart(PRODUCT_2),
                    "El producto '" + PRODUCT_2 + "' debe estar en el carrito");
            assertEquals(2, productosEnCarrito.size(),
                    "El carrito debe tener exactamente 2 productos");

            takeScreenshot("TC-CART-02 carrito con 2 productos");
            System.out.println("✅ TC-CART-02: Ambos productos verificados → " + productosEnCarrito);
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-CART-03
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @Order(3)
    @Story("Eliminar producto")
    @Severity(SeverityLevel.NORMAL)
    @Description("Elimina un producto del carrito y verifica que desaparece de la lista.")
    @DisplayName("TC-CART-03: Eliminar producto del carrito")
    public void testEliminarProducto() {
        Allure.step("Agregar producto a eliminar: " + PRODUCT_1, () ->
            homePage.addProductToCart(PRODUCT_1)
        );

        Allure.step("Ir al carrito y confirmar presencia", () -> {
            homePage.goToCart();
            cartPage = new CartPage(driver, wait);
            wait.until(d -> !cartPage.isCartEmpty());

            assertTrue(cartPage.isProductInCart(PRODUCT_1),
                    "El producto debe estar en el carrito antes de eliminar");
            takeScreenshot("TC-CART-03 antes de eliminar");
        });

        Allure.step("Eliminar producto: " + PRODUCT_1, () -> {
            cartPage.deleteProduct(PRODUCT_1);
            wait.until(d -> !cartPage.isProductInCart(PRODUCT_1));
        });

        Allure.step("Verificar que el producto ya no está", () -> {
            assertFalse(cartPage.isProductInCart(PRODUCT_1),
                    "El producto '" + PRODUCT_1 + "' no debe aparecer tras eliminarlo");
            takeScreenshot("TC-CART-03 después de eliminar");
            System.out.println("✅ TC-CART-03: Producto eliminado correctamente");
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TC-CART-04
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    @Order(4)
    @Story("Persistencia del carrito")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifica que el carrito persiste correctamente tras refrescar la página.")
    @DisplayName("TC-CART-04: Persistencia del carrito tras refresh")
    public void testPersistenciaCarrito() {
        Allure.step("Agregar producto: " + PRODUCT_1, () ->
            homePage.addProductToCart(PRODUCT_1)
        );

        Allure.step("Ir al carrito y refrescar la página", () -> {
            homePage.goToCart();
            cartPage = new CartPage(driver, wait);
            wait.until(d -> !cartPage.isCartEmpty());

            takeScreenshot("TC-CART-04 antes del refresh");
            driver.navigate().refresh();
        });

        Allure.step("Verificar persistencia del carrito tras refresh", () -> {
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(25));
            cartPage = new CartPage(driver, longWait);

            longWait.until(ExpectedConditions.presenceOfElementLocated(By.id("tbodyid")));
            longWait.until(d -> !cartPage.isCartEmpty());

            List<String> productos = cartPage.getProductNames();
            Allure.addAttachment("Productos tras refresh", String.join(", ", productos));

            assertTrue(cartPage.isProductInCart(PRODUCT_1),
                    "El producto debe persistir en el carrito tras refrescar la página");

            takeScreenshot("TC-CART-04 después del refresh");
            System.out.println("✅ TC-CART-04: Carrito persiste tras refresh");
        });
    }
}
