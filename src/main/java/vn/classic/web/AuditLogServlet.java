package vn.classic.web;

import vn.classic.service.AccountService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Xem nhật ký hoạt động hệ thống. */
@WebServlet({"/admin/logs"})
public class AuditLogServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("logs",AccountService.activityLog());view="logs";
        return view;
    }
}
