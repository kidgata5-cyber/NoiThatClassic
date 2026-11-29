package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn danh mục sản phẩm. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class CategoryDAO {
    private CategoryDAO() {}

    public static int deleteIfEmpty(Connection connection, int categoryId) throws SQLException {
        return Db.update(connection, "DELETE dbo.DanhMuc WHERE maDanhMuc=? AND NOT EXISTS(SELECT 1 FROM dbo.SanPham WHERE maDanhMuc=?)", categoryId, categoryId);
    }

    public static int insert(Connection connection, String name) throws SQLException {
        return Db.update(connection, "INSERT dbo.DanhMuc(tenDanhMuc) VALUES(?)", name);
    }

    public static int update(Connection connection, String name, int categoryId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.DanhMuc SET tenDanhMuc=? WHERE maDanhMuc=?", name, categoryId);
    }

    public static List<Map<String, Object>> listWithCounts() throws SQLException {
        return Db.rows("SELECT d.*, (SELECT COUNT(*) FROM dbo.SanPham s WHERE s.maDanhMuc=d.maDanhMuc AND s.dangBan=1) AS soSanPham FROM dbo.DanhMuc d ORDER BY d.tenDanhMuc");
    }
}
