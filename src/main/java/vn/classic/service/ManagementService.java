package vn.classic.service;

import vn.classic.dao.*;

import vn.classic.db.Db;
import vn.classic.model.Account;
import vn.classic.security.Password;
import java.math.*;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;

/** Chức năng: xử lý nghiệp vụ quản lý cửa hàng. */
public final class ManagementService {
    private ManagementService() {}

    public static List<Map<String,Object>> accounts(Account actor) throws SQLException {
        return AccountDAO.listForRole(actor.role());
    }

    public static void account(Account actor, String action, int id, String name, String email,
                               String phone, String role, int branch, String title) throws SQLException {
        Db.transaction(c -> {
            var targets = AccountDAO.lockById(c, id);
            if (targets.isEmpty()) throw new IllegalArgumentException("Tài khoản không tồn tại.");
            var target = targets.getFirst();
            boolean admin = actor.role().equals("admin");
            if (!admin && !Objects.equals(target.get("tenNhomQuyen"),"Nhân viên"))
                throw new IllegalArgumentException("Quản lý chỉ được cập nhật tài khoản nhân viên.");
            if (action.equals("toggle")) {
                if (id == actor.id() || Objects.equals(target.get("tenNhomQuyen"),"Admin"))
                    throw new IllegalArgumentException("Tài khoản admin được bảo vệ khỏi thao tác khóa.");
                AccountDAO.toggleActive(c, id);
            } else if (action.equals("role")) {
                if (!admin || !Set.of("manager","staff").contains(role) ||
                    !Set.of("Quản lý","Nhân viên").contains(Objects.toString(target.get("tenNhomQuyen"),"")))
                    throw new IllegalArgumentException("Chỉ chuyển quyền giữa nhân viên và quản lý.");
                AccountDAO.changeRole(c, role.equals("manager")?"Quản lý":"Nhân viên", id);
            } else if (action.equals("profile")) {
                if (branch > 0 && BranchDAO.findActiveById(c, branch).isEmpty())
                    throw new IllegalArgumentException("Cơ sở không hoạt động.");
                AccountDAO.updateManagedProfile(c, name, email, phone, id);
                CustomerDAO.updateByAccountId(c, name, phone, id);
                if (target.get("maNhomQuyen") != null) {
                    EmployeeDAO.ensureExists(c, id);
                    EmployeeDAO.updateAssignment(c, branch==0?null:branch, title, id);
                }
            } else throw new IllegalArgumentException("Thao tác không hợp lệ.");
            AccountService.audit(c,actor.id(),"Quản lý tài khoản",action+" tài khoản #"+id);
            return null;
        });
    }

    public static void category(Account actor, int id, String name, boolean delete) throws SQLException {
        Db.transaction(c -> {
            if (delete) {
                if (CategoryDAO.deleteIfEmpty(c, id) != 1)
                    throw new IllegalArgumentException("Danh mục đang chứa sản phẩm hoặc đã được xóa.");
            } else if (id == 0) CategoryDAO.insert(c, name);
            else if (CategoryDAO.update(c, name, id)!=1)
                throw new IllegalArgumentException("Danh mục không tồn tại.");
            AccountService.audit(c,actor.id(),"Quản lý danh mục",(delete?"Xóa":"Lưu")+" danh mục "+id);
            return null;
        });
    }

    public static void product(Account actor, int id, String name, int category, BigDecimal price,
                               String description, boolean active, String photo) throws SQLException {
        if (!photo.isBlank() && !photo.matches("[A-Za-z0-9_-]+\\.(jpg|jpeg|png|webp)"))
            throw new IllegalArgumentException("Tên ảnh chỉ gồm chữ, số, gạch ngang và đuôi jpg/png/webp.");
        Db.transaction(c -> {
            if (id == 0) ProductDAO.insert(c, name, category, price, description, active, photo.isBlank()?null:photo);
            else if (ProductDAO.update(c, name, category, price, description, active, photo.isBlank()?null:photo, id)!=1) throw new IllegalArgumentException("Sản phẩm không tồn tại.");
            AccountService.audit(c,actor.id(),"Quản lý sản phẩm","Lưu sản phẩm #"+id+" "+name);
            return null;
        });
    }

    public static void inventory(Account actor, String type, int product, int quantity, int expected,
                                 BigDecimal cost, String note) throws SQLException {
        if (!Set.of("NHAP","XUAT","KIEM_KE").contains(type)) throw new IllegalArgumentException("Loại phiếu không hợp lệ.");
        Db.transaction(c -> {
            var stocks = ProductDAO.lockById(c, product);
            if (stocks.isEmpty()) throw new IllegalArgumentException("Sản phẩm không tồn tại.");
            var stock = stocks.getFirst();
            int old = (int)stock.get("soLuongTon");
            if (type.equals("KIEM_KE") && expected != old) throw new IllegalArgumentException("Tồn kho đã thay đổi. Hãy tải lại trang trước khi kiểm kê.");
            int delta = switch (type) { case "NHAP" -> quantity; case "XUAT" -> -quantity; default -> quantity-old; };
            long after = (long)old+delta;
            if (after < 0 || after > 1_000_000) throw new IllegalArgumentException("Số lượng tồn kho sau xử lý không hợp lệ.");
            if (!type.equals("KIEM_KE") && quantity < 1) throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
            if (type.equals("NHAP")) {
                int receipt = InventoryDAO.insertReceipt(c, note);
                InventoryDAO.insertReceiptLine(c, receipt, product, quantity, cost);
                BigDecimal oldCost = (BigDecimal)stock.get("giaVon");
                BigDecimal average = oldCost == null ? cost :
                    oldCost.multiply(BigDecimal.valueOf(old)).add(cost.multiply(BigDecimal.valueOf(quantity)))
                        .divide(BigDecimal.valueOf(after),2,RoundingMode.HALF_UP);
                ProductDAO.updateStockAndCost(c, after, average, product);
            } else ProductDAO.updateStock(c, after, product);
            OrderService.movement(c,actor.id(),product,type,delta,(int)after,note);
            AccountService.audit(c,actor.id(),"Kho "+type,"Sản phẩm #"+product+", thay đổi "+delta+", tồn "+after);
            return null;
        });
    }

    public static List<Map<String,Object>> returns(Integer customer) throws SQLException {
        return ReturnDAO.listForCustomer(customer);
    }

    public static void resolveReturn(Account actor, int id, boolean approved) throws SQLException {
        Db.transaction(c -> {
            var rows = ReturnDAO.lockById(c, id);
            if (rows.isEmpty() || !Objects.equals(rows.getFirst().get("trangThaiXuLy"),"CHO_XU_LY"))
                throw new IllegalArgumentException("Yêu cầu đã được xử lý.");
            var row = rows.getFirst();
            if (approved) {
                int product = (int)row.get("maSanPham"), quantity = (int)row.get("soLuongDat");
                var stock = ProductDAO.lockStock(c, product).getFirst();
                ProductDAO.increaseStock(c, quantity, product);
                OrderService.movement(c,actor.id(),product,"DOI_TRA",quantity,(int)stock.get("soLuongTon")+quantity,"Đã nhận hàng trả, yêu cầu #"+id);
            }
            ReturnDAO.updateStatus(c, approved?"DA_DUYET":"TU_CHOI", id);
            AccountService.audit(c,actor.id(),"Xử lý đổi trả","Yêu cầu #"+id+(approved?" đã nhận lại hàng, duyệt hoàn tiền":" bị từ chối"));
            return null;
        });
    }

    public static Map<String,Object> revenue(LocalDate start, LocalDate end) throws SQLException {
        return RevenueDAO.summary(start, end);
    }

    public static List<Map<String,Object>> sales(LocalDate start, LocalDate end) throws SQLException {
        return RevenueDAO.salesByDate(start, end);
    }

    public static String issueRecovery(Account actor, int request) throws SQLException {
        String code = UUID.randomUUID().toString().replace("-","");
        int changed = PasswordRecoveryDAO.issueCode(Password.hash(code), request);
        if (changed != 1) throw new IllegalArgumentException("Yêu cầu không còn hiệu lực.");
        AccountService.audit(actor.id(),"Cấp mã khôi phục","Yêu cầu #"+request);
        return code;
    }

    public static List<Map<String, Object>> inventoryMovements() throws SQLException {
        return InventoryDAO.findRecentMovements();
    }

    public static Map<String, Object> dashboardCounts() throws SQLException {
        return RevenueDAO.counts();
    }

    public static void settings(Account actor, Map<String, String> values) throws SQLException {
        Db.transaction(c -> {
            for (var entry : values.entrySet()) SettingDAO.update(c, entry.getValue(), entry.getKey());
            AccountService.audit(c, actor.id(), "Cấu hình hệ thống", "Cập nhật thông tin cửa hàng");
            return null;
        });
    }
}
