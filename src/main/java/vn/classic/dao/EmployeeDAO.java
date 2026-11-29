package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;

/** Truy vấn hồ sơ nhân viên. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class EmployeeDAO {
    private EmployeeDAO() {}

    public static int insert(Connection connection, int accountId) throws SQLException {
        return Db.update(connection, "INSERT dbo.HoSoNhanVien(maTaiKhoan) VALUES(?)", accountId);
    }

    public static int ensureExists(Connection connection, int accountId) throws SQLException {
        return Db.update(connection, "IF NOT EXISTS(SELECT 1 FROM dbo.HoSoNhanVien WHERE maTaiKhoan=?) INSERT dbo.HoSoNhanVien(maTaiKhoan) VALUES(?)", accountId, accountId);
    }

    public static int updateAssignment(Connection connection, Integer branchId, String title, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.HoSoNhanVien SET maCoSo=?,chucVu=? WHERE maTaiKhoan=?", branchId, title, accountId);
    }
}
