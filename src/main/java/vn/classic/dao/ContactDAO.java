package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn liên hệ và nội dung trả lời. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class ContactDAO {
    private ContactDAO() {}

    public static int insert(String name, String email, String content) throws SQLException {
        return Db.update("INSERT dbo.LienHe(hoTen,email,noiDung) VALUES(?,?,?)", name, email, content);
    }

    public static List<Map<String, Object>> findAll() throws SQLException {
        return Db.rows("SELECT * FROM dbo.LienHe ORDER BY maLienHe DESC");
    }

    public static int reply(String reply, int employeeId, int messageId) throws SQLException {
        return Db.update("UPDATE dbo.LienHe SET traLoi=?,maNhanVien=? WHERE maLienHe=?", reply, employeeId, messageId);
    }
}
