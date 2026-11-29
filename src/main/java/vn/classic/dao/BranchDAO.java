package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn cơ sở cửa hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class BranchDAO {
    private BranchDAO() {}

    public static List<Map<String, Object>> findActiveById(Connection connection, int branchId) throws SQLException {
        return Db.rows(connection, "SELECT 1 FROM dbo.CoSo WHERE maCoSo=? AND hoatDong=1", branchId);
    }

    public static List<Map<String, Object>> findAll() throws SQLException {
        return Db.rows("SELECT * FROM dbo.CoSo ORDER BY maCoSo");
    }

    public static int insert(String name, String address, String phone, boolean active) throws SQLException {
        return Db.update("INSERT dbo.CoSo(tenCoSo,diaChi,sdt,hoatDong) VALUES(?,?,?,?)", name, address, phone, active);
    }

    public static int update(String name, String address, String phone, boolean active, int branchId) throws SQLException {
        return Db.update("UPDATE dbo.CoSo SET tenCoSo=?,diaChi=?,sdt=?,hoatDong=? WHERE maCoSo=?", name, address, phone, active, branchId);
    }

    public static List<Map<String, Object>> findActive() throws SQLException {
        return Db.rows("SELECT * FROM dbo.CoSo WHERE hoatDong=1");
    }
}
