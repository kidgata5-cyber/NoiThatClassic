package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/** Các kịch bản đăng ký, đăng nhập, phân quyền đăng nhập và đăng xuất. */
@Tag("ui")
@EnabledIfSystemProperty(named = "classic.selenium", matches = "true")
class AuthSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("TC-AUTH-001 - Đăng ký khách hàng hợp lệ và đăng nhập được")
    void registerThenLoginWithNewAccount() {
        String suffix = Long.toString(System.currentTimeMillis());
        String username = "auto_" + suffix.substring(suffix.length() - 10);

        open("/register");
        type("name", "Nguyen An Selenium");
        type("email", username + "@example.com");
        type("phone", "09" + String.format("%08d", System.currentTimeMillis() % 100_000_000));
        type("username", username);
        type("password", "Abc123");
        WebElement confirm = field("confirm");
        confirm.sendKeys("Abc123");
        submitWithEnter(confirm);

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(notice().contains("Đăng ký thành công"));

        login(username, "Abc123", "customer");
        wait.until(ExpectedConditions.urlContains("/account"));
        assertTrue(driver.findElement(By.cssSelector(".user-link")).getText().contains("Nguyen An Selenium"));
    }

    @Test
    @DisplayName("TC-AUTH-008 - Đăng nhập với mật khẩu sai")
    void loginWithWrongPassword() {
        login(CUSTOMER_USER, CUSTOMER_PASS + "_sai", "customer");
        assertTrue(notice().contains("chưa đúng"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(driver.findElements(By.cssSelector(".user-link")).isEmpty());
        assertEquals(1, driver.findElements(By.cssSelector(".login-link")).size());
    }

    @Test
    @DisplayName("TC-AUTH-010 - Chọn sai nhóm quyền khi đăng nhập")
    void loginWithWrongRoleTab() {
        login(CUSTOMER_USER, CUSTOMER_PASS, "staff");
        assertTrue(notice().contains("nhóm quyền khác"));
        assertTrue(driver.findElements(By.cssSelector(".user-link")).isEmpty());
    }

    @Test
    @DisplayName("TC-AUTH-011 - Đăng xuất và chặn truy cập trang cần đăng nhập")
    void logoutEndsSession() {
        loginAsCustomer();
        assertEquals(1, driver.findElements(By.cssSelector(".sidebar")).size());
        logout();
        open("/account");
        wait.until(ExpectedConditions.urlContains("/login"));
        assertEquals("Đăng nhập.", driver.findElement(By.cssSelector(".auth-panel h1")).getText());
        assertTrue(driver.findElements(By.cssSelector(".sidebar")).isEmpty());
    }
}
