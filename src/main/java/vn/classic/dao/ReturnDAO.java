package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn yêu cầu đổi trả. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class ReturnDAO {
    private ReturnDAO() {}

    public static List<Map<String, Object>> listForCustomer(Integer customerId) throws SQLException {
        return Db.rows("""
            SELECT r.*,ct.maDonHang,ct.maSanPham,ct.soLuongDat,s.tenSanPham,k.hoTenKH
            FROM dbo.YeuCauDoiTra r JOIN dbo.ChiTietDonHang ct ON ct.maCTDonHang=r.maCTDonHang
            JOIN dbo.DonHang d ON d.maDonHang=ct.maDonHang JOIN dbo.KhachHang k ON k.maKhachHang=d.maKhachHang
            JOIN dbo.SanPham s ON s.maSanPham=ct.maSanPham
            WHERE (? IS NULL OR d.maKhachHang=?) ORDER BY r.maYeuCau DESC
            """, customerId, customerId);
    }

    public static List<Map<String, Object>> lockById(Connection connection, int requestId) throws SQLException {
        return Db.rows(connection, """
            SELECT r.*,ct.maSanPham,ct.soLuongDat FROM dbo.YeuCauDoiTra r WITH(UPDLOCK,HOLDLOCK)
            JOIN dbo.ChiTietDonHang ct ON ct.maCTDonHang=r.maCTDonHang WHERE maYeuCau=?
            """, requestId);
    }

    public static int updateStatus(Connection connection, String status, int requestId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.YeuCauDoiTra SET trangThaiXuLy=? WHERE maYeuCau=?", status, requestId);
    }

    public static List<Map<String, Object>> lockDeliveredPurchase(Connection connection, int orderLineId, int customerId) throws SQLException {
        return Db.rows(connection, """
            SELECT d.maDonHang FROM dbo.DonHang d WITH(UPDLOCK,HOLDLOCK)
            JOIN dbo.ChiTietDonHang ct ON ct.maDonHang=d.maDonHang
            WHERE ct.maCTDonHang=? AND d.maKhachHang=? AND d.trangThaiDon='DA_GIAO'
            """, orderLineId, customerId);
    }

    public static List<Map<String, Object>> findByOrderLine(Connection connection, int orderLineId) throws SQLException {
        return Db.rows(connection, "SELECT 1 FROM dbo.YeuCauDoiTra WHERE maCTDonHang=?", orderLineId);
    }

    public static int insert(Connection connection, int orderLineId, String reason) throws SQLException {
        return Db.update(connection, "INSERT dbo.YeuCauDoiTra(maCTDonHang,lyDo,trangThaiXuLy) VALUES(?,?,'CHO_XU_LY')", orderLineId, reason);
    }
}
