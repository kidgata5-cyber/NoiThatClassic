package vn.classic;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import vn.classic.web.Form;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị (chỉ JUnit, không cần trình duyệt, Tomcat hay SQL Server) cho các quy tắc nhập liệu trong
 * vn.classic.web.Form. Mỗi test đối chiếu với Test Case ID trong workbook Y2. Chạy cùng build thường: mvnw.cmd test
 */
@Tag("smoke")
class FormValidationTest {

    /** Tạo Form giả lập một request chỉ có đúng một tham số. */
    private static Form form(String name, String value) {
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
            HttpServletRequest.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class},
            (proxy, method, args) -> method.getName().equals("getParameter") && name.equals(args[0]) ? value : null);
        return new Form(request);
    }

    /** Thực thi action và trả về true nếu Form chấp nhận, false nếu từ chối bằng IllegalArgumentException. */
    private static boolean accepts(Runnable action) {
        try { action.run(); return true; }
        catch (IllegalArgumentException e) { return false; }
    }

    @ParameterizedTest(name = "mật khẩu {0} ký tự → hợp lệ = {1}")
    @CsvSource({"5,false", "6,true", "128,true", "129,false"})
    @DisplayName("TC-AUTH-005 · Mật khẩu phải từ 6 đến 128 ký tự (biên 5/6 và 128/129)")
    void passwordLengthBoundary(int length, boolean valid) {
        Form f = form("password", "a".repeat(length));
        assertEquals(valid, accepts(() -> f.password("password")));
    }

    @Test
    @DisplayName("TC-AUTH-005 · Thiếu tham số mật khẩu bị từ chối")
    void missingPasswordRejected() {
        assertThrows(IllegalArgumentException.class, () -> form("other", "x").password("password"));
    }

    @ParameterizedTest(name = "bỏ trống [{0}] bị từ chối")
    @ValueSource(strings = {"", "   "})
    @DisplayName("TC-AUTH-002 / TC-MGMT-002 · Trường bắt buộc để trống bị từ chối")
    void blankRequiredFieldRejected(String value) {
        assertThrows(IllegalArgumentException.class, () -> form("username", value).required("username", 100));
    }

    @Test
    @DisplayName("TC-AUTH-002 · Trường bắt buộc: giá trị hợp lệ được cắt khoảng trắng hai đầu; quá độ dài tối đa bị từ chối")
    void requiredFieldTrimAndMaxLength() {
        assertEquals("an", form("username", "  an  ").required("username", 100));
        assertEquals(100, form("username", "a".repeat(100)).required("username", 100).length());
        assertThrows(IllegalArgumentException.class, () -> form("username", "a".repeat(101)).required("username", 100));
    }

    @ParameterizedTest(name = "phone {0} → hợp lệ = {1}")
    @CsvSource({
        "0901234567,true", "09012AB567,false", "12345678,false", "123456789,true",
        "+84901234567,true", "123456789012345,true", "1234567890123456,false", "090 123 4567,false"})
    @DisplayName("TC-PROFILE-002 · Số điện thoại gồm 9–15 chữ số hoặc dấu +")
    void phoneRules(String phone, boolean valid) {
        Form f = form("phone", phone);
        assertEquals(valid, accepts(f::phone));
    }

    @ParameterizedTest(name = "email {0} → hợp lệ = {1}")
    @CsvSource({"an@example.com,true", "an@example,false", "an.example.com,false", "@example.com,false", "an@.com,false"})
    @DisplayName("TC-AUTH-001 · Email đúng mẫu cơ bản mới được chấp nhận")
    void emailFormat(String email, boolean valid) {
        Form f = form("email", email);
        assertEquals(valid, accepts(() -> f.email(true)));
    }

    @Test
    @DisplayName("TC-AUTH-001 · Email bắt buộc không được để trống, email tùy chọn được để trống")
    void emailRequiredVersusOptional() {
        assertThrows(IllegalArgumentException.class, () -> form("email", "").email(true));
        assertEquals("", form("email", "").email(false));
    }

    @ParameterizedTest(name = "quantity {0} → hợp lệ = {1}")
    @CsvSource({"0,true", "1,true", "999,true", "1000,false", "-1,false", "abc,false", "1.5,false"})
    @DisplayName("TC-CART-005 · Số lượng giỏ hàng nằm trong 0–999 (biên 999/1000)")
    void cartQuantityBoundary(String quantity, boolean valid) {
        Form f = form("quantity", quantity);
        assertEquals(valid, accepts(() -> f.number("quantity", 1, 0, 999)));
    }

    @Test
    @DisplayName("TC-CART-001 · Không gửi quantity thì dùng giá trị mặc định 1")
    void missingQuantityUsesFallback() {
        assertEquals(1, form("other", "x").number("quantity", 1, 0, 999));
    }

    @ParameterizedTest(name = "quantity {0} → hợp lệ = {1}")
    @CsvSource({"0,true", "1000000,true", "1000001,false", "-1,false"})
    @DisplayName("TC-INV-002 · Số lượng tồn kho nằm trong 0–1.000.000 (biên 1.000.000/1.000.001)")
    void inventoryQuantityBoundary(String quantity, boolean valid) {
        Form f = form("quantity", quantity);
        assertEquals(valid, accepts(() -> f.number("quantity", 0, 0, 1000000)));
    }

    @ParameterizedTest(name = "giá {0} → hợp lệ = {1}")
    @CsvSource({"-1,false", "0,true", "1000.50,true", "1.234,false", "abc,false", "999999999999,true", "1000000000000,false"})
    @DisplayName("TC-CAT-004 · Giá lọc không âm, tối đa 2 chữ số thập phân và không vượt 999.999.999.999")
    void moneyRules(String value, boolean valid) {
        Form f = form("min", value);
        assertEquals(valid, accepts(() -> f.money("min", BigDecimal.ZERO)));
    }

    @Test
    @DisplayName("TC-CAT-001 · Không nhập giá thì dùng giá trị mặc định")
    void missingMoneyUsesFallback() {
        assertEquals(BigDecimal.ZERO, form("other", "x").money("min", BigDecimal.ZERO));
    }

    @ParameterizedTest(name = "id {0} → hợp lệ = {1}")
    @CsvSource({"1,true", "2147483647,true", "0,false", "-5,false", "abc,false"})
    @DisplayName("TC-CAT-006 · Mã sản phẩm phải là số nguyên dương")
    void idMustBePositive(String id, boolean valid) {
        Form f = form("id", id);
        assertEquals(valid, accepts(f::id));
    }
}
