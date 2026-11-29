package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Kiểm thử tìm kiếm danh mục sản phẩm trên website. */
@Tag("ui")
@EnabledIfSystemProperty(named = "classic.selenium", matches = "true")
class CatalogSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("TC-CAT-002 - Tìm kiếm sản phẩm theo từ khóa")
    void searchByKeyword() {
        open("/products");
        int total = driver.findElements(By.cssSelector(".product-card")).size();
        assertTrue(total > 0, "Trang sản phẩm cần có dữ liệu để kiểm thử.");

        WebElement keyword = visible(By.cssSelector("form.catalog-filter [name='q']"));
        keyword.clear();
        keyword.sendKeys("bàn");
        // Gửi form bằng Enter để không click nút có thể bị phần tử giao diện che.
        keyword.sendKeys(Keys.ENTER);

        wait.until(d -> d.getCurrentUrl().contains("q="));
        List<WebElement> cards = driver.findElements(By.cssSelector(".product-card"));
        assertFalse(cards.isEmpty(), "Phải có sản phẩm phù hợp từ khóa 'bàn'.");
        assertTrue(cards.stream().anyMatch(card -> card.findElement(By.cssSelector("h3 a"))
                .getText().toLowerCase().contains("bàn")), "Tên ít nhất một sản phẩm phải chứa từ khóa.");
        assertTrue(driver.findElement(By.cssSelector(".catalog-toolbar")).getText().toLowerCase().contains("bàn"));
    }
}
