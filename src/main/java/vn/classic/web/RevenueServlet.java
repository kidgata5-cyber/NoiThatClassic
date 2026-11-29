package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;
import java.time.LocalDate;

/** Chức năng: Báo cáo doanh thu, lợi nhuận và tổng quan. */
@WebServlet({"/manager", "/admin", "/manager/revenue", "/admin/revenue"})
public class RevenueServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        LocalDate start=f.date("from",LocalDate.now().withDayOfMonth(1)),end=f.date("to",LocalDate.now());
        if(end.isBefore(start))throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        req.setAttribute("from",start);req.setAttribute("to",end);
        req.setAttribute("metrics",ManagementService.revenue(start,end));req.setAttribute("sales",ManagementService.sales(start,end));
        req.setAttribute("counts",ManagementService.dashboardCounts());
        view="dashboard";
        return view;
    }
}
