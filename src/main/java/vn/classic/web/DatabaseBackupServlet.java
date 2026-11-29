package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Sao lưu và khôi phục database. */
@WebServlet({"/admin/backups", "/admin/restore"})
public class DatabaseBackupServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String path = req.getServletPath();
        String view;
        if (!path.equals("/admin/backups")) { res.sendError(404); return null; }
        try{req.setAttribute("backups",BackupService.list());}
        catch(Exception e){req.setAttribute("backupError","Không đọc được thư mục sao lưu. Cần SQL Server cục bộ và quyền backup/restore cho tài khoản kết nối.");getServletContext().log("Backup listing failed",e);}
        view="backups";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        switch (path) {
            case "/admin/backups" -> {
                String file=BackupService.create(actor);notice(req,"Đã sao lưu: "+file);
            }
            case "/admin/restore" -> {
                AccountService.requirePassword(actor, f.required("password",128));
                BackupService.restore(actor,f.required("file",200),f.required("confirm",20));
                req.getSession().invalidate();redirect(req,res,"/login");return null;
            }
            default -> { res.sendError(404); return null; }
        }
        return next;
    }
}
