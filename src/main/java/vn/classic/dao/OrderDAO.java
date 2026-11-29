package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

/** Truy vấn đơn hàng và chi tiết đơn hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class OrderDAO {
    private OrderDAO() {}

    public static List<Map<String, Object>> findCustomerCheckout(Connection connection, String key, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT maDonHang FROM dbo.DonHang WHERE khoaDatHang=? AND maKhachHang=?", key, customerId);
    }

    public static List<Map<String, Object>> findStaffCheckout(Connection connection, String key, int employeeId) throws SQLException {
        return Db.rows(connection, "SELECT maDonHang FROM dbo.DonHang WHERE khoaDatHang=? AND maNhanVien=?", key, employeeId);
    }

    public static int insert(Connection connection, int customerId, Integer employeeId, String key, String recipient, String phone, String address) throws SQLException {
        return Db.insert(connection, """
            INSERT dbo.DonHang(maKhachHang,maNhanVien,khoaDatHang,trangThaiDon,tenNguoiNhan,sdtNguoiNhan,diaChiGiao,
                              phuongThucThanhToan,trangThaiThanhToan,maCoSo)
            VALUES(?,?,?,'CHO_XAC_NHAN',?,?,?,'COD','CHUA_THANH_TOAN',
                   (SELECT maCoSo FROM dbo.HoSoNhanVien WHERE maTaiKhoan=?))
            """, customerId, employeeId, key, recipient, phone, address, employeeId);
    }

    public static int insertLine(Connection connection, int orderId, int productId, int quantity, BigDecimal price, BigDecimal cost) throws SQLException {
        return Db.update(connection, "INSERT dbo.ChiTietDonHang(maDonHang,maSanPham,soLuongDat,donGiaLucDat,giaVonLucDat) VALUES(?,?,?,?,?)", orderId, productId, quantity, price, cost);
    }

    public static List<Map<String, Object>> list(Integer customerId, String status, String search) throws SQLException {
        return Db.rows("""
            SELECT d.*,k.hoTenKH,COALESCE(SUM(ct.soLuongDat*ct.donGiaLucDat),0) AS tongTien
            FROM dbo.DonHang d JOIN dbo.KhachHang k ON k.maKhachHang=d.maKhachHang
            LEFT JOIN dbo.ChiTietDonHang ct ON ct.maDonHang=d.maDonHang
            WHERE (? IS NULL OR d.maKhachHang=?) AND (?='' OR d.trangThaiDon=?)
              AND (?='' OR CHARINDEX(?,d.tenNguoiNhan)>0 OR CONVERT(varchar,d.maDonHang)=?)
            GROUP BY d.maDonHang,d.maKhachHang,d.maNhanVien,d.ngayDat,d.trangThaiDon,d.tenNguoiNhan,d.sdtNguoiNhan,
                     d.diaChiGiao,d.phuongThucThanhToan,d.trangThaiThanhToan,d.khoaDatHang,d.maCoSo,k.hoTenKH
            ORDER BY d.maDonHang DESC
            """, customerId, customerId, status, status, search, search, search);
    }

    public static Map<String, Object> findDetail(int orderId, Integer customerId) throws SQLException {
        return Db.one("SELECT d.*,t.hoTen AS tenNhanVien FROM dbo.DonHang d LEFT JOIN dbo.TaiKhoan t ON t.maTaiKhoan=d.maNhanVien WHERE maDonHang=? AND (? IS NULL OR maKhachHang=?)", orderId, customerId, customerId);
    }

    public static List<Map<String, Object>> listLines(int orderId) throws SQLException {
        return Db.rows("""
            SELECT ct.*,s.tenSanPham,s.hinhAnh,ct.soLuongDat*ct.donGiaLucDat AS thanhTien,
                   (SELECT COUNT(*) FROM dbo.YeuCauDoiTra r WHERE r.maCTDonHang=ct.maCTDonHang) AS daYeuCau
            FROM dbo.ChiTietDonHang ct JOIN dbo.SanPham s ON s.maSanPham=ct.maSanPham WHERE ct.maDonHang=?
            ORDER BY ct.maSanPham
            """, orderId);
    }

    public static List<Map<String, Object>> lockById(Connection connection, int orderId) throws SQLException {
        return Db.rows(connection, "SELECT * FROM dbo.DonHang WITH(UPDLOCK,HOLDLOCK) WHERE maDonHang=?", orderId);
    }

    public static List<Map<String, Object>> listStockLines(Connection connection, int orderId) throws SQLException {
        return Db.rows(connection, "SELECT maSanPham,soLuongDat FROM dbo.ChiTietDonHang WHERE maDonHang=? ORDER BY maSanPham", orderId);
    }

    public static int updateStatus(Connection connection, String status, Integer employeeId, int orderId) throws SQLException {
        return Db.update(connection, """
            UPDATE dbo.DonHang SET trangThaiDon=?,maNhanVien=COALESCE(maNhanVien,?),
            trangThaiThanhToan=CASE WHEN ?='DA_GIAO' THEN 'DA_THANH_TOAN' ELSE trangThaiThanhToan END WHERE maDonHang=?
            """, status, employeeId, status, orderId);
    }

    public static Map<String, Object> findByCheckoutKey(String key) throws SQLException {
        return Db.one("SELECT maDonHang FROM dbo.DonHang WHERE khoaDatHang=?", key);
    }

    public static List<Map<String, Object>> purchaseHistory(int customerId) throws SQLException {
        return Db.rows("""
            SELECT ct.*,s.tenSanPham,d.ngayDat,(SELECT COUNT(*) FROM dbo.YeuCauDoiTra r WHERE r.maCTDonHang=ct.maCTDonHang) AS daYeuCau
            FROM dbo.ChiTietDonHang ct JOIN dbo.DonHang d ON d.maDonHang=ct.maDonHang
            JOIN dbo.SanPham s ON s.maSanPham=ct.maSanPham
            WHERE d.maKhachHang=? AND d.trangThaiDon='DA_GIAO' ORDER BY d.ngayDat DESC
            """, customerId);
    }
}
