package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn đánh giá sản phẩm. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class ReviewDAO {
    private ReviewDAO() {}

    public static List<Map<String, Object>> findDeliveredPurchase(Connection connection, int customerId, int productId) throws SQLException {
        return Db.rows(connection, """
            SELECT 1 FROM dbo.DonHang d JOIN dbo.ChiTietDonHang ct ON ct.maDonHang=d.maDonHang
            WHERE d.maKhachHang=? AND d.trangThaiDon='DA_GIAO' AND ct.maSanPham=?
            """, customerId, productId);
    }

    public static int update(Connection connection, int stars, String content, int customerId, int productId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.DanhGia SET soSao=?,noiDung=?,ngayDanhGia=SYSDATETIME() WHERE maKhachHang=? AND maSanPham=?", stars, content, customerId, productId);
    }

    public static int insert(Connection connection, int customerId, int productId, int stars, String content) throws SQLException {
        return Db.update(connection, "INSERT dbo.DanhGia(maKhachHang,maSanPham,soSao,noiDung) VALUES(?,?,?,?)", customerId, productId, stars, content);
    }

    public static List<Map<String, Object>> findByProduct(int productId) throws SQLException {
        return Db.rows("SELECT r.*,k.hoTenKH FROM dbo.DanhGia r JOIN dbo.KhachHang k ON k.maKhachHang=r.maKhachHang WHERE r.maSanPham=? ORDER BY r.ngayDanhGia DESC", productId);
    }
}
