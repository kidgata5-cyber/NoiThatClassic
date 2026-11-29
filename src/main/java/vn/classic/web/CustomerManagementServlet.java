package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Quản lý hồ sơ và tạo tài khoản khách hàng. */
@WebServlet({"/manager/customers"})
public class CustomerManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("customers",CustomerService.list());view="customers";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(action.equals("create")){
            int id=AccountService.register(f.required("username",100),f.password("password"),f.required("name",100),f.phone(),f.email(true));
            AccountService.audit(actor.id(),"Tạo khách hàng","Tài khoản #"+id);
        }else{
            CustomerService.update(f.id(), f.required("name",100), f.phone(), f.email(true));
        }notice(req,"Đã lưu khách hàng.");
        return next;
    }
}
