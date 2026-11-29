package vn.classic.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/** Y4 - CRUD giao diện quản lý danh mục: Create, Read, Update, Delete. */
@Tag("ui")
@EnabledIfSystemProperty(named = "classic.selenium", matches = "true")
class CategoryCrudSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("TC-CAT-CRUD-001 - CRUD danh mục: thêm, xem, sửa và xóa")
    void categoryCrud() {
        loginAsManager();
        open("/manager/categories");

        String suffix = Long.toString(System.currentTimeMillis());
        String originalName = "Selenium_Test_" + suffix.substring(suffix.length() - 8);
        String updatedName = originalName + "_Updated";

        // CREATE: tạo danh mục mới bằng form đầu trang.
        WebElement createForm = visible(By.cssSelector("form.panel.filter-bar"));
        WebElement createName = createForm.findElement(By.name("name"));
        createName.clear();
        createName.sendKeys(originalName);
        submitWithEnter(createName);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".table-wrap"), originalName));

        // READ: xác nhận danh mục mới xuất hiện trong bảng.
        WebElement row = findCategoryRow(originalName);
        assertNotNull(row, "Danh mục vừa tạo phải xuất hiện trong danh sách.");

        // UPDATE: đổi tên danh mục vừa tạo.
        row = findCategoryRow(originalName);
        WebElement editName = row.findElement(By.cssSelector("input[name='name']"));
        editName.clear();
        editName.sendKeys(updatedName);
        submitWithEnter(editName);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".table-wrap"), updatedName));
        assertNotNull(findCategoryRow(updatedName), "Tên danh mục phải được cập nhật.");

        // DELETE: xóa chính danh mục do test tạo ra, không đụng dữ liệu có sẵn.
        row = findCategoryRow(updatedName);
        assertNotNull(row, "Không tìm thấy dòng danh mục cần xóa: " + updatedName);
        WebElement deleteButton = row.findElement(By.cssSelector("button[name='action'][value='delete']"));
        clickDeleteSafely(deleteButton);

        try {
            Alert confirmDialog = wait.until(ExpectedConditions.alertIsPresent());
            confirmDialog.accept();
        } catch (TimeoutException ignored) {
            // Tiếp tục nếu trình duyệt/ứng dụng không bật confirm.
        }

        wait.until(d -> findCategoryRow(updatedName) == null);
        assertNull(findCategoryRow(updatedName), "Danh mục test phải được xóa khỏi danh sách.");
    }

    private void clickDeleteSafely(WebElement button) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", button);
        wait.until(ExpectedConditions.elementToBeClickable(button));
        try {
            button.click();
        } catch (ElementClickInterceptedException e) {
            js.executeScript("arguments[0].click();", button);
        }
    }

    private WebElement findCategoryRow(String categoryName) {
        try {
            for (WebElement row : driver.findElements(By.cssSelector(".table-wrap tbody tr"))) {
                try {
                    for (WebElement input : row.findElements(By.cssSelector("input[name='name']"))) {
                        if (categoryName.equals(input.getAttribute("value"))) {
                            return row;
                        }
                    }
                    if (row.getText().contains(categoryName)) {
                        return row;
                    }
                } catch (StaleElementReferenceException ignored) {
                    // Bỏ qua dòng vừa bị re-render trong lúc duyệt.
                }
            }
        } catch (StaleElementReferenceException ignored) {
            return null;
        }
        return null;
    }
}