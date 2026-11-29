package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Truy vấn phiếu nhập và nhật ký biến động kho. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class InventoryDAO {
    private InventoryDAO() {}

    public static int insertReceipt(Connection connection, String note) throws SQLException {
        return Db.insert(connection, "INSERT dbo.PhieuNhap(ghiChu) VALUES(?)", note);
    }

    public static int insertReceiptLine(Connection connection, int receiptId, int productId, int quantity, BigDecimal cost) throws SQLException {
        return Db.update(connection, "INSERT dbo.ChiTietPhieuNhap(maPhieuNhap,maSanPham,soLuongNhap,giaNhap) VALUES(?,?,?,?)", receiptId, productId, quantity, cost);
    }

    public static int insertMovement(Connection connection, int productId, Integer actorId, String type, int delta, int stock, String note) throws SQLException {
        return Db.update(connection, "INSERT dbo.BienDongKho(maSanPham,maTaiKhoan,loai,thayDoi,tonSau,ghiChu) VALUES(?,?,?,?,?,?)", productId, actorId, type, delta, stock, note);
    }

    public static List<Map<String, Object>> findRecentMovements() throws SQLException {
        return Db.rows("SELECT TOP 100 b.*,s.tenSanPham,t.tenDangNhap FROM dbo.BienDongKho b JOIN dbo.SanPham s ON s.maSanPham=b.maSanPham LEFT JOIN dbo.TaiKhoan t ON t.maTaiKhoan=b.maTaiKhoan ORDER BY maBienDong DESC");
    }
}
