package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import vn.classic.db.Migrations;

@WebListener
public class Bootstrap implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        try { Migrations.run(); }
        catch(Exception e) {
            event.getServletContext().log("Classic database initialization failed",e);
            throw new IllegalStateException("Không khởi tạo được database. Kiểm tra application.properties và file SQL.",e);
        }
    }
}
