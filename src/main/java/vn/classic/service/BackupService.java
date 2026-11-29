package vn.classic.service;

import vn.classic.db.Db;
import vn.classic.dao.BackupDAO;
import vn.classic.dao.AccountDAO;
import vn.classic.model.Account;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.*;

/** Chức năng: điều phối sao lưu và khôi phục database. */
public final class BackupService {
    private BackupService() {}
    private static final Pattern SAFE = Pattern.compile("classic-[A-Za-z0-9_-]+\\.bak");

    private static String database() {
        Matcher m = Pattern.compile("(?i)databaseName=([A-Za-z0-9_]+)(;|$)").matcher(Db.setting("db.url"));
        if (!m.find()) throw new IllegalArgumentException("Tên database cần dùng chữ, số và gạch dưới.");
        return m.group(1);
    }

    private static Path directory() throws SQLException {
        String value = BackupDAO.defaultDirectory();
        if (value == null || value.isBlank()) throw new SQLException("SQL Server chưa có thư mục backup mặc định.");
        return Path.of(value).toAbsolutePath().normalize();
    }

    public static List<Map<String,Object>> list() throws Exception {
        Path directory = directory();
        List<Map<String,Object>> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (var backup : BackupDAO.list(database())) {
            Path path = Path.of((String) backup.get("physical_device_name")).normalize();
            String name = path.getFileName().toString();
            if (!directory.equals(path.getParent()) || !SAFE.matcher(name).matches()
                    || !name.startsWith("classic-" + database() + "-") || !seen.add(name)) continue;
            if (!BackupDAO.fileExists(path)) continue;
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("name", name);
            row.put("size", backup.get("size"));
            result.add(row);
        }
        return result;
    }

    public static String create(Account actor) throws Exception {
        String filename = "classic-"+database()+"-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))+"-"+UUID.randomUUID().toString().substring(0,8)+".bak";
        Path path = directory().resolve(filename);
        BackupDAO.create(database(), path);
        AccountService.audit(actor.id(),"Sao lưu dữ liệu",filename);
        return filename;
    }

    public static void restore(Account actor, String filename, String confirm) throws Exception {
        if (!confirm.equals("KHOI PHUC")) throw new IllegalArgumentException("Nhập KHOI PHUC để xác nhận thay dữ liệu bằng bản sao lưu.");
        if (!SAFE.matcher(filename).matches() || !filename.startsWith("classic-"+database()+"-"))
            throw new IllegalArgumentException("Tên bản sao lưu không hợp lệ.");
        Path dir = directory();
        Path file = dir.resolve(filename).normalize();
        if (!file.getParent().equals(dir) || list().stream().noneMatch(b->filename.equals(b.get("name"))))
            throw new IllegalArgumentException("Bản sao lưu không tồn tại.");
        var header = BackupDAO.header(file);
        if (header.isEmpty() || !database().equals(header.getFirst().get("DatabaseName")))
            throw new IllegalArgumentException("Bản sao lưu thuộc database khác.");
        BackupDAO.verify(file);
        create(actor); // Keep a recovery point for the state being replaced.
        BackupDAO.restore(database(), file);
        vn.classic.db.Migrations.run();
        AccountDAO.invalidateAllSessions();
        AccountService.audit(actor.id(),"Khôi phục dữ liệu",filename);
    }

}
