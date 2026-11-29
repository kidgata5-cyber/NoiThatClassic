package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Danh sách đơn hàng của khách hàng. */
@WebServlet({"/account", "/account/orders"})
public class CustomerOrdersServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        req.setAttribute("orders",OrderService.list(actor.customerId(),f.text("status",24),f.text("q",100)));view="orders";
        return view;
    }
}
