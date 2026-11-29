package vn.classic.service;

import vn.classic.dao.*;

import vn.classic.db.Db;
import vn.classic.model.Account;
import vn.classic.security.Password;
import java.sql.*;
import java.util.*;

/** Chức năng: đăng nhập, đăng ký và xử lý nghiệp vụ tài khoản. */
public final class AccountService {
    private AccountService() {}

    public static Account login(String username, String password) throws SQLException {
        Map<String,Object> row = AccountDAO.findByUsername(username);
        if (row.isEmpty() || !Boolean.TRUE.equals(row.get("trangThaiTaiKhoan"))
            || !Password.matches(password, (String) row.get("matKhauBam"))) return null;
        Account account = from(row);
        if (account == null) return null;
        if (!((String) row.get("matKhauBam")).startsWith("pbkdf2$"))
            AccountDAO.upgradePasswordHash(Password.hash(password), account.id(), (String) row.get("matKhauBam"));
        audit(account.id(),"Đăng nhập","Đăng nhập thành công");
        return account;
    }

    public static Account current(Account session) throws SQLException {
        var row = AccountDAO.findById(session.id());
        if (row.isEmpty() || !Boolean.TRUE.equals(row.get("trangThaiTaiKhoan"))) return null;
        Account current = from(row);
        return current != null && current.version() == session.version() ? current : null;
    }

    private static Account from(Map<String,Object> row) {
        Integer customer = (Integer) row.get("maKhachHang");
        String role = switch (Objects.toString(row.get("tenNhomQuyen"), "")) {
            case "Admin" -> "admin"; case "Quản lý" -> "manager"; case "Nhân viên" -> "staff";
            default -> row.get("maNhomQuyen") == null && customer != null ? "customer" : "";
        };
        if (role.isEmpty()) return null;
        return new Account((int) row.get("maTaiKhoan"), (String) row.get("tenDangNhap"), role,
            Objects.toString(row.get("hoTenKH"), Objects.toString(row.get("hoTen"), (String)row.get("tenDangNhap"))),
            customer, (int) row.get("phienBan"));
    }

    public static int register(String username, String password, String name, String phone, String email) throws SQLException {
        return Db.transaction(c -> create(c, username, password, name, phone, email, "customer"));
    }

    public static int create(Connection c, String username, String password, String name, String phone,
                             String email, String role) throws SQLException {
        if (!username.matches("[A-Za-z0-9_.-]{3,100}")) throw new IllegalArgumentException("Tên đăng nhập cần từ 3–100 ký tự chữ, số, dấu chấm, gạch ngang.");
        Integer group = null;
        if (!role.equals("customer")) {
            String label = switch (role) { case "manager" -> "Quản lý"; case "staff" -> "Nhân viên";
                default -> throw new IllegalArgumentException("Vai trò không hợp lệ."); };
            var groups = AccountDAO.findRole(c, label);
            group = (Integer) groups.getFirst().get("maNhomQuyen");
        }
        int account = AccountDAO.insert(c, username, Password.hash(password), group, name, email, phone);
        if (role.equals("customer")) {
            int customer = CustomerDAO.insert(c, account, name, phone);
            CartDAO.insertEmpty(c, customer);
        } else EmployeeDAO.insert(c, account);
        return account;
    }

    public static void profile(Account actor, String name, String phone, String email) throws SQLException {
        Db.transaction(c -> {
            AccountDAO.updateProfile(c, name, phone, email, actor.id());
            if (actor.customerId() != null) CustomerDAO.updateById(c, name, phone, actor.customerId());
            audit(c, actor.id(),"Cập nhật hồ sơ","Cập nhật thông tin cá nhân");
            return null;
        });
    }

    public static void password(Account actor, String oldPassword, String newPassword) throws SQLException {
        String oldHash = (String)AccountDAO.findPasswordHash(actor.id()).get("matKhauBam");
        if (!Password.matches(oldPassword,oldHash)) throw new IllegalArgumentException("Mật khẩu hiện tại chưa đúng.");
        int changed = AccountDAO.changePasswordHash(Password.hash(newPassword), actor.id(), oldHash);
        if (changed != 1) throw new IllegalArgumentException("Thông tin đã thay đổi. Vui lòng thử lại.");
        audit(actor.id(),"Đổi mật khẩu","Người dùng đổi mật khẩu");
    }

    public static void address(Account actor, int id, String value, boolean primary, boolean remove) throws SQLException {
        Db.transaction(c -> {
            CustomerDAO.lockById(c, actor.customerId());
            if (id > 0 && AddressDAO.findOwned(c, id, actor.customerId()).isEmpty())
                throw new IllegalArgumentException("Địa chỉ không tồn tại.");
            if (remove) {
                AddressDAO.deleteOwned(c, id, actor.customerId());
                if (AddressDAO.findDefault(c, actor.customerId()).isEmpty())
                    AddressDAO.setFirstAsDefault(c, actor.customerId());
            } else {
                boolean first = AddressDAO.findAny(c, actor.customerId()).isEmpty();
                if (primary || first) AddressDAO.clearDefault(c, actor.customerId());
                if (id == 0) AddressDAO.insert(c, actor.customerId(), value, primary||first);
                else AddressDAO.updateOwned(c, value, primary, id, actor.customerId());
            }
            return null;
        });
    }

    public static void recoveryRequest(String username, String note) throws SQLException {
        var user = AccountDAO.findActiveByUsername(username);
        if (!user.isEmpty()) PasswordRecoveryDAO.insertPending((Integer) user.get("maTaiKhoan"), note);
    }

    public static void resetPassword(String username, String code, String password) throws SQLException {
        Db.transaction(c -> {
            var requests = PasswordRecoveryDAO.lockValidRequests(c, username);
            for (var request : requests) {
                if (Password.matches(code, (String)request.get("maBam"))) {
                    AccountDAO.resetPasswordHash(c, Password.hash(password), (Integer) request.get("maTaiKhoan"));
                    PasswordRecoveryDAO.markAllUsed(c, (Integer) request.get("maTaiKhoan"));
                    audit(c,(Integer)request.get("maTaiKhoan"),"Khôi phục mật khẩu","Dùng mã khôi phục một lần");
                    return null;
                }
            }
            throw new IllegalArgumentException("Mã khôi phục không đúng hoặc đã hết hạn.");
        });
    }

    public static void audit(Integer actor, String action, String detail) throws SQLException {
        try (var c = Db.open()) { audit(c,actor,action,detail); }
    }
    public static void audit(Connection c, Integer actor, String action, String detail) throws SQLException {
        AuditLogDAO.insert(c, actor, action, detail);
    }

    /** Tạo tài khoản nội bộ; servlet không trực tiếp quản lý giao dịch database. */
    public static int createManaged(Account actor, String username, String password, String name,
                                    String phone, String email, String role) throws SQLException {
        int id = Db.transaction(c -> create(c, username, password, name, phone, email, role));
        audit(actor.id(), "Tạo tài khoản", "Tài khoản #" + id);
        return id;
    }

    public static Map<String, Object> profileDetails(int accountId) throws SQLException {
        return AccountDAO.findProfile(accountId);
    }

    public static List<Map<String, Object>> addresses(int customerId) throws SQLException {
        return AddressDAO.findAll(customerId);
    }

    public static List<Map<String, Object>> checkoutAddresses(int customerId) throws SQLException {
        return AddressDAO.listForCheckout(customerId);
    }

    public static List<Map<String, Object>> activityLog() throws SQLException {
        return AuditLogDAO.findRecent();
    }

    public static List<Map<String, Object>> recoveryRequests() throws SQLException {
        return PasswordRecoveryDAO.findAll();
    }

    public static void requirePassword(Account actor, String password) throws SQLException {
        String hash = (String) AccountDAO.findPasswordHash(actor.id()).get("matKhauBam");
        if (!Password.matches(password, hash)) throw new IllegalArgumentException("Mật khẩu admin chưa đúng.");
    }
}
