package vn.classic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import vn.classic.security.Password;
import static org.junit.jupiter.api.Assertions.*;

@Tag("smoke")
class PasswordTest {
    @Test
    @DisplayName("TC-AUTH-001 / TC-AUTH-007 / TC-AUTH-008 · Kiểm tra băm mật khẩu có salt và từ chối mật khẩu sai/lỗi")
    void saltedHashesVerifyAndRejectTampering() {
        String a=Password.hash("123456"),b=Password.hash("123456");
        assertNotEquals(a,b);
        assertTrue(Password.matches("123456",a));
        assertFalse(Password.matches("123457",a));
        assertFalse(Password.matches("123456","!CHUA_CAU_HINH_MAT_KHAU!"));
        assertFalse(Password.matches("123456","pbkdf2$999999999999$x$x"));
    }
}