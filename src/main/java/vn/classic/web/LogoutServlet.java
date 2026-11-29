package vn.classic.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;

/** Chức năng: Đăng xuất và hủy phiên đăng nhập. */
@WebServlet({"/logout"})
public class LogoutServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        req.getSession().invalidate();redirect(req,res,"/home");return null;
    }
}
