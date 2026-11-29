SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF OBJECT_ID('dbo.TaiKhoan') IS NULL
    THROW 50000, N'Cần chạy file NoiThatClassic-DonGian.sql trước khi khởi động ứng dụng.', 1;
IF COL_LENGTH('dbo.TaiKhoan','hoTen') IS NULL ALTER TABLE dbo.TaiKhoan ADD hoTen nvarchar(100) NULL;
IF COL_LENGTH('dbo.TaiKhoan','email') IS NULL ALTER TABLE dbo.TaiKhoan ADD email varchar(150) NULL;
IF COL_LENGTH('dbo.TaiKhoan','sdt') IS NULL ALTER TABLE dbo.TaiKhoan ADD sdt varchar(15) NULL;
IF COL_LENGTH('dbo.TaiKhoan','phienBan') IS NULL ALTER TABLE dbo.TaiKhoan ADD phienBan int NOT NULL CONSTRAINT DF_TK_PhienBan DEFAULT 0;
IF COL_LENGTH('dbo.SanPham','hinhAnh') IS NULL ALTER TABLE dbo.SanPham ADD hinhAnh varchar(255) NULL;
IF COL_LENGTH('dbo.SanPham','dangBan') IS NULL ALTER TABLE dbo.SanPham ADD dangBan bit NOT NULL CONSTRAINT DF_SP_DangBan DEFAULT 1;
IF COL_LENGTH('dbo.SanPham','giaVon') IS NULL ALTER TABLE dbo.SanPham ADD giaVon decimal(18,2) NULL;
IF COL_LENGTH('dbo.ChiTietDonHang','giaVonLucDat') IS NULL ALTER TABLE dbo.ChiTietDonHang ADD giaVonLucDat decimal(18,2) NULL;
IF COL_LENGTH('dbo.DonHang','khoaDatHang') IS NULL ALTER TABLE dbo.DonHang ADD khoaDatHang varchar(64) NULL;
IF COL_LENGTH('dbo.DonHang','maCoSo') IS NULL ALTER TABLE dbo.DonHang ADD maCoSo int NULL;
IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE name='UX_DH_KhoaDat')
    EXEC(N'CREATE UNIQUE INDEX UX_DH_KhoaDat ON dbo.DonHang(khoaDatHang) WHERE khoaDatHang IS NOT NULL');
IF OBJECT_ID('dbo.CoSo') IS NULL CREATE TABLE dbo.CoSo(
    maCoSo int IDENTITY PRIMARY KEY, tenCoSo nvarchar(150) NOT NULL,
    diaChi nvarchar(255) NOT NULL, sdt varchar(15) NOT NULL, hoatDong bit NOT NULL DEFAULT 1);
IF OBJECT_ID('dbo.HoSoNhanVien') IS NULL CREATE TABLE dbo.HoSoNhanVien(
    maTaiKhoan int PRIMARY KEY REFERENCES dbo.TaiKhoan(maTaiKhoan), maCoSo int NULL REFERENCES dbo.CoSo(maCoSo),
    chucVu nvarchar(100) NULL, ngayVaoLam date NOT NULL DEFAULT CONVERT(date,SYSDATETIME()));
IF OBJECT_ID('dbo.NhatKy') IS NULL CREATE TABLE dbo.NhatKy(
    maNhatKy bigint IDENTITY PRIMARY KEY, maTaiKhoan int NULL,
    hanhDong nvarchar(100) NOT NULL, chiTiet nvarchar(1000) NULL,
    thoiGian datetime2 NOT NULL DEFAULT SYSDATETIME());
IF OBJECT_ID('dbo.CauHinh') IS NULL CREATE TABLE dbo.CauHinh(
    ten varchar(60) PRIMARY KEY, giaTri nvarchar(1000) NOT NULL);
IF OBJECT_ID('dbo.LienHe') IS NULL CREATE TABLE dbo.LienHe(
    maLienHe int IDENTITY PRIMARY KEY, hoTen nvarchar(100) NOT NULL, email varchar(150) NOT NULL,
    noiDung nvarchar(2000) NOT NULL, traLoi nvarchar(2000) NULL,
    ngayGui datetime2 NOT NULL DEFAULT SYSDATETIME(), maNhanVien int NULL REFERENCES dbo.TaiKhoan(maTaiKhoan));
IF OBJECT_ID('dbo.KhoiPhucMatKhau') IS NULL CREATE TABLE dbo.KhoiPhucMatKhau(
    maYeuCau int IDENTITY PRIMARY KEY, maTaiKhoan int NOT NULL REFERENCES dbo.TaiKhoan(maTaiKhoan),
    ghiChu nvarchar(500) NOT NULL, maBam varchar(255) NULL, hanDung datetime2 NULL,
    daDung bit NOT NULL DEFAULT 0, ngayTao datetime2 NOT NULL DEFAULT SYSDATETIME());
IF OBJECT_ID('dbo.BienDongKho') IS NULL CREATE TABLE dbo.BienDongKho(
    maBienDong bigint IDENTITY PRIMARY KEY, maSanPham int NOT NULL REFERENCES dbo.SanPham(maSanPham),
    maTaiKhoan int NULL REFERENCES dbo.TaiKhoan(maTaiKhoan), loai varchar(20) NOT NULL,
    thayDoi int NOT NULL, tonSau int NOT NULL, ghiChu nvarchar(500) NOT NULL,
    thoiGian datetime2 NOT NULL DEFAULT SYSDATETIME());
COMMIT;
