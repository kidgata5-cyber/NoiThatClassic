package vn.classic.dao;

import vn.classic.db.Db;
import java.sql.*;
import java.util.*;

/** Truy vấn cấu hình cửa hàng. SQL nghiệp vụ chỉ được đặt trong DAO. */
public final class SettingDAO {
    private SettingDAO() {}

    public static List<Map<String, Object>> findAll() throws SQLException {
        return Db.rows("SELECT * FROM dbo.CauHinh");
    }

    public static int update(Connection connection, String value, String key) throws SQLException {
        return Db.update(connection, "UPDATE dbo.CauHinh SET giaTri=? WHERE ten=?", value, key);
    }
}
