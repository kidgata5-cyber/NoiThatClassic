package vn.classic.web;

import vn.classic.service.MediaService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.service.MediaService;
import java.io.IOException;
import java.nio.file.Files;

/** Chức năng: phục vụ CSS, JavaScript, font và ảnh; trả 404 cho URL không tồn tại. */
@WebServlet("/")
public class StaticResourcesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/assets/")) {
            req.getServletContext().getNamedDispatcher("default").forward(req, res);
            return;
        }
        if (path.startsWith("/media/")) {
            var file = MediaService.resolve(path.substring("/media/".length()));
            if (file == null) { res.sendError(404); return; }
            res.setContentType(file.toString().endsWith(".png") ? "image/png" : "image/jpeg");
            res.setContentLengthLong(Files.size(file));
            Files.copy(file, res.getOutputStream());
            return;
        }
        res.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendError(404);
    }
}
