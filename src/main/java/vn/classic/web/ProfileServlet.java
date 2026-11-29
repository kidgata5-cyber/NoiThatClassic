package vn.classic.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.io.*;
import java.sql.SQLException;

/** Chức năng: Hồ sơ cá nhân và đổi mật khẩu. */
@WebServlet({"/profile", "/account/profile"})
public class ProfileServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String show(HttpServletRequest req, HttpServletResponse res, Form f, Account actor)
            throws ServletException, IOException, SQLException {
        String view;
        if(actor==null){redirect(req,res,"/login");return null;}
        req.setAttribute("profile",AccountService.profileDetails(actor.id()));
        if(actor.customerId()!=null)req.setAttribute("addresses",AccountService.addresses(actor.customerId()));
        view="profile";
        return view;
    }

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        if(actor==null){res.sendError(403);return null;}
        if(action.equals("password")){
            if(!f.password("newPassword").equals(f.required("confirm",128)))throw new IllegalArgumentException("Hai mật khẩu chưa trùng nhau.");
            AccountService.password(actor,f.required("oldPassword",128),f.password("newPassword"));
            req.getSession().invalidate();redirect(req,res,"/login");return null;
        }
        AccountService.profile(actor,f.required("name",100),f.phone(),f.email(true));
        notice(req,"Đã lưu thông tin cá nhân.");
        return next;
    }
}
