package vn.classic.dao;

import vn.classic.db.Db;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.*;

/** Thực hiện các lệnh SQL Server phục vụ sao lưu và khôi phục dữ liệu. */
public final class BackupDAO {
    private BackupDAO() {}

    public static String defaultDirectory() throws SQLException {
        try (var connection = Db.master()) {
            return (String) Db.rows(connection,
                "SELECT CAST(SERVERPROPERTY('InstanceDefaultBackupPath') AS nvarchar(500)) AS path")
                .getFirst().get("path");
        }
    }

    public static List<Map<String, Object>> list(String database) throws SQLException {
        try (var connection = Db.master()) {
            return Db.rows(connection, """
                SELECT TOP 100 m.physical_device_name,b.backup_size/1024 AS size
                FROM msdb.dbo.backupset b JOIN msdb.dbo.backupmediafamily m ON m.media_set_id=b.media_set_id
                WHERE b.database_name=? AND b.type='D' ORDER BY b.backup_finish_date DESC
                """, database);
        }
    }

    public static boolean fileExists(Path file) throws SQLException {
        try (var connection = Db.master()) {
            var rows = Db.rows(connection, "SELECT file_exists FROM sys.dm_os_file_exists(?)", file.toString());
            return !rows.isEmpty() && ((Number) rows.getFirst().get("file_exists")).intValue() == 1;
        }
    }

    public static void create(String database, Path file) throws SQLException {
        try (var connection = Db.master(); var statement = connection.createStatement()) {
            statement.setQueryTimeout(180);
            statement.execute("BACKUP DATABASE " + identifier(database) + " TO DISK=N'"
                + quote(file.toString()) + "' WITH COPY_ONLY, CHECKSUM, INIT");
        }
    }

    public static List<Map<String, Object>> header(Path file) throws SQLException {
        try (var connection = Db.master()) {
            return Db.rows(connection, "RESTORE HEADERONLY FROM DISK=N'" + quote(file.toString()) + "'");
        }
    }

    public static void verify(Path file) throws SQLException {
        try (var connection = Db.master(); var statement = connection.createStatement()) {
            statement.setQueryTimeout(180);
            statement.execute("RESTORE VERIFYONLY FROM DISK=N'" + quote(file.toString()) + "' WITH CHECKSUM");
        }
    }

    public static void restore(String database, Path file) throws SQLException {
        String name = identifier(database);
        try (var connection = Db.master(); var statement = connection.createStatement()) {
            statement.setQueryTimeout(180);
            try {
                statement.execute("ALTER DATABASE " + name + " SET SINGLE_USER WITH ROLLBACK IMMEDIATE");
                statement.execute("RESTORE DATABASE " + name + " FROM DISK=N'" + quote(file.toString())
                    + "' WITH REPLACE, CHECKSUM");
            } finally {
                statement.execute("ALTER DATABASE " + name + " SET MULTI_USER");
            }
        }
    }

    private static String identifier(String database) {
        if (!database.matches("[A-Za-z0-9_]+")) throw new IllegalArgumentException("Tên database không hợp lệ.");
        return "[" + database + "]";
    }

    private static String quote(String text) { return text.replace("'", "''"); }
}
