package vn.classic.service;

import vn.classic.dao.AccountDAO;
import vn.classic.dao.CustomerDAO;
import vn.classic.db.Db;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: xem và cập nhật đồng bộ hồ sơ khách hàng với tài khoản đăng nhập. */
public final class CustomerService {
    private CustomerService() {}

    public static List<Map<String, Object>> list() throws SQLException {
        return CustomerDAO.findAll();
    }

    public static void update(int customerId, String name, String phone, String email) throws SQLException {
        Db.transaction(c -> {
            if (CustomerDAO.updateById(c, name, phone, customerId) != 1)
                throw new IllegalArgumentException("Khách hàng không tồn tại.");
            AccountDAO.updateByCustomerId(c, name, phone, email, customerId);
            return null;
        });
    }
}
