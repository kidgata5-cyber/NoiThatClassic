package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn hồ sơ khách hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class CustomerDAO {
    private CustomerDAO() {}

    public static int insert(Connection connection, int accountId, String name, String phone) throws SQLException {
        return Db.insert(connection, "INSERT dbo.KhachHang(maTaiKhoan,hoTenKH,sdtKH) VALUES(?,?,?)", accountId, name, phone);
    }

    public static int updateById(Connection connection, String name, String phone, int customerId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.KhachHang SET hoTenKH=?,sdtKH=? WHERE maKhachHang=?", name, phone, customerId);
    }

    public static List<Map<String, Object>> lockById(Connection connection, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT maKhachHang FROM dbo.KhachHang WITH(UPDLOCK,HOLDLOCK) WHERE maKhachHang=?", customerId);
    }

    public static int updateByAccountId(Connection connection, String name, String phone, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.KhachHang SET hoTenKH=?,sdtKH=? WHERE maTaiKhoan=?", name, phone, accountId);
    }

    public static List<Map<String, Object>> findAll() throws SQLException {
        return Db.rows("SELECT k.*,t.tenDangNhap,t.email,t.trangThaiTaiKhoan FROM dbo.KhachHang k JOIN dbo.TaiKhoan t ON t.maTaiKhoan=k.maTaiKhoan ORDER BY k.maKhachHang DESC");
    }
}
