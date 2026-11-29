package vn.classic.service;

import vn.classic.dao.ContactDAO;
import vn.classic.model.Account;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: tiếp nhận liên hệ và lưu nội dung trả lời của nhân viên hoặc admin. */
public final class ContactService {
    private ContactService() {}

    public static List<Map<String, Object>> list() throws SQLException { return ContactDAO.findAll(); }
    public static void send(String name, String email, String content) throws SQLException {
        ContactDAO.insert(name, email, content);
    }
    public static void reply(Account actor, int messageId, String reply) throws SQLException {
        ContactDAO.reply(reply, actor.id(), messageId);
        AccountService.audit(actor.id(), "Xử lý liên hệ", "Ghi nội dung trả lời liên hệ #" + messageId);
    }
}
