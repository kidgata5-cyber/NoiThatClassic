package vn.classic.selenium;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Kịch bản Selenium cho Giỏ hàng và Đơn hàng (TC-CART-001, TC-ORDER-001).
 * Lưu ý: test này thêm hàng vào giỏ và tạo đơn thật, nên chạy trên database thử nghiệm.
 */
@Tag("ui")
@EnabledIfSystemProperty(named = "classic.selenium", matches = "true")
class ShoppingSeleniumTest extends SeleniumBase {

    private record Product(String id, String name) { }

    /** Lấy sản phẩm đầu tiên còn hàng (thẻ không có nhãn "Tạm hết hàng") trên /products. */
    private Product firstInStockProduct() {
        open("/products");
        for (WebElement card : driver.findElements(By.cssSelector(".product-card"))) {
            if (!card.findElements(By.cssSelector(".product-badge")).isEmpty()) continue;
            String name = card.findElement(By.cssSelector("h3 a")).getText();
            String href = card.findElement(By.cssSelector("a.product-photo")).getDomAttribute("href");
            return new Product(href.substring(href.indexOf("id=") + 3), name);
        }
        return fail("Không có sản phẩm còn hàng để kiểm thử");
    }

    /** Số lượng của sản phẩm trong giỏ hiện tại (0 nếu chưa có). */
    private int cartQuantity(String productName) {
        open("/account/cart");
        for (WebElement line : driver.findElements(By.cssSelector(".cart-line"))) {
            if (line.findElement(By.cssSelector("h3")).getText().equals(productName))
                return Integer.parseInt(line.findElement(By.cssSelector("input[name='quantity']")).getDomProperty("value"));
        }
        return 0;
    }

    private void addToCart(Product product, int quantity) {
        open("/product?id=" + product.id());
        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form[action$='/account/cart']")));
        WebElement qty = form.findElement(By.name("quantity"));
        qty.clear();
        qty.sendKeys(String.valueOf(quantity));
        submitWithEnter(qty);
        wait.until(ExpectedConditions.urlContains("/account/cart"));
    }

    /**
     * TC-CART-001 · Thêm sản phẩm đang bán và đủ tồn kho vào giỏ (Functional; Boundary Value Analysis)
     * Tiền điều kiện: khách hàng đã đăng nhập; sản phẩm đang bán và còn hàng.
     * Các bước: 1. Mở sản phẩm  2. Thêm vào giỏ với số lượng hợp lệ  3. Mở giỏ hàng
     * Dữ liệu: product = sản phẩm còn hàng đầu tiên; quantity = 1
     * Mong đợi: sản phẩm được thêm vào giỏ; số lượng được lưu chính xác (tăng đúng 1).
     */
    @Test
    @DisplayName("TC-CART-001 · Thêm sản phẩm còn hàng vào giỏ")
    void addInStockProductToCart() {
        loginAsCustomer();
        Product product = firstInStockProduct();
        int before = cartQuantity(product.name());

        addToCart(product, 1);

        assertTrue(notice().contains("Đã cập nhật giỏ hàng"));
        assertEquals(before + 1, cartQuantity(product.name()));
    }

    /**
     * TC-ORDER-001 · Đặt hàng COD với giỏ hàng hợp lệ (Functional; Decision Table)
     * Tiền điều kiện: khách hàng đã đăng nhập; giỏ có sản phẩm hợp lệ; checkoutKey còn hiệu lực.
     * Các bước: 1. Mở giỏ hàng  2. Nhập người nhận, điện thoại, địa chỉ  3. Nhấn Đặt hàng
     * Dữ liệu: recipient = Nguyễn An; phone = 0901234567; address = 12 Nguyễn Trãi, Q.1
     * Mong đợi: tạo đơn thành công; chuyển đến trang chi tiết đơn; giỏ hàng được làm trống.
     */
    @Test
    @DisplayName("TC-ORDER-001 · Đặt hàng COD với giỏ hàng hợp lệ")
    void checkoutWithValidCart() {
        loginAsCustomer();
        Product product = firstInStockProduct();
        addToCart(product, 1);

        WebElement checkout = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("section.checkout form")));
        fill(checkout, "recipient", "Nguyễn An");
        fill(checkout, "phone", "0901234567");
        fill(checkout, "address", "12 Nguyễn Trãi, Q.1");
        submitWithEnter(checkout.findElement(By.name("address")));

        wait.until(ExpectedConditions.urlContains("/account/order?id="));
        assertTrue(notice().contains("Đặt hàng thành công"));
        assertTrue(driver.findElement(By.cssSelector(".page-heading h1")).getText().startsWith("Đơn hàng #"));
        assertTrue(driver.findElement(By.cssSelector(".table-wrap tbody")).getText().contains(product.name()));
        assertEquals(1, driver.findElements(By.cssSelector("button.danger")).size(), "Đơn mới ở trạng thái chờ xác nhận nên còn nút Hủy đơn hàng");

        open("/account/cart");
        assertEquals("Giỏ hàng đang trống", driver.findElement(By.cssSelector(".empty-state h2")).getText());
    }

    private void fill(WebElement form, String name, String value) {
        WebElement e = form.findElement(By.name(name));
        e.clear();
        e.sendKeys(value);
    }
}
