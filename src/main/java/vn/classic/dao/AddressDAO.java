package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn địa chỉ giao hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class AddressDAO {
    private AddressDAO() {}

    public static List<Map<String, Object>> findOwned(Connection connection, int addressId, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT maDiaChi FROM dbo.DiaChi WHERE maDiaChi=? AND maKhachHang=?", addressId, customerId);
    }

    public static int deleteOwned(Connection connection, int addressId, int customerId) throws SQLException {
        return Db.update(connection, "DELETE dbo.DiaChi WHERE maDiaChi=? AND maKhachHang=?", addressId, customerId);
    }

    public static List<Map<String, Object>> findDefault(Connection connection, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT 1 FROM dbo.DiaChi WHERE maKhachHang=? AND macDinh=1", customerId);
    }

    public static int setFirstAsDefault(Connection connection, int customerId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.DiaChi SET macDinh=1 WHERE maDiaChi=(SELECT MIN(maDiaChi) FROM dbo.DiaChi WHERE maKhachHang=?)", customerId);
    }

    public static List<Map<String, Object>> findAny(Connection connection, int customerId) throws SQLException {
        return Db.rows(connection, "SELECT 1 FROM dbo.DiaChi WHERE maKhachHang=?", customerId);
    }

    public static int clearDefault(Connection connection, int customerId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.DiaChi SET macDinh=0 WHERE maKhachHang=?", customerId);
    }

    public static int insert(Connection connection, int customerId, String address, boolean primary) throws SQLException {
        return Db.update(connection, "INSERT dbo.DiaChi(maKhachHang,diaChiChiTiet,macDinh) VALUES(?,?,?)", customerId, address, primary);
    }

    public static int updateOwned(Connection connection, String address, boolean primary, int addressId, int customerId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.DiaChi SET diaChiChiTiet=?,macDinh=? WHERE maDiaChi=? AND maKhachHang=?", address, primary, addressId, customerId);
    }

    public static List<Map<String, Object>> listForCheckout(int customerId) throws SQLException {
        return Db.rows("SELECT * FROM dbo.DiaChi WHERE maKhachHang=? ORDER BY macDinh DESC", customerId);
    }

    public static List<Map<String, Object>> findAll(int customerId) throws SQLException {
        return Db.rows("SELECT * FROM dbo.DiaChi WHERE maKhachHang=? ORDER BY macDinh DESC,maDiaChi", customerId);
    }
}
