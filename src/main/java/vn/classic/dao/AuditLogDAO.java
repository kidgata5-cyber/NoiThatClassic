package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn nhật ký hoạt động. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class AuditLogDAO {
    private AuditLogDAO() {}

    public static int insert(Connection connection, Integer actorId, String action, String detail) throws SQLException {
        return Db.update(connection, "INSERT dbo.NhatKy(maTaiKhoan,hanhDong,chiTiet) VALUES(?,?,?)", actorId, action, detail);
    }

    public static List<Map<String, Object>> findRecent() throws SQLException {
        return Db.rows("SELECT TOP 300 n.*,t.tenDangNhap FROM dbo.NhatKy n LEFT JOIN dbo.TaiKhoan t ON t.maTaiKhoan=n.maTaiKhoan ORDER BY maNhatKy DESC");
    }
}
