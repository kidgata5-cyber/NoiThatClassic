package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Chi tiết, trạng thái đơn hàng và in phiếu bán hàng. */
@WebServlet({"/account/order", "/staff/order", "/staff/invoice"})
public class OrderDetailServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String path = req.getServletPath();
        String view;
        var order=OrderService.detail(f.id(),actor.role().equals("customer")?actor.customerId():null);
        var lines=OrderService.lines(f.id());
        req.setAttribute("order",order);req.setAttribute("lines",lines);req.setAttribute("total",OrderService.total(lines));
        view=path.endsWith("invoice")?"invoice":"order";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        switch (path) {
            case "/account/order" -> {
                OrderService.transition(actor,f.id(),"DA_HUY");next="/account/order?id="+f.id();notice(req,"Đã hủy đơn và hoàn lại tồn kho.");
            }
            case "/staff/order" -> {
                OrderService.transition(actor,f.id(),f.required("status",24));next="/staff/order?id="+f.id();notice(req,"Đã cập nhật đơn hàng.");
            }
            default -> { res.sendError(404); return null; }
        }
        return next;
    }
}
