package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Admin cấp mã khôi phục mật khẩu. */
@WebServlet({"/admin/recovery"})
public class PasswordRecoveryManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("requests",AccountService.recoveryRequests());
        Object code=req.getSession().getAttribute("recoveryCode");
        if(code!=null){req.setAttribute("recoveryCode",code);req.getSession().removeAttribute("recoveryCode");}view="recovery";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        req.getSession().setAttribute("recoveryCode",ManagementService.issueRecovery(actor,f.id()));
        notice(req,"Mã chỉ hiển thị một lần, hiệu lực 30 phút. Chuyển mã cho chủ tài khoản sau khi xác minh danh tính.");
        return next;
    }
}
