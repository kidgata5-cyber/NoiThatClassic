package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Truy vấn sản phẩm, giá bán và số lượng tồn. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class ProductDAO {
    private ProductDAO() {}

    public static int insert(Connection connection, String name, int categoryId, BigDecimal price, String description, boolean active, String photo) throws SQLException {
        return Db.update(connection, "INSERT dbo.SanPham(tenSanPham,maDanhMuc,giaBan,moTa,dangBan,hinhAnh) VALUES(?,?,?,?,?,?)", name, categoryId, price, description, active, photo);
    }

    public static int update(Connection connection, String name, int categoryId, BigDecimal price, String description, boolean active, String photo, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.SanPham SET tenSanPham=?,maDanhMuc=?,giaBan=?,moTa=?,dangBan=?,hinhAnh=? WHERE maSanPham=?", name, categoryId, price, description, active, photo, productId);
    }

    public static List<Map<String, Object>> lockById(Connection connection, int productId) throws SQLException {
        return Db.rows(connection, "SELECT * FROM dbo.SanPham WITH(UPDLOCK,HOLDLOCK) WHERE maSanPham=?", productId);
    }

    public static int updateStockAndCost(Connection connection, long stock, BigDecimal cost, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.SanPham SET soLuongTon=?,giaVon=? WHERE maSanPham=?", stock, cost, productId);
    }

    public static int updateStock(Connection connection, long stock, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.SanPham SET soLuongTon=? WHERE maSanPham=?", stock, productId);
    }

    public static List<Map<String, Object>> lockStock(Connection connection, int productId) throws SQLException {
        return Db.rows(connection, "SELECT soLuongTon FROM dbo.SanPham WITH(UPDLOCK,HOLDLOCK) WHERE maSanPham=?", productId);
    }

    public static int increaseStock(Connection connection, int quantity, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.SanPham SET soLuongTon=soLuongTon+? WHERE maSanPham=?", quantity, productId);
    }

    public static List<Map<String, Object>> findAvailableStock(Connection connection, int productId) throws SQLException {
        return Db.rows(connection, "SELECT soLuongTon FROM dbo.SanPham WHERE maSanPham=? AND dangBan=1", productId);
    }

    public static int decreaseStock(Connection connection, int quantity, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.SanPham SET soLuongTon=soLuongTon-? WHERE maSanPham=?", quantity, productId);
    }

    public static List<Map<String, Object>> search(String search, int categoryId, BigDecimal min, BigDecimal max, String sort) throws SQLException {
        String order = switch (sort) {
            case "price-asc" -> "s.giaBan ASC,s.maSanPham";
            case "price-desc" -> "s.giaBan DESC,s.maSanPham";
            case "name" -> "s.tenSanPham,s.maSanPham";
            default -> "s.maSanPham DESC";
        };
        return Db.rows("""
            SELECT s.*,d.tenDanhMuc FROM dbo.SanPham s JOIN dbo.DanhMuc d ON d.maDanhMuc=s.maDanhMuc
            WHERE s.dangBan=1 AND (CHARINDEX(?,s.tenSanPham)>0 OR ?='')
              AND (?=0 OR s.maDanhMuc=?) AND s.giaBan BETWEEN ? AND ?
            ORDER BY
            """ + order, search, search, categoryId, categoryId, min, max);
    }

    public static List<Map<String, Object>> findAllByName() throws SQLException {
        return Db.rows("SELECT * FROM dbo.SanPham ORDER BY tenSanPham");
    }

    public static Map<String, Object> findPublicById(int productId) throws SQLException {
        return Db.one("SELECT s.*,d.tenDanhMuc FROM dbo.SanPham s JOIN dbo.DanhMuc d ON d.maDanhMuc=s.maDanhMuc WHERE s.maSanPham=? AND s.dangBan=1", productId);
    }

    public static List<Map<String, Object>> findAllForManagement() throws SQLException {
        return Db.rows("SELECT s.*,d.tenDanhMuc FROM dbo.SanPham s JOIN dbo.DanhMuc d ON d.maDanhMuc=s.maDanhMuc ORDER BY s.maSanPham DESC");
    }

    public static Map<String, Object> findById(int productId) throws SQLException {
        return Db.one("SELECT * FROM dbo.SanPham WHERE maSanPham=?", productId);
    }

    public static List<Map<String, Object>> searchStock(String search) throws SQLException {
        return Db.rows("SELECT * FROM dbo.SanPham WHERE CHARINDEX(?,tenSanPham)>0 OR ?='' ORDER BY tenSanPham", search, search);
    }
}
