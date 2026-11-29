package vn.classic;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import vn.classic.db.*;
import vn.classic.model.Account;
import vn.classic.service.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
@EnabledIfSystemProperty(named="classic.integration",matches="true")
class WorkflowTest {
    private static Account customer,other,staff,manager,admin;

    @BeforeAll static void setup() throws Exception {
        assertTrue(Db.setting("db.url").matches(".*databaseName=ClassicTest_[0-9]+;.*"),
            "Integration tests require a dedicated ClassicTest database.");
        Migrations.run();
        Migrations.run();
        String suffix=UUID.randomUUID().toString().substring(0,8);
        int c=AccountService.register("qa_c_"+suffix,"123456","Khách QA","0900000001","c@qa.test");
        int o=AccountService.register("qa_o_"+suffix,"123456","Khách khác","0900000002","o@qa.test");
        int s=Db.transaction(conn->AccountService.create(conn,"qa_s_"+suffix,"123456","Nhân viên QA","0900000003","s@qa.test","staff"));
        int m=Db.transaction(conn->AccountService.create(conn,"qa_m_"+suffix,"123456","Quản lý QA","0900000004","m@qa.test","manager"));
        customer=AccountService.login("qa_c_"+suffix,"123456");
        other=AccountService.login("qa_o_"+suffix,"123456");
        staff=AccountService.login("qa_s_"+suffix,"123456");
        manager=AccountService.login("qa_m_"+suffix,"123456");
        assertEquals(c,customer.id());assertEquals(o,other.id());assertEquals(s,staff.id());assertEquals(m,manager.id());
        int adminId=(int)Db.one("SELECT t.maTaiKhoan FROM dbo.TaiKhoan t JOIN dbo.NhomQuyen n ON n.maNhomQuyen=t.maNhomQuyen WHERE n.tenNhomQuyen=N'Admin'").get("maTaiKhoan");
        admin=new Account(adminId,"qa_admin","admin","QA admin",null,0);
    }

    private int product(int quantity) throws Exception {
        return Db.transaction(c->Db.insert(c,"INSERT dbo.SanPham(maDanhMuc,tenSanPham,giaBan,soLuongTon,giaVon) VALUES((SELECT MIN(maDanhMuc) FROM dbo.DanhMuc),?,?,?,?)",
            "QA-"+UUID.randomUUID(),new BigDecimal("100000"),quantity,new BigDecimal("60000")));
    }
    private int stock(int product) throws Exception {
        return (int)Db.one("SELECT soLuongTon FROM dbo.SanPham WHERE maSanPham=?",product).get("soLuongTon");
    }
    private int checkout(int product,int quantity) throws Exception {
        OrderService.changeCart(customer,product,quantity,false);
        return OrderService.checkout(customer,UUID.randomUUID().toString(),"Khách QA","0900000001","Địa chỉ QA");
    }

    @Test
    @DisplayName("TC-ORDER-004 / TC-ORDER-005 / TC-ORDER-006 / TC-ORDER-007 · Chống đặt trùng key, hủy đơn hoàn tồn và chặn hủy trái quyền/trạng thái")
    void checkoutRetryAndCancelAreAtomic() throws Exception {
        int p=product(5);
        OrderService.changeCart(customer,p,2,false);
        String key=UUID.randomUUID().toString();
        int order=OrderService.checkout(customer,key,"Khách QA","0900000001","Địa chỉ QA");
        assertEquals(order,OrderService.checkout(customer,key,"Khách QA","0900000001","Địa chỉ QA"));
        assertEquals(3,stock(p));
        assertThrows(IllegalArgumentException.class,()->OrderService.transition(other,order,"DA_HUY"));
        assertEquals(3,stock(p));
        OrderService.transition(customer,order,"DA_HUY");
        assertEquals(5,stock(p));
        assertThrows(IllegalArgumentException.class,()->OrderService.transition(customer,order,"DA_HUY"));
        assertEquals(5,stock(p));
    }

    @Test
    @DisplayName("TC-ORDER-001 / TC-CART-002 · Đặt hàng lỗi do hết tồn kho ở một dòng sẽ rollback toàn bộ đơn")
    void partialCheckoutRollsBackEveryLine() throws Exception {
        int first=product(5),second=product(5);
        OrderService.changeCart(customer,first,2,false);
        OrderService.changeCart(customer,second,2,false);
        Db.update("UPDATE dbo.SanPham SET soLuongTon=0 WHERE maSanPham=?",second);
        assertThrows(IllegalArgumentException.class,()->OrderService.checkout(customer,UUID.randomUUID().toString(),"QA","0900000001","QA"));
        assertEquals(5,stock(first));
        assertTrue(OrderService.cart(customer.customerId()).stream().anyMatch(r->Objects.equals(r.get("maSanPham"),first)));
        OrderService.changeCart(customer,first,0,false);
        OrderService.changeCart(customer,second,0,false);
    }

    @Test
    @DisplayName("TC-ORDER-001 / TC-CART-002 · Đặt hàng đồng thời không cho phép bán vượt tồn kho")
    void concurrentOrdersCannotOversell() throws Exception {
        int p=product(1);
        OrderService.changeCart(customer,p,1,false);
        OrderService.changeCart(other,p,1,false);
        try(var pool=Executors.newFixedThreadPool(2)){
            var tasks=List.<Callable<Boolean>>of(
                ()->tryCheckout(customer),
                ()->tryCheckout(other));
            var results=pool.invokeAll(tasks);
            long successes=0;
            for(var r:results)if(r.get())successes++;
            assertEquals(1,successes);
        }
        assertEquals(0,stock(p));
        OrderService.changeCart(customer,p,0,false);
        OrderService.changeCart(other,p,0,false);
    }

    private boolean tryCheckout(Account actor) throws Exception {
        try{
            OrderService.checkout(actor,UUID.randomUUID().toString(),"QA","0900000001","QA");
            return true;
        }catch(IllegalArgumentException e){return false;}
    }

    @Test
    @DisplayName("TC-ORDER-010 / TC-RETURN-001..003 / TC-REVIEW-001..002 / TC-REPORT-001 · Chuyển trạng thái đơn, đánh giá và đổi trả sau khi giao")
    void deliveredReviewReturnAndRevenueUseOneStockCredit() throws Exception {
        int p=product(4),order=checkout(p,2);
        assertThrows(IllegalArgumentException.class,()->OrderService.review(customer,p,5,"Chưa nhận"));
        OrderService.transition(staff,order,"DA_XAC_NHAN");
        OrderService.transition(staff,order,"DANG_GIAO");
        OrderService.transition(staff,order,"DA_GIAO");
        OrderService.review(customer,p,5,"Rất hài lòng");
        OrderService.review(customer,p,4,"Đã cập nhật");
        assertEquals(1,((Number)Db.one("SELECT COUNT(*) AS n FROM dbo.DanhGia WHERE maKhachHang=? AND maSanPham=?",customer.customerId(),p).get("n")).intValue());
        var line=OrderService.lines(order).getFirst();
        int lineId=(int)line.get("maCTDonHang");
        assertThrows(IllegalArgumentException.class,()->OrderService.requestReturn(other,lineId,"Không sở hữu"));
        OrderService.requestReturn(customer,lineId,"Trả hàng");
        assertThrows(IllegalArgumentException.class,()->OrderService.requestReturn(customer,lineId,"Gửi lại"));
        int request=(int)Db.one("SELECT maYeuCau FROM dbo.YeuCauDoiTra WHERE maCTDonHang=?",lineId).get("maYeuCau");
        ManagementService.resolveReturn(manager,request,true);
        assertEquals(4,stock(p));
        assertThrows(IllegalArgumentException.class,()->ManagementService.resolveReturn(manager,request,true));
        assertEquals(4,stock(p));
        assertEquals("DA_THANH_TOAN",OrderService.detail(order,null).get("trangThaiThanhToan"));
    }

    @Test
    @DisplayName("TC-INV-001 / TC-INV-002 / TC-SEC-002 / TC-SEC-003 · Biến động kho, kiểm kê lệch tồn và phân quyền quản lý/admin")
    void inventoryAndRoleChangesRejectStaleState() throws Exception {
        int p=product(4);
        ManagementService.inventory(manager,"NHAP",p,2,4,new BigDecimal("90000"),"Nhập QA");
        assertEquals(6,stock(p));
        assertEquals(new BigDecimal("70000.00"),Db.one("SELECT giaVon FROM dbo.SanPham WHERE maSanPham=?",p).get("giaVon"));
        assertThrows(IllegalArgumentException.class,()->ManagementService.inventory(manager,"KIEM_KE",p,2,4,BigDecimal.ZERO,"Stale"));
        ManagementService.inventory(manager,"KIEM_KE",p,3,6,BigDecimal.ZERO,"Kiểm kê QA");
        assertEquals(3,stock(p));
        assertThrows(IllegalArgumentException.class,()->ManagementService.inventory(manager,"XUAT",p,4,3,BigDecimal.ZERO,"Xuất quá"));
        assertThrows(IllegalArgumentException.class,()->ManagementService.account(manager,"toggle",admin.id(),"","","","",0,""));
        ManagementService.account(admin,"role",staff.id(),"","","","manager",0,"");
        assertNull(AccountService.current(staff));
        ManagementService.account(admin,"role",staff.id(),"","","","staff",0,"");
    }

    @Test
    @DisplayName("TC-AUTH-012 / TC-AUTH-013 · Cấp mã khôi phục mật khẩu và chỉ cho phép sử dụng một lần")
    void recoveryCodeCanOnlyBeUsedOnce() throws Exception {
        AccountService.recoveryRequest(other.username(),"Email o@qa.test");
        int id=(int)Db.one("SELECT TOP 1 maYeuCau FROM dbo.KhoiPhucMatKhau WHERE maTaiKhoan=? ORDER BY maYeuCau DESC",other.id()).get("maYeuCau");
        String code=ManagementService.issueRecovery(admin,id);
        assertThrows(IllegalArgumentException.class,()->AccountService.resetPassword(other.username(),"wrong","changed123"));
        AccountService.resetPassword(other.username(),code,"changed123");
        assertNull(AccountService.login(other.username(),"123456"));
        assertNotNull(AccountService.login(other.username(),"changed123"));
        assertThrows(IllegalArgumentException.class,()->AccountService.resetPassword(other.username(),code,"next123"));
    }

    @Test
    @DisplayName("TC-PROFILE-001 / TC-ADDR-001 / TC-CONTACT-001 · Cập nhật hồ sơ, địa chỉ, cơ sở, nhân viên, liên hệ và cấu hình")
    void daoServicesKeepProfilesBranchesAndMessagesConsistent() throws Exception {
        String suffix=UUID.randomUUID().toString().substring(0,8);
        String username="qa_dao_"+suffix;
        AccountService.register(username,"123456","Khách DAO","0900000011","dao@qa.test");
        Account account=AccountService.login(username,"123456");
        CustomerService.update(account.customerId(),"Khách đã cập nhật","0900000012","updated@qa.test");
        assertEquals("Khách đã cập nhật",AccountService.login(username,"123456").displayName());
        assertEquals("updated@qa.test",AccountService.profileDetails(account.id()).get("email"));
        AccountService.address(account,0,"Địa chỉ DAO",true,false);
        assertEquals("Địa chỉ DAO",AccountService.addresses(account.customerId()).getFirst().get("diaChiChiTiet"));
        assertEquals(1,AccountService.checkoutAddresses(account.customerId()).size());

        String branchName="Cơ sở DAO "+suffix;
        BranchService.save(admin,0,branchName,"Địa chỉ cơ sở","0900000013",true);
        int branch=(int)BranchService.activeBranches().stream().filter(b->branchName.equals(b.get("tenCoSo")))
            .findFirst().orElseThrow().get("maCoSo");
        int employee=AccountService.createManaged(admin,"qa_employee_"+suffix,"123456","Nhân viên DAO",
            "0900000014","employee@qa.test","staff");
        ManagementService.account(admin,"profile",employee,"Nhân viên DAO","employee@qa.test",
            "0900000014","",branch,"Bán hàng");
        var employeeRow=ManagementService.accounts(admin).stream().filter(a->a.get("maTaiKhoan").equals(employee)).findFirst().orElseThrow();
        assertEquals(branch,employeeRow.get("maCoSo"));
        assertEquals("Bán hàng",employeeRow.get("chucVu"));

        ContactService.send("Liên hệ "+suffix,"contact@qa.test","Tin nhắn DAO");
        int message=(int)ContactService.list().stream().filter(m->("Liên hệ "+suffix).equals(m.get("hoTen")))
            .findFirst().orElseThrow().get("maLienHe");
        ContactService.reply(staff,message,"Nội dung trả lời DAO");
        assertEquals("Nội dung trả lời DAO",ContactService.list().stream().filter(m->m.get("maLienHe").equals(message))
            .findFirst().orElseThrow().get("traLoi"));
        ManagementService.settings(admin,Map.of("store.hours","Giờ kiểm thử DAO"));
        assertEquals("Giờ kiểm thử DAO",CatalogService.settings().get("store.hours"));
        assertFalse(AccountService.activityLog().isEmpty());
    }

    @Test
    @DisplayName("TC-ORDER-008 / TC-ORDER-009 · Nhân viên tạo đơn nhiều dòng tại quầy và sao lưu/khôi phục dữ liệu")
    void counterOrderSupportsMultipleLinesAndBackupRestore() throws Exception {
        int a=product(5),b=product(4);
        String key=UUID.randomUUID().toString();
        var items=List.of(new OrderService.Item(b,1),new OrderService.Item(a,1),new OrderService.Item(a,1));
        int order=OrderService.staffOrder(staff,customer.customerId(),items,key,"Khách QA","0900000001","QA");
        assertEquals(order,OrderService.staffOrder(staff,customer.customerId(),items,key,"Khách QA","0900000001","QA"));
        assertEquals(2,OrderService.lines(order).size());
        assertEquals(3,stock(a));assertEquals(3,stock(b));
        String before=CatalogService.settings().get("store.name");
        String backup=BackupService.create(admin);
        Db.update("UPDATE dbo.CauHinh SET giaTri=N'QA changed' WHERE ten='store.name'");
        BackupService.restore(admin,backup,"KHOI PHUC");
        assertEquals(before,CatalogService.settings().get("store.name"));
        assertEquals(3,stock(a));
    }
}