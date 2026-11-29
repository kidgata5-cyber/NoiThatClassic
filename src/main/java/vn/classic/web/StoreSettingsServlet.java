package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: Cấu hình thông tin cửa hàng. */
@WebServlet({"/admin/settings"})
public class StoreSettingsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        view="settings";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        Map<String,String> values=Map.of("store.name",f.required("name",100),"store.email",f.email(false),"store.phone",f.text("phone",15),"store.address",f.text("address",255),"store.hours",f.text("hours",200));
        ManagementService.settings(actor, values);
        notice(req,"Đã lưu cấu hình.");
        return next;
    }
}
