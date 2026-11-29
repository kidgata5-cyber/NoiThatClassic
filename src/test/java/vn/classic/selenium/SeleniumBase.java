package vn.classic.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/** Lớp nền dùng chung cho toàn bộ Selenium test của NoiThatClassic. */
@ExtendWith(SeleniumBase.ScreenshotOnFailure.class)
abstract class SeleniumBase {
    static final String BASE = System.getProperty(
            "selenium.baseUrl", "http://localhost:8080/NoiThatClassic").replaceAll("/+$", "");
    static final String CUSTOMER_USER = System.getProperty("selenium.user", "khachhang");
    static final String CUSTOMER_PASS = System.getProperty("selenium.pass", "123456");
    static final String MANAGER_USER = System.getProperty("selenium.manager.user", "");
    static final String MANAGER_PASS = System.getProperty("selenium.manager.pass", "");

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("selenium.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        // Tắt Password Manager và cảnh báo "mật khẩu bị lộ" của Chrome.
        // Hộp thoại này chặn gõ phím/click trên trang nên làm test timeout.
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments(
                "--window-size=1440,1100",
                "--lang=vi-VN",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--incognito",               // chế độ ẩn danh: Chrome không kiểm tra mật khẩu bị lộ
                "--no-first-run",
                "--no-default-browser-check"
        );
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) driver.quit();
    }

    void open(String path) {
        driver.get(BASE + path);
        wait.until(d -> ((org.openqa.selenium.JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    WebElement field(String name) {
        return visible(By.cssSelector("form.stack [name='" + name + "']"));
    }

    void type(String name, String value) {
        WebElement element = field(name);
        element.clear();
        element.sendKeys(value);
    }

    /** Gửi form bằng Enter trên trường cuối; tránh click nút bị sticky/header che. */
    void submitWithEnter(WebElement input) {
        String value = input.getDomProperty("value");
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Ô nhập đang trống trước khi gửi form: ký tự gõ vào không được trang nhận. "
                    + "Thường do hộp thoại của Chrome (ví dụ 'mật khẩu bị lộ') đang chặn thao tác.");
        }
        input.sendKeys(Keys.ENTER);
    }

    /** Click theo thao tác người dùng sau khi cuộn phần tử vào giữa viewport. */
    void clickVisible(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    String notice() {
        return visible(By.cssSelector(".notice, [role='status']")).getText();
    }

    void login(String username, String password, String role) {
        open("/login?role=" + role);
        type("username", username);
        WebElement passwordField = field("password");
        passwordField.sendKeys(password);
        submitWithEnter(passwordField);
    }

    void loginAsCustomer() {
        login(CUSTOMER_USER, CUSTOMER_PASS, "customer");
        wait.until(ExpectedConditions.urlContains("/account"));
    }

    void loginAsManager() {
        if (MANAGER_USER.isBlank() || MANAGER_PASS.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình tài khoản quản lý. Hãy thêm -Dselenium.manager.user và -Dselenium.manager.pass vào VM arguments.");
        }
        login(MANAGER_USER, MANAGER_PASS, "manager");
        wait.until(ExpectedConditions.urlContains("/manager"));
    }

    void logout() {
        WebElement button = visible(By.cssSelector("form[action$='/logout'] button"));
        clickVisible(button);
        wait.until(ExpectedConditions.urlContains("/home"));
    }

    static class ScreenshotOnFailure implements TestExecutionExceptionHandler {
        @Override
        public void handleTestExecutionException(ExtensionContext context, Throwable error) throws Throwable {
            context.getTestInstance().ifPresent(instance -> {
                if (instance instanceof SeleniumBase test && test.driver instanceof TakesScreenshot screenshot) {
                    try {
                        Path folder = Path.of("target", "selenium-screenshots");
                        Files.createDirectories(folder);
                        String name = context.getRequiredTestMethod().getName();
                        Files.write(folder.resolve(name + ".png"), screenshot.getScreenshotAs(OutputType.BYTES));
                        // Ghi thêm URL và HTML lúc lỗi để biết trang đang đứng ở đâu.
                        Files.writeString(folder.resolve(name + ".txt"),
                                "URL: " + test.driver.getCurrentUrl() + "\nTITLE: " + test.driver.getTitle()
                                        + "\n\n" + test.driver.getPageSource());
                    } catch (Exception ignored) {
                        // Không che mất lỗi gốc chỉ vì không lưu được screenshot.
                    }
                }
            });
            throw error;
        }
    }
}