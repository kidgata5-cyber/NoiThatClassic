package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;

/** Truy vấn báo cáo doanh thu và lợi nhuận. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class RevenueDAO {
    private RevenueDAO() {}

    public static Map<String, Object> summary(LocalDate start, LocalDate end) throws SQLException {
        return Db.one("""
            SELECT COUNT(DISTINCT d.maDonHang) AS soDon,
                COALESCE(SUM(ct.soLuongDat*ct.donGiaLucDat),0) AS doanhThuGop,
                COALESCE(SUM(CASE WHEN r.maYeuCau IS NOT NULL THEN ct.soLuongDat*ct.donGiaLucDat ELSE 0 END),0) AS hoanTra,
                COALESCE(SUM(CASE WHEN r.maYeuCau IS NULL THEN ct.soLuongDat*ct.donGiaLucDat ELSE 0 END),0) AS doanhThu,
                COALESCE(SUM(CASE WHEN r.maYeuCau IS NULL AND ct.giaVonLucDat IS NOT NULL
                                 THEN ct.soLuongDat*(ct.donGiaLucDat-ct.giaVonLucDat) ELSE 0 END),0) AS loiNhuan,
                COUNT(CASE WHEN r.maYeuCau IS NULL AND ct.giaVonLucDat IS NULL THEN 1 END) AS thieuGiaVon
            FROM dbo.DonHang d JOIN dbo.ChiTietDonHang ct ON ct.maDonHang=d.maDonHang
            LEFT JOIN dbo.YeuCauDoiTra r ON r.maCTDonHang=ct.maCTDonHang AND r.trangThaiXuLy='DA_DUYET'
            WHERE d.trangThaiDon='DA_GIAO' AND d.trangThaiThanhToan='DA_THANH_TOAN'
              AND d.ngayDat>=? AND d.ngayDat<DATEADD(day,1,CONVERT(date,?))
            """, start, end);
    }

    public static List<Map<String, Object>> salesByDate(LocalDate start, LocalDate end) throws SQLException {
        return Db.rows("""
            SELECT CONVERT(date,d.ngayDat) AS ngay,COUNT(DISTINCT d.maDonHang) AS soDon,
              SUM(CASE WHEN r.maYeuCau IS NULL THEN ct.soLuongDat*ct.donGiaLucDat ELSE 0 END) AS doanhThu
            FROM dbo.DonHang d JOIN dbo.ChiTietDonHang ct ON ct.maDonHang=d.maDonHang
            LEFT JOIN dbo.YeuCauDoiTra r ON r.maCTDonHang=ct.maCTDonHang AND r.trangThaiXuLy='DA_DUYET'
            WHERE d.trangThaiDon='DA_GIAO' AND d.trangThaiThanhToan='DA_THANH_TOAN'
              AND d.ngayDat>=? AND d.ngayDat<DATEADD(day,1,CONVERT(date,?))
            GROUP BY CONVERT(date,d.ngayDat) ORDER BY ngay DESC
            """, start, end);
    }

    public static Map<String, Object> counts() throws SQLException {
        return Db.one("SELECT (SELECT COUNT(*) FROM dbo.SanPham WHERE dangBan=1) AS sanPham,(SELECT COUNT(*) FROM dbo.DonHang WHERE trangThaiDon='CHO_XAC_NHAN') AS choXuLy,(SELECT COUNT(*) FROM dbo.SanPham WHERE soLuongTon<5) AS sapHet");
    }
}
