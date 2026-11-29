package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Gửi yêu cầu quên mật khẩu. */
@WebServlet({"/forgot"})
public class ForgotPasswordServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="forgot-password";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        AccountService.recoveryRequest(f.required("username",100),f.required("note",500));notice(req,"Đã tiếp nhận yêu cầu. Liên hệ quản trị viên để xác minh thông tin và nhận mã dùng một lần.");
        return next;
    }
}
