package vn.classic.db;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class Db {
    private static final Properties CONFIG = new Properties();
    public static final ReentrantReadWriteLock MAINTENANCE = new ReentrantReadWriteLock(true);

    static {
        try (InputStream in = Db.class.getResourceAsStream("/application.properties")) {
            if (in != null) CONFIG.load(in);
            String local = System.getProperty("classic.config", System.getenv("CLASSIC_CONFIG"));
            if (local != null && !local.isBlank()) {
                try (InputStream external = Files.newInputStream(Path.of(local))) { CONFIG.load(external); }
            }
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }

    private Db() {}

    public static String setting(String key) {
        return System.getProperty(key, System.getenv().getOrDefault(key.toUpperCase(Locale.ROOT).replace('.', '_'),
            CONFIG.getProperty(key, "")));
    }

    public static Connection open() throws SQLException { return connect(setting("db.url")); }

    public static Connection master() throws SQLException {
        return connect(setting("db.url").replaceAll("(?i)databaseName=[^;]+", "databaseName=master"));
    }

    private static Connection connect(String url) throws SQLException {
        Properties options = new Properties();
        options.setProperty("user", setting("db.user"));
        options.setProperty("password", setting("db.password"));
        return DriverManager.getConnection(url, options);
    }

    @FunctionalInterface public interface Work<T> { T run(Connection c) throws SQLException; }

    public static <T> T transaction(Work<T> work) throws SQLException {
        try (Connection c = open()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
    }

    public static List<Map<String,Object>> rows(String sql, Object... args) throws SQLException {
        try (Connection c = open()) { return rows(c, sql, args); }
    }

    public static List<Map<String,Object>> rows(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args); ResultSet r = s.executeQuery()) {
            List<Map<String,Object>> result = new ArrayList<>();
            ResultSetMetaData meta = r.getMetaData();
            while (r.next()) {
                Map<String,Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) row.put(meta.getColumnLabel(i), r.getObject(i));
                result.add(row);
            }
            return result;
        }
    }

    public static Map<String,Object> one(String sql, Object... args) throws SQLException {
        var rows = rows(sql, args);
        return rows.isEmpty() ? new LinkedHashMap<>() : rows.getFirst();
    }

    public static int update(String sql, Object... args) throws SQLException {
        try (Connection c = open()) { return update(c, sql, args); }
    }

    public static int update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = statement(c, sql, args)) { return s.executeUpdate(); }
    }

    public static int insert(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(s, args);
            s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Không lấy được mã dữ liệu vừa tạo.");
                return keys.getInt(1);
            }
        }
    }

    private static PreparedStatement statement(Connection c, String sql, Object[] args) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        try { bind(s, args); return s; }
        catch (SQLException e) { s.close(); throw e; }
    }

    private static void bind(PreparedStatement s, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
    }
}
