package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

/** Chức năng: Trang chủ và sản phẩm nổi bật. */
@WebServlet({"", "/home"})
public class HomeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        var categories = CatalogService.categories();
        var products = CatalogService.products("", 0, BigDecimal.ZERO, new BigDecimal("999999999999"), "new");
        // Chọn sản phẩm từ nhiều danh mục để trang chủ không chỉ hiện một loại đồ.
        Map<Object, Map<String, Object>> categoryProducts = new LinkedHashMap<>();
        Map<Object, Map<String, Object>> featured = new LinkedHashMap<>();
        for (var product : products) {
            if (!categoryProducts.containsKey(product.get("maDanhMuc"))) {
                categoryProducts.put(product.get("maDanhMuc"), product);
                featured.put(product.get("maSanPham"), product);
            }
        }
        for (var product : products) {
            if (featured.size() >= 8) break;
            featured.putIfAbsent(product.get("maSanPham"), product);
        }
        req.setAttribute("categories", categories);
        req.setAttribute("categoryProducts", categoryProducts);
        req.setAttribute("products", featured.values().stream().limit(8).toList());
        req.setAttribute("productCount", products.size());
        return "home";
    }
}
