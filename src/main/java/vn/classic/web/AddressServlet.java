package vn.classic.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.classic.model.Account;
import vn.classic.service.*;

/** Chức năng: Thêm, sửa, xóa và chọn địa chỉ mặc định. */
@WebServlet({"/account/address"})
public class AddressServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected String submit(HttpServletRequest req, HttpServletResponse res, Form f, Account actor, String action)
            throws Exception {
        String path = req.getServletPath();
        String next = path;
        boolean remove=action.equals("delete");
        AccountService.address(actor,f.number("id",0,0,Integer.MAX_VALUE),remove?"":f.required("address",255),f.checked("primary"),remove);
        next="/account/profile";notice(req,"Đã cập nhật địa chỉ.");
        return next;
    }
}
