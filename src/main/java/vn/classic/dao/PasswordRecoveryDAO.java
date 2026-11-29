package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn yêu cầu và mã khôi phục mật khẩu. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class PasswordRecoveryDAO {
    private PasswordRecoveryDAO() {}

    public static int insertPending(int accountId, String note) throws SQLException {
        return Db.update("""
            IF NOT EXISTS(SELECT 1 FROM dbo.KhoiPhucMatKhau WHERE maTaiKhoan=? AND daDung=0 AND ngayTao>DATEADD(hour,-1,SYSDATETIME()))
            INSERT dbo.KhoiPhucMatKhau(maTaiKhoan,ghiChu) VALUES(?,?)
            """, accountId, accountId, note);
    }

    public static List<Map<String, Object>> lockValidRequests(Connection connection, String username) throws SQLException {
        return Db.rows(connection, """
            SELECT r.* FROM dbo.KhoiPhucMatKhau r WITH(UPDLOCK,HOLDLOCK)
            JOIN dbo.TaiKhoan t ON t.maTaiKhoan=r.maTaiKhoan
            WHERE t.tenDangNhap=? AND t.trangThaiTaiKhoan=1 AND r.daDung=0 AND r.hanDung>SYSDATETIME()
            """, username);
    }

    public static int markAllUsed(Connection connection, int accountId) throws SQLException {
        return Db.update(connection, "UPDATE dbo.KhoiPhucMatKhau SET daDung=1 WHERE maTaiKhoan=?", accountId);
    }

    public static int issueCode(String hash, int requestId) throws SQLException {
        return Db.update("UPDATE dbo.KhoiPhucMatKhau SET maBam=?,hanDung=DATEADD(minute,30,SYSDATETIME()) WHERE maYeuCau=? AND daDung=0", hash, requestId);
    }

    public static List<Map<String, Object>> findAll() throws SQLException {
        return Db.rows("SELECT r.maYeuCau,r.ghiChu,r.ngayTao,r.hanDung,r.daDung,t.tenDangNhap,t.hoTen,t.email,t.sdt FROM dbo.KhoiPhucMatKhau r JOIN dbo.TaiKhoan t ON t.maTaiKhoan=r.maTaiKhoan ORDER BY maYeuCau DESC");
    }
}
