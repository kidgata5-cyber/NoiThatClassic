package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Đăng ký tài khoản khách hàng. */
@WebServlet({"/register"})
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="register";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(!f.password("password").equals(f.required("confirm",128)))throw new IllegalArgumentException("Hai mật khẩu chưa trùng nhau.");
        AccountService.register(f.required("username",100),f.password("password"),f.required("name",100),f.phone(),f.email(true));
        next="/login";notice(req,"Đăng ký thành công. Bạn có thể đăng nhập.");
        return next;
    }
}
