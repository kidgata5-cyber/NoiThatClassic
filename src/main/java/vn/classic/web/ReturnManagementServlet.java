package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Duyệt hoặc từ chối yêu cầu đổi trả. */
@WebServlet({"/manager/returns"})
public class ReturnManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("returns",ManagementService.returns(null));view="returns";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        ManagementService.resolveReturn(actor,f.id(),f.required("decision",20).equals("approve"));notice(req,"Đã xử lý yêu cầu.");
        return next;
    }
}
