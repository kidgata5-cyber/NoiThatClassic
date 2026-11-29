package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Quản lý nhân viên, tài khoản và phân quyền. */
@WebServlet({"/manager/staff", "/admin/accounts"})
public class AccountManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("accounts",ManagementService.accounts(actor));
        req.setAttribute("branches",BranchService.list());view="accounts";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(action.equals("create")){
            String role=actor.role().equals("manager")?"staff":f.required("role",20);
            AccountService.createManaged(actor, f.required("username",100), f.password("password"), f.required("name",100), f.phone(), f.email(true), role);
        }else ManagementService.account(actor,action,f.id(),action.equals("profile")?f.required("name",100):"",f.email(false),
            action.equals("profile")?f.phone():"",f.text("role",20),f.number("branch",0,0,Integer.MAX_VALUE),f.text("title",100));
        notice(req,"Đã cập nhật tài khoản.");
        return next;
    }
}
