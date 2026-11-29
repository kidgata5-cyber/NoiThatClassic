package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: Đăng nhập theo bốn nhóm tài khoản. */
@WebServlet({"/login"})
public class LoginServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="login";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        var account=AccountService.login(f.required("username",100),f.required("password",128));
        if(account==null)throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu chưa đúng, hoặc tài khoản đã bị khóa.");
        String selected=f.text("role",20);
        if(!selected.isEmpty()&&!selected.equals(account.role()))throw new IllegalArgumentException("Tài khoản thuộc nhóm quyền khác. Hãy chọn đúng nhóm đăng nhập.");
        req.changeSessionId();req.getSession().setAttribute("user",account);
        req.getSession().setAttribute("csrf",UUID.randomUUID().toString());
        next=home(account);
        return next;
    }
}
