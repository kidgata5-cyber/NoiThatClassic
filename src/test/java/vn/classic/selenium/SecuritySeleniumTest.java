package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

/** Kiểm thử phân quyền truy cập khu vực quản lý. */
@Tag("ui")
@EnabledIfSystemProperty(named = "classic.selenium", matches = "true")
class SecuritySeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("TC-SEC-002 - Khách hàng không được truy cập trang quản lý kho")
    void customerCannotOpenManagerPage() {
        loginAsCustomer();
        open("/manager/inventory");
        assertTrue(driver.getTitle().contains("Thông báo"));
        assertTrue(driver.findElement(By.cssSelector("p[role='alert']")).getText().contains("không có quyền"));
        assertTrue(driver.findElements(By.cssSelector("table")).isEmpty());
        assertTrue(driver.findElements(By.cssSelector("form[method='post']")).isEmpty());
    }
}
