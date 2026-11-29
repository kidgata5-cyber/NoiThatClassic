-- Dữ liệu mẫu bổ sung cho Nội thất Classic. Có thể chạy lại.
USE [NoiThatClassic];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRANSACTION;

DECLARE @Mau TABLE (
    danhMuc nvarchar(100),
    tenSanPham nvarchar(150) PRIMARY KEY,
    giaBan decimal(18,2),
    soLuongTon int,
    moTa nvarchar(500)
);

INSERT @Mau VALUES
    (N'Bàn', N'Bàn ăn tròn Nami', 3290000, 14, N'Bàn tròn gỗ sồi, đường kính 100 cm, dành cho bốn người.'),
    (N'Bàn', N'Bàn ăn chữ nhật Kumo', 5190000, 8, N'Mặt bàn màu óc chó, kích thước 160 × 80 cm, đủ chỗ cho sáu người.'),
    (N'Bàn', N'Bàn trà oval Sora', 1890000, 16, N'Bàn thấp bo tròn mép, phù hợp với sofa băng.'),
    (N'Bàn', N'Bàn làm việc Aki', 2490000, 12, N'Bàn gỗ sáng 120 × 55 cm cho góc làm việc tại nhà.'),
    (N'Bàn', N'Bàn console Rei', 2190000, 10, N'Mặt bàn hẹp 100 × 30 cm, phù hợp với lối vào.'),
    (N'Ghế', N'Ghế gấp Tori', 690000, 24, N'Ghế gỗ gấp gọn, có đệm ngồi tháo rời.'),
    (N'Ghế', N'Ghế ăn đan mây Yui', 1190000, 20, N'Tựa lưng đan mây tự nhiên trên khung gỗ sáng.'),
    (N'Ghế', N'Ghế thư giãn Mori', 2790000, 9, N'Ghế tựa bọc vải xanh rêu, tay vịn gỗ.'),
    (N'Ghế', N'Ghế bar Gaku', 890000, 15, N'Ghế cao gỗ tự nhiên có gác chân, phù hợp bàn đảo bếp.'),
    (N'Sofa', N'Sofa hai chỗ Yume', 6290000, 6, N'Sofa băng rộng 150 cm, bọc vải màu kem.'),
    (N'Tủ', N'Kệ ô vuông Hako', 1990000, 14, N'Kệ thấp chia ô để sách, giỏ vải hoặc đồ chơi.'),
    (N'Tủ', N'Kệ sách Shiro', 2690000, 11, N'Kệ đứng nhiều tầng phối trắng và gỗ sáng.'),
    (N'Tủ', N'Tủ TV Sumi', 4390000, 7, N'Tủ TV thấp với cửa nan và lỗ đi dây phía sau.'),
    (N'Tủ', N'Tủ giày Iro', 2290000, 13, N'Tủ giày dáng gọn cho lối vào và căn hộ nhỏ.'),
    (N'Tủ', N'Tủ áo hai cánh Hana', 6690000, 5, N'Tủ gỗ sáng với thanh treo và ngăn gấp quần áo.'),
    (N'Giường', N'Giường thấp Tsubaki', 5790000, 6, N'Khung giường gỗ dáng thấp, kích thước nệm 160 × 200 cm.'),
    (N'Tủ', N'Tủ đầu giường Tsuki', 1290000, 18, N'Tủ đầu giường một ngăn kéo, cạnh bo nhẹ.'),
    (N'Ghế', N'Đôn vải Mochi', 990000, 13, N'Đôn bọc vải linen màu kem, dùng làm ghế phụ hoặc gác chân.'),
    (N'Đèn', N'Đèn sàn vòm Kage', 1890000, 9, N'Thân kim loại đen, chụp đèn vải và ánh sáng ấm.'),
    (N'Đèn', N'Đèn bàn giấy Akari', 790000, 17, N'Chụp giấy dáng tròn cho ánh sáng tán dịu.');

INSERT dbo.DanhMuc(tenDanhMuc)
SELECT DISTINCT m.danhMuc FROM @Mau m
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.DanhMuc d WITH(UPDLOCK,HOLDLOCK)
    WHERE d.tenDanhMuc=m.danhMuc
);

INSERT dbo.SanPham(maDanhMuc,tenSanPham,moTa,giaBan,soLuongTon)
SELECT d.maDanhMuc,m.tenSanPham,m.moTa,m.giaBan,m.soLuongTon
FROM @Mau m
CROSS APPLY (
    SELECT TOP 1 maDanhMuc FROM dbo.DanhMuc WHERE tenDanhMuc=m.danhMuc ORDER BY maDanhMuc
) d
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.SanPham s WITH(UPDLOCK,HOLDLOCK)
    WHERE s.tenSanPham=m.tenSanPham
);
DECLARE @DaThem int=@@ROWCOUNT;

COMMIT TRANSACTION;

SELECT @DaThem AS SanPhamMoi, (SELECT COUNT(*) FROM dbo.SanPham) AS TongSanPham;
GO
