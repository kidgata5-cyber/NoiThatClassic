-- JAV102 - NoiThatClassic | SQL Server
USE master;
GO
IF DB_ID(N'NoiThatClassic') IS NULL
    EXEC(N'CREATE DATABASE [NoiThatClassic]');
GO
USE [NoiThatClassic];
GO
IF DB_NAME() <> N'NoiThatClassic'
    THROW 50001, N'Không thể kết nối tới CSDL NoiThatClassic.', 1;

IF EXISTS (SELECT 1 FROM sys.tables WHERE is_ms_shipped = 0)
    THROW 50002, N'CSDL đã có đối tượng. Script dừng để giữ nguyên dữ liệu.', 1;

SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET QUOTED_IDENTIFIER ON;
SET NUMERIC_ROUNDABORT OFF;

BEGIN TRY
    BEGIN TRANSACTION;

    CREATE TABLE dbo.NhomQuyen (
        maNhomQuyen int IDENTITY(1,1) NOT NULL,
        tenNhomQuyen nvarchar(50) NOT NULL,
        PRIMARY KEY (maNhomQuyen),
        UNIQUE (tenNhomQuyen)
    );

    CREATE TABLE dbo.TaiKhoan (
        maTaiKhoan int IDENTITY(1,1) NOT NULL,
        tenDangNhap varchar(100) NOT NULL,
        matKhauBam varchar(255) NOT NULL,
        trangThaiTaiKhoan bit NOT NULL DEFAULT (1),
        maNhomQuyen int NULL,
        PRIMARY KEY (maTaiKhoan),
        UNIQUE (tenDangNhap),
        FOREIGN KEY (maNhomQuyen) REFERENCES dbo.NhomQuyen (maNhomQuyen)
    );

    CREATE TABLE dbo.KhachHang (
        maKhachHang int IDENTITY(1,1) NOT NULL,
        maTaiKhoan int NOT NULL,
        hoTenKH nvarchar(100) NOT NULL,
        sdtKH varchar(15) NOT NULL,
        PRIMARY KEY (maKhachHang),
        UNIQUE (maTaiKhoan),
        FOREIGN KEY (maTaiKhoan) REFERENCES dbo.TaiKhoan (maTaiKhoan)
    );

    CREATE TABLE dbo.DiaChi (
        maDiaChi int IDENTITY(1,1) NOT NULL,
        maKhachHang int NOT NULL,
        diaChiChiTiet nvarchar(255) NOT NULL,
        macDinh bit NOT NULL DEFAULT (0),
        PRIMARY KEY (maDiaChi),
        FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang)
    );

    CREATE TABLE dbo.DanhMuc (
        maDanhMuc int IDENTITY(1,1) NOT NULL,
        tenDanhMuc nvarchar(100) NOT NULL,
        PRIMARY KEY (maDanhMuc)
    );

    CREATE TABLE dbo.SanPham (
        maSanPham int IDENTITY(1,1) NOT NULL,
        maDanhMuc int NOT NULL,
        tenSanPham nvarchar(150) NOT NULL,
        moTa nvarchar(max) NULL,
        giaBan decimal(18,2) NOT NULL,
        soLuongTon int NOT NULL DEFAULT (0),
        PRIMARY KEY (maSanPham),
        FOREIGN KEY (maDanhMuc) REFERENCES dbo.DanhMuc (maDanhMuc),
        CHECK (giaBan >= 0),
        CHECK (soLuongTon >= 0)
    );

    CREATE TABLE dbo.GioHang (
        maGioHang int IDENTITY(1,1) NOT NULL,
        maKhachHang int NOT NULL,
        PRIMARY KEY (maGioHang),
        UNIQUE (maKhachHang),
        FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang)
    );

    CREATE TABLE dbo.ChiTietGioHang (
        maCTGioHang int IDENTITY(1,1) NOT NULL,
        maGioHang int NOT NULL,
        maSanPham int NOT NULL,
        soLuong int NOT NULL,
        PRIMARY KEY (maCTGioHang),
        FOREIGN KEY (maGioHang) REFERENCES dbo.GioHang (maGioHang),
        FOREIGN KEY (maSanPham) REFERENCES dbo.SanPham (maSanPham),
        CHECK (soLuong > 0),
        UNIQUE (maGioHang, maSanPham)
    );

    CREATE TABLE dbo.DonHang (
        maDonHang int IDENTITY(1,1) NOT NULL,
        maKhachHang int NOT NULL,
        maNhanVien int NULL,
        ngayDat datetime2(0) NOT NULL DEFAULT (SYSDATETIME()),
        trangThaiDon varchar(24) NOT NULL,
        tenNguoiNhan nvarchar(100) NOT NULL,
        sdtNguoiNhan varchar(15) NOT NULL,
        diaChiGiao nvarchar(255) NOT NULL,
        phuongThucThanhToan varchar(24) NOT NULL,
        trangThaiThanhToan varchar(24) NOT NULL,
        PRIMARY KEY (maDonHang),
        FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang),
        FOREIGN KEY (maNhanVien) REFERENCES dbo.TaiKhoan (maTaiKhoan)
    );

    CREATE TABLE dbo.ChiTietDonHang (
        maCTDonHang int IDENTITY(1,1) NOT NULL,
        maDonHang int NOT NULL,
        maSanPham int NOT NULL,
        soLuongDat int NOT NULL,
        donGiaLucDat decimal(18,2) NOT NULL,
        PRIMARY KEY (maCTDonHang),
        FOREIGN KEY (maDonHang) REFERENCES dbo.DonHang (maDonHang),
        FOREIGN KEY (maSanPham) REFERENCES dbo.SanPham (maSanPham),
        CHECK (soLuongDat > 0),
        CHECK (donGiaLucDat >= 0)
    );

    CREATE TABLE dbo.DanhGia (
        maDanhGia int IDENTITY(1,1) NOT NULL,
        maKhachHang int NOT NULL,
        maSanPham int NOT NULL,
        soSao tinyint NOT NULL,
        noiDung nvarchar(1000) NULL,
        ngayDanhGia datetime2(0) NOT NULL DEFAULT (SYSDATETIME()),
        PRIMARY KEY (maDanhGia),
        FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang),
        FOREIGN KEY (maSanPham) REFERENCES dbo.SanPham (maSanPham),
        CHECK (soSao BETWEEN 1 AND 5)
    );

    CREATE TABLE dbo.YeuCauDoiTra (
        maYeuCau int IDENTITY(1,1) NOT NULL,
        maCTDonHang int NOT NULL,
        lyDo nvarchar(500) NOT NULL,
        trangThaiXuLy varchar(24) NOT NULL,
        ngayYeuCau datetime2(0) NOT NULL DEFAULT (SYSDATETIME()),
        PRIMARY KEY (maYeuCau),
        FOREIGN KEY (maCTDonHang) REFERENCES dbo.ChiTietDonHang (maCTDonHang)
    );

    CREATE TABLE dbo.PhieuNhap (
        maPhieuNhap int IDENTITY(1,1) NOT NULL,
        ngayNhap datetime2(0) NOT NULL DEFAULT (SYSDATETIME()),
        ghiChu nvarchar(500) NULL,
        PRIMARY KEY (maPhieuNhap)
    );

    CREATE TABLE dbo.ChiTietPhieuNhap (
        maCTPhieuNhap int IDENTITY(1,1) NOT NULL,
        maPhieuNhap int NOT NULL,
        maSanPham int NOT NULL,
        soLuongNhap int NOT NULL,
        giaNhap decimal(18,2) NOT NULL,
        PRIMARY KEY (maCTPhieuNhap),
        FOREIGN KEY (maPhieuNhap) REFERENCES dbo.PhieuNhap (maPhieuNhap),
        FOREIGN KEY (maSanPham) REFERENCES dbo.SanPham (maSanPham),
        CHECK (soLuongNhap > 0),
        CHECK (giaNhap >= 0)
    );

    CREATE UNIQUE INDEX UX_DiaChi_MacDinh ON dbo.DiaChi (maKhachHang) WHERE macDinh = 1;

    -- Các giá trị mật khẩu bên dưới là placeholder vô hiệu.
    -- Khi tích hợp Java, thay bằng chuỗi băm do chính ứng dụng tạo.
    INSERT dbo.NhomQuyen (tenNhomQuyen) VALUES (N'Admin'), (N'Quản lý'), (N'Nhân viên');

    INSERT dbo.TaiKhoan (tenDangNhap, matKhauBam, maNhomQuyen)
    SELECT CASE tenNhomQuyen WHEN N'Admin' THEN 'admin' WHEN N'Quản lý' THEN 'quanly' ELSE 'nhanvien' END,
           '!CHUA_CAU_HINH_MAT_KHAU!', maNhomQuyen
    FROM dbo.NhomQuyen;
    INSERT dbo.TaiKhoan (tenDangNhap, matKhauBam) VALUES ('khachhang', '!CHUA_CAU_HINH_MAT_KHAU!');
    DECLARE @khachTaiKhoan int = CONVERT(int, SCOPE_IDENTITY());
    DECLARE @xuLy int = (SELECT maTaiKhoan FROM dbo.TaiKhoan WHERE tenDangNhap = 'nhanvien');

    INSERT dbo.KhachHang (maTaiKhoan, hoTenKH, sdtKH)
    VALUES (@khachTaiKhoan, N'Nguyễn Văn An', '0900000001');
    DECLARE @khach int = CONVERT(int, SCOPE_IDENTITY());

    INSERT dbo.DiaChi (maKhachHang, diaChiChiTiet, macDinh)
    VALUES (@khach, N'12 Đường Mẫu, TP. Hồ Chí Minh', 1);
    INSERT dbo.GioHang (maKhachHang) VALUES (@khach);
    DECLARE @gio int = CONVERT(int, SCOPE_IDENTITY());

    INSERT dbo.DanhMuc (tenDanhMuc) VALUES (N'Bàn');
    DECLARE @dmBan int = CONVERT(int, SCOPE_IDENTITY());
    INSERT dbo.DanhMuc (tenDanhMuc) VALUES (N'Ghế'), (N'Tủ');
    DECLARE @dmGhe int = (SELECT maDanhMuc FROM dbo.DanhMuc WHERE tenDanhMuc = N'Ghế');

    INSERT dbo.SanPham (maDanhMuc, tenSanPham, moTa, giaBan, soLuongTon)
    VALUES (@dmBan, N'Bàn gỗ Classic', N'Bàn ăn mặt gỗ', 2000000, 9);
    DECLARE @ban int = CONVERT(int, SCOPE_IDENTITY());
    INSERT dbo.SanPham (maDanhMuc, tenSanPham, giaBan, soLuongTon)
    VALUES (@dmGhe, N'Ghế gỗ Classic', 500000, 18);
    DECLARE @ghe int = CONVERT(int, SCOPE_IDENTITY());

    INSERT dbo.ChiTietGioHang (maGioHang, maSanPham, soLuong) VALUES (@gio, @ghe, 1);

    INSERT dbo.PhieuNhap (ghiChu) VALUES (N'Phiếu nhập mẫu');
    DECLARE @phieu int = CONVERT(int, SCOPE_IDENTITY());
    INSERT dbo.ChiTietPhieuNhap (maPhieuNhap, maSanPham, soLuongNhap, giaNhap)
    VALUES (@phieu, @ban, 10, 1450000), (@phieu, @ghe, 20, 320000);

    INSERT dbo.DonHang (maKhachHang, maNhanVien, trangThaiDon, tenNguoiNhan, sdtNguoiNhan,
                       diaChiGiao, phuongThucThanhToan, trangThaiThanhToan)
    VALUES (@khach, @xuLy, 'DA_GIAO', N'Nguyễn Văn An', '0900000001',
            N'12 Đường Mẫu, TP. Hồ Chí Minh', 'COD', 'DA_THANH_TOAN');
    DECLARE @don int = CONVERT(int, SCOPE_IDENTITY());
    INSERT dbo.ChiTietDonHang (maDonHang, maSanPham, soLuongDat, donGiaLucDat)
    VALUES (@don, @ban, 1, 2000000), (@don, @ghe, 2, 500000);

    INSERT dbo.DanhGia (maKhachHang, maSanPham, soSao, noiDung)
    VALUES (@khach, @ban, 5, N'Bàn chắc chắn và đúng kích thước.');
    INSERT dbo.YeuCauDoiTra (maCTDonHang, lyDo, trangThaiXuLy)
    SELECT maCTDonHang, N'Ghế bị trầy khi nhận hàng', 'CHO_XU_LY'
    FROM dbo.ChiTietDonHang WHERE maDonHang = @don AND maSanPham = @ghe;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;

SELECT DB_NAME() AS TenCSDL, COUNT(*) AS SoBang FROM sys.tables WHERE is_ms_shipped = 0;
GO
