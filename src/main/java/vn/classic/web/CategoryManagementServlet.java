package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Thêm, sửa và xóa danh mục sản phẩm. */
@WebServlet({"/manager/categories", "/admin/categories"})
public class CategoryManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("categories",CatalogService.categories());view="categories";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        ManagementService.category(actor,f.number("id",0,0,Integer.MAX_VALUE),action.equals("delete")?"":f.required("name",100),action.equals("delete"));
        notice(req,"Đã cập nhật danh mục.");
        return next;
    }
}
