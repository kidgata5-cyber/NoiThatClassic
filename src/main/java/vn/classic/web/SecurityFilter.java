package vn.classic.web;

import vn.classic.service.AccountService;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import vn.classic.db.Db;
import vn.classic.model.Account;
import vn.classic.service.AccountService;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;

@WebFilter("/*")
public class SecurityFilter implements Filter {
    private record Window(long started,int attempts) {}
    private final Map<String,Window> limits = new ConcurrentHashMap<>();
    @Override public void doFilter(ServletRequest raw, ServletResponse response, FilterChain chain) throws IOException,ServletException {
        HttpServletRequest req=(HttpServletRequest)raw;
        HttpServletResponse res=(HttpServletResponse)response;
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("X-Content-Type-Options","nosniff");
        res.setHeader("Referrer-Policy","same-origin");
        res.setHeader("X-Frame-Options","DENY");
        res.setHeader("Content-Security-Policy","default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'");
        String path=req.getRequestURI().substring(req.getContextPath().length());
        if(path.startsWith("/assets/")||path.startsWith("/media/")) { chain.doFilter(req,res);return; }
        res.setHeader("Cache-Control","no-store");
        HttpSession session=req.getSession();
        if(session.getAttribute("csrf")==null)session.setAttribute("csrf",UUID.randomUUID().toString());
        Lock lock=path.equals("/admin/restore")?Db.MAINTENANCE.writeLock():Db.MAINTENANCE.readLock();
        lock.lock();
        try {
            Account account=(Account)session.getAttribute("user");
            if(account!=null) {
                account=AccountService.current(account);
                if(account==null){session.removeAttribute("user");}
                else session.setAttribute("user",account);
            }
            String required=path.startsWith("/admin")?"admin":path.startsWith("/manager")?"manager":
                path.startsWith("/staff")?"staff":path.startsWith("/account")?"customer":null;
            if(required!=null && account==null){res.sendRedirect(req.getContextPath()+"/login?role="+required);return;}
            if(required!=null && !required.equals(account.role())){res.sendError(403,"Tài khoản không có quyền truy cập khu vực này.");return;}
            if(req.getMethod().equals("POST")) {
                String sent=req.getParameter("csrf");
                if(sent==null||!MessageDigest.isEqual(sent.getBytes(StandardCharsets.UTF_8),session.getAttribute("csrf").toString().getBytes(StandardCharsets.UTF_8))){
                    res.sendError(403,"Phiên biểu mẫu đã thay đổi. Tải lại trang và thử lại.");return;
                }
                if(Set.of("/login","/forgot","/reset","/register","/contact").contains(path)&&!allowed(req.getRemoteAddr()+path)){
                    res.sendError(429,"Bạn gửi quá nhiều yêu cầu. Vui lòng thử lại sau 15 phút.");return;
                }
            }
            req.setAttribute("user",account);
            chain.doFilter(req,res);
        }catch(java.sql.SQLException e){
            req.getServletContext().log("Database request failed",e);
            res.setStatus(503);req.setAttribute("error","Không kết nối được SQL Server. Kiểm tra dịch vụ SQL Server và cấu hình database.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req,res);
        }finally{lock.unlock();}
    }
    private boolean allowed(String key){
        long now=System.currentTimeMillis();
        if(limits.size()>10000)limits.entrySet().removeIf(e->now-e.getValue().started()>900000);
        Window w=limits.compute(key,(k,old)->old==null||now-old.started()>900000?new Window(now,1):new Window(old.started(),old.attempts()+1));
        return w.attempts()<=30;
    }
}
