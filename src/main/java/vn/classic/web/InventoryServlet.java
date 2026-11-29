package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Chức năng: Nhập kho, xuất kho, kiểm kê và biến động kho. */
@WebServlet({"/manager/inventory"})
public class InventoryServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("products",CatalogService.inventoryProducts());
        req.setAttribute("movements",ManagementService.inventoryMovements());view="inventory";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        ManagementService.inventory(actor,f.required("type",20),f.number("product",0,1,Integer.MAX_VALUE),f.number("quantity",0,0,1000000),
            f.number("expected",0,0,1000000),f.money("cost",BigDecimal.ZERO),f.required("note",500));
        notice(req,"Phiếu kho đã được ghi nhận.");
        return next;
    }
}
