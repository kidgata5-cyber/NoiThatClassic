package vn.classic.db;

import java.io.*;
import java.nio.charset.StandardCharsets;
import vn.classic.security.Password;

public final class Migrations {
    private Migrations() {}
    public static void run() throws Exception {
        if (!Boolean.parseBoolean(Db.setting("db.migrate"))) return;
        try (var c = Db.open(); var s = c.createStatement()) {
            s.execute("EXEC sp_getapplock @Resource=N'ClassicSchema', @LockMode='Exclusive', @LockOwner='Session', @LockTimeout=30000");
            try (InputStream in = Migrations.class.getResourceAsStream("/migration.sql")) {
                if (in == null) throw new IOException("Missing migration.sql");
                s.execute(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        Db.transaction(c -> {
            String[] names={"Bàn gỗ Classic","Ghế gỗ Classic","Bàn ăn chữ nhật Kumo","Bàn ăn tròn Nami","Bàn console Rei","Bàn làm việc Aki","Bàn trà oval Sora",
                "Đèn bàn giấy Akari","Đèn sàn vòm Kage","Đôn vải Mochi","Ghế ăn đan mây Yui","Ghế bar Gaku","Ghế gấp Tori","Ghế thư giãn Mori",
                "Giường thấp Tsubaki","Kệ ô vuông Hako","Kệ sách Shiro","Sofa hai chỗ Yume","Tủ áo hai cánh Hana","Tủ đầu giường Tsuki","Tủ giày Iro","Tủ TV Sumi"};
            for(int i=0;i<names.length;i++)Db.update(c,"UPDATE dbo.SanPham SET hinhAnh=? WHERE tenSanPham=? AND hinhAnh IS NULL","product-"+(i+1)+".jpg",names[i]);
            Db.update(c,"UPDATE t SET hoTen=COALESCE(t.hoTen,k.hoTenKH),sdt=COALESCE(t.sdt,k.sdtKH) FROM dbo.TaiKhoan t JOIN dbo.KhachHang k ON k.maTaiKhoan=t.maTaiKhoan");
            Db.update(c, """
                UPDATE s SET giaVon=v.giaNhap FROM dbo.SanPham s
                CROSS APPLY(SELECT TOP 1 giaNhap FROM dbo.ChiTietPhieuNhap n
                            WHERE n.maSanPham=s.maSanPham ORDER BY n.maCTPhieuNhap DESC) v
                WHERE s.giaVon IS NULL
                """);
            for (String[] config : new String[][]{
                {"store.name","Classic Living"}, {"store.email",""}, {"store.phone",""}, {"store.address",""},
                {"store.hours","Thứ Hai – Chủ Nhật, 08:00 – 20:00"}}) {
                Db.update(c,"IF NOT EXISTS(SELECT 1 FROM dbo.CauHinh WHERE ten=?) INSERT dbo.CauHinh(ten,giaTri) VALUES(?,?)",
                    config[0], config[0], config[1]);
            }
            for(String username:new String[]{"admin","quanly","nhanvien","khachhang"}){
                if(!Db.rows(c,"SELECT 1 FROM dbo.TaiKhoan WHERE tenDangNhap=? AND matKhauBam='!CHUA_CAU_HINH_MAT_KHAU!'",username).isEmpty())
                    Db.update(c,"UPDATE dbo.TaiKhoan SET matKhauBam=? WHERE tenDangNhap=? AND matKhauBam='!CHUA_CAU_HINH_MAT_KHAU!'",
                        Password.hash("123456"),username);
            }
            return null;
        });
    }
}
