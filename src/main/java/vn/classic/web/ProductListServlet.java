package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Chức năng: Danh sách, tìm kiếm và lọc sản phẩm. */
@WebServlet({"/products"})
public class ProductListServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("categories",CatalogService.categories());
        req.setAttribute("products",CatalogService.products(f.text("q",100),f.number("category",0,0,Integer.MAX_VALUE),f.money("min",BigDecimal.ZERO),f.money("max",new BigDecimal("999999999999")),f.text("sort",20)));
        view="products";
        return view;
    }
}
