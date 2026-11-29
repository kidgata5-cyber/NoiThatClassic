package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Xem và ghi nội dung trả lời liên hệ. */
@WebServlet({"/staff/messages", "/admin/messages"})
public class MessageManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("messages",ContactService.list());view="messages";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        ContactService.reply(actor, f.id(), f.required("reply",2000));
        notice(req,"Đã lưu nội dung trả lời. Dùng email khách đã cung cấp để liên hệ trực tiếp.");
        return next;
    }
}
