package vn.classic.web;

import vn.classic.service.CatalogService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Nhân viên tra cứu tồn kho. */
@WebServlet({"/staff/stock"})
public class StockLookupServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("products",CatalogService.stock(f.text("q",100)));view="stock";
        return view;
    }
}
