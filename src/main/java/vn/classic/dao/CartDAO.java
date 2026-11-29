package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn giỏ hàng và các dòng hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class CartDAO {
    private CartDAO() {}

    public static int insertEmpty(Connection connection, int customerId) throws SQLException {
        return Db.update(connection, "INSERT dbo.GioHang(maKhachHang) VALUES(?)", customerId);
    }

    public static List<Map<String, Object>> listItems(int customerId) throws SQLException {
        return Db.rows("""
            SELECT s.*,d.tenDanhMuc,ct.soLuong,s.giaBan*ct.soLuong AS thanhTien
            FROM dbo.GioHang g JOIN dbo.ChiTietGioHang ct ON ct.maGioHang=g.maGioHang
            JOIN dbo.SanPham s ON s.maSanPham=ct.maSanPham JOIN dbo.DanhMuc d ON d.maDanhMuc=s.maDanhMuc
            WHERE g.maKhachHang=? ORDER BY s.maSanPham
            """, customerId);
    }

    public static List<Map<String, Object>> findByCustomerId(Connection connection, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT maGioHang FROM dbo.GioHang WHERE maKhachHang=?", customerId);
    }

    public static int insert(Connection connection, int customerId) throws SQLException {
        return Db.insert(connection, "INSERT dbo.GioHang(maKhachHang) VALUES(?)", customerId);
    }

    public static List<Map<String, Object>> findLine(Connection connection, int cartId, int productId) throws SQLException {
        return Db.rows(connection, "SELECT soLuong FROM dbo.ChiTietGioHang WHERE maGioHang=? AND maSanPham=?", cartId, productId);
    }

    public static int deleteLine(Connection connection, int cartId, int productId) throws SQLException {
        return Db.update(connection, "DELETE dbo.ChiTietGioHang WHERE maGioHang=? AND maSanPham=?", cartId, productId);
    }

    public static int insertLine(Connection connection, int cartId, int productId, int quantity) throws SQLException {
        return Db.update(connection, "INSERT dbo.ChiTietGioHang(maGioHang,maSanPham,soLuong) VALUES(?,?,?)", cartId, productId, quantity);
    }

    public static int updateLine(Connection connection, int quantity, int cartId, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.ChiTietGioHang SET soLuong=? WHERE maGioHang=? AND maSanPham=?", quantity, cartId, productId);
    }

    public static List<Map<String, Object>> listCheckoutLines(Connection connection, int cartId) throws SQLException {
        return Db.rows(connection, "SELECT maSanPham,soLuong FROM dbo.ChiTietGioHang WHERE maGioHang=? ORDER BY maSanPham", cartId);
    }

    public static int clear(Connection connection, int cartId) throws SQLException {
        return Db.update(connection, "DELETE dbo.ChiTietGioHang WHERE maGioHang=?", cartId);
    }
}
