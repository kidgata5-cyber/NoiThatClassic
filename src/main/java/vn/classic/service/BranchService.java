package vn.classic.service;

import vn.classic.dao.BranchDAO;
import vn.classic.model.Account;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: quản lý cơ sở cửa hàng và danh sách cơ sở đang hoạt động. */
public final class BranchService {
    private BranchService() {}

    public static List<Map<String, Object>> list() throws SQLException { return BranchDAO.findAll(); }
    public static List<Map<String, Object>> activeBranches() throws SQLException { return BranchDAO.findActive(); }

    public static void save(Account actor, int id, String name, String address, String phone, boolean active)
            throws SQLException {
        if (id == 0) BranchDAO.insert(name, address, phone, active);
        else BranchDAO.update(name, address, phone, active, id);
        AccountService.audit(actor.id(), "Quản lý cơ sở", "Lưu cơ sở #" + id);
    }
}
