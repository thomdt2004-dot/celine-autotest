IF DB_ID(N'CelineClossetDB') IS NULL
BEGIN
    CREATE DATABASE CelineClossetDB;
END
GO
USE CelineClossetDB;
GO

IF OBJECT_ID('dbo.THANH_TOAN','U') IS NOT NULL DROP TABLE dbo.THANH_TOAN;
IF OBJECT_ID('dbo.CHI_TIET_DON_HANG','U') IS NOT NULL DROP TABLE dbo.CHI_TIET_DON_HANG;
IF OBJECT_ID('dbo.DON_HANG','U') IS NOT NULL DROP TABLE dbo.DON_HANG;
IF OBJECT_ID('dbo.CHI_TIET_GIO_HANG','U') IS NOT NULL DROP TABLE dbo.CHI_TIET_GIO_HANG;
IF OBJECT_ID('dbo.GIO_HANG','U') IS NOT NULL DROP TABLE dbo.GIO_HANG;
IF OBJECT_ID('dbo.SAN_PHAM','U') IS NOT NULL DROP TABLE dbo.SAN_PHAM;
IF OBJECT_ID('dbo.DANH_MUC','U') IS NOT NULL DROP TABLE dbo.DANH_MUC;
IF OBJECT_ID('dbo.TAI_KHOAN','U') IS NOT NULL DROP TABLE dbo.TAI_KHOAN;
GO

CREATE TABLE dbo.TAI_KHOAN (
    maTK INT IDENTITY(1,1) PRIMARY KEY,
    hoTen NVARCHAR(50) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,
    matKhau VARCHAR(255) NOT NULL,
    soDienThoai VARCHAR(10) NULL,
    diaChiMacDinh NVARCHAR(255) NULL,
    hinhDaiDien VARCHAR(255) NULL,
    vaiTro VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    trangThai TINYINT NOT NULL DEFAULT 1,
    ngayTao DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT CK_TAI_KHOAN_VAITRO CHECK (vaiTro IN ('CUSTOMER','STAFF','MANAGER','ADMIN'))
);
GO

CREATE TABLE dbo.DANH_MUC (
    maDM INT IDENTITY(1,1) PRIMARY KEY,
    tenDM NVARCHAR(100) NOT NULL,
    moTa NVARCHAR(200) NULL,
    trangThai TINYINT NOT NULL DEFAULT 1
);
GO

CREATE TABLE dbo.SAN_PHAM (
    maSP INT IDENTITY(1,1) PRIMARY KEY,
    tenSP NVARCHAR(100) NOT NULL,
    moTa NVARCHAR(1000) NULL,
    donGia DECIMAL(10,2) NOT NULL,
    soLuongTon INT NOT NULL DEFAULT 0,
    trangThai TINYINT NOT NULL DEFAULT 1,
    maDM INT NOT NULL,
    hinhAnh VARCHAR(255) NULL,
    mauSac NVARCHAR(50) NULL,
    kichThuoc VARCHAR(50) NULL,
    chatLieu NVARCHAR(100) NULL,
    ngayTao DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_SAN_PHAM_DANH_MUC FOREIGN KEY (maDM) REFERENCES dbo.DANH_MUC(maDM)
);
GO

CREATE TABLE dbo.GIO_HANG (
    maGH INT IDENTITY(1,1) PRIMARY KEY,
    maTK INT NOT NULL,
    ngayTao DATETIME NOT NULL DEFAULT GETDATE(),
    trangThai TINYINT NOT NULL DEFAULT 1,
    CONSTRAINT FK_GIO_HANG_TAI_KHOAN FOREIGN KEY (maTK) REFERENCES dbo.TAI_KHOAN(maTK)
);
GO

CREATE TABLE dbo.CHI_TIET_GIO_HANG (
    maCTGH INT IDENTITY(1,1) PRIMARY KEY,
    maGH INT NOT NULL,
    maSP INT NOT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(10,2) NOT NULL,
    giamGia DECIMAL(10,2) NOT NULL DEFAULT 0,
    thanhTien DECIMAL(10,2) NOT NULL,
    CONSTRAINT FK_CTGH_GIO_HANG FOREIGN KEY (maGH) REFERENCES dbo.GIO_HANG(maGH),
    CONSTRAINT FK_CTGH_SAN_PHAM FOREIGN KEY (maSP) REFERENCES dbo.SAN_PHAM(maSP),
    CONSTRAINT UQ_CTGH UNIQUE(maGH,maSP)
);
GO

CREATE TABLE dbo.DON_HANG (
    maDH INT IDENTITY(1,1) PRIMARY KEY,
    ngayDat DATETIME NOT NULL DEFAULT GETDATE(),
    tongTien DECIMAL(10,2) NOT NULL,
    trangThai NVARCHAR(30) NOT NULL DEFAULT N'Chờ xác nhận',
    phuongThucThanhToan VARCHAR(20) NOT NULL DEFAULT 'COD',
    maTK INT NOT NULL,
    hoTenNhan NVARCHAR(50) NULL,
    soDienThoaiNhan VARCHAR(10) NULL,
    diaChiNhan NVARCHAR(255) NULL,
    ghiChu NVARCHAR(255) NULL,
    CONSTRAINT FK_DON_HANG_TAI_KHOAN FOREIGN KEY (maTK) REFERENCES dbo.TAI_KHOAN(maTK)
);
GO

CREATE TABLE dbo.CHI_TIET_DON_HANG (
    maCTDH INT IDENTITY(1,1) PRIMARY KEY,
    maDH INT NOT NULL,
    maSP INT NOT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(10,2) NOT NULL,
    thanhTien DECIMAL(10,2) NOT NULL,
    CONSTRAINT FK_CTDH_DON_HANG FOREIGN KEY (maDH) REFERENCES dbo.DON_HANG(maDH),
    CONSTRAINT FK_CTDH_SAN_PHAM FOREIGN KEY (maSP) REFERENCES dbo.SAN_PHAM(maSP)
);
GO

CREATE TABLE dbo.THANH_TOAN (
    maTT INT IDENTITY(1,1) PRIMARY KEY,
    maDH INT NOT NULL,
    phuongThuc VARCHAR(20) NOT NULL,
    soTien DECIMAL(10,2) NOT NULL,
    ngayThanhToan DATETIME NULL,
    trangThai VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT FK_THANH_TOAN_DON_HANG FOREIGN KEY (maDH) REFERENCES dbo.DON_HANG(maDH)
);
GO

INSERT INTO dbo.TAI_KHOAN (hoTen,email,matKhau,soDienThoai,vaiTro,trangThai) VALUES
(N'Quản trị Celine','admin@celineclosset.vn','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9','0900000001','ADMIN',1),
(N'Nhân viên bán hàng','staff@celineclosset.vn','10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6','0900000002','STAFF',1),
(N'Khách hàng demo','customer@demo.vn','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','0900000003','CUSTOMER',1);
GO

INSERT INTO dbo.DANH_MUC (tenDM,moTa,trangThai) VALUES
(N'Đầm công sở',N'Thiết kế nữ tính, thanh lịch cho văn phòng.',1),
(N'Áo kiểu',N'Áo blouse, sơ mi và áo nhẹ nhàng.',1),
(N'Chân váy',N'Chân váy chữ A, midi, xếp ly.',1),
(N'Set phối',N'Các set phối sẵn theo phong cách Celine Closset.',1),
(N'Phụ kiện',N'Túi, khăn, thắt lưng và phụ kiện.',1);
GO

INSERT INTO dbo.SAN_PHAM (tenSP,moTa,donGia,soLuongTon,trangThai,maDM,hinhAnh,mauSac,kichThuoc,chatLieu) VALUES
(N'Đầm Midi Khúc Điền Viên',N'Đầm midi caro xanh dịu, dáng thắt eo nhẹ, phù hợp đi làm và dạo phố.',689000,32,1,1,'assets/images/product-01.svg',N'Xanh pastel','S,M,L',N'Cotton blend'),
(N'Áo Blouse Cổ Nơ Celine',N'Áo blouse cổ nơ mềm mại, phối cùng chân váy hoặc quần tây đều thanh lịch.',399000,45,1,2,'assets/images/product-02.svg',N'Kem','S,M,L',N'Lụa mờ'),
(N'Chân Váy Midi Nâu Olive',N'Dáng midi xếp ly nhẹ, gam nâu olive cổ điển.',459000,26,1,3,'assets/images/product-03.svg',N'Nâu olive','S,M,L',N'Tuytsi'),
(N'Set Sơ Mi Và Chân Váy Hạ Xanh',N'Set phối sẵn tone xanh rêu dịu, phù hợp phong cách vintage hiện đại.',829000,20,1,4,'assets/images/product-04.svg',N'Xanh rêu','S,M,L',N'Linen blend'),
(N'Đầm Linen Cổ Vuông',N'Đầm cổ vuông dáng suông nhẹ, tạo cảm giác thoải mái nhưng vẫn sang.',719000,18,1,1,'assets/images/product-05.svg',N'Be','S,M,L',N'Linen'),
(N'Áo Sơ Mi Tay Lửng',N'Áo sơ mi tay lửng basic, dễ phối đồ mỗi ngày.',359000,50,1,2,'assets/images/product-06.svg',N'Trắng','S,M,L,XL',N'Kate Ý'),
(N'Túi Mini Classic',N'Túi xách mini form cứng cho outfit nữ tính.',499000,15,1,5,'assets/images/product-07.svg',N'Đen','FREESIZE',N'Da PU'),
(N'Đầm Đen Cổ Điển',N'Đầm đen tối giản, tinh tế cho tiệc nhẹ và công sở.',759000,24,1,1,'assets/images/product-08.svg',N'Đen','S,M,L',N'Tuytsi co giãn');
GO

INSERT INTO dbo.GIO_HANG (maTK,trangThai) VALUES (3,1);
GO

-- Dữ liệu mẫu bổ sung cho chức năng quản lý giỏ hàng và theo dõi đơn hàng
INSERT INTO dbo.CHI_TIET_GIO_HANG(maGH,maSP,soLuong,donGia,giamGia,thanhTien) VALUES
(1,1,1,689000,0,689000),
(1,2,2,399000,0,798000);
GO

INSERT INTO dbo.DON_HANG(tongTien,trangThai,phuongThucThanhToan,maTK,hoTenNhan,soDienThoaiNhan,diaChiNhan,ghiChu) VALUES
(1148000,N'Đang chuẩn bị','COD',3,N'Khách hàng demo','0900000003',N'12 Nguyễn Tất Thành, Phan Thiết',N'Giao giờ hành chính'),
(759000,N'Đang giao','COD',3,N'Khách hàng demo','0900000003',N'12 Nguyễn Tất Thành, Phan Thiết',N'Gọi trước khi giao');
GO

INSERT INTO dbo.CHI_TIET_DON_HANG(maDH,maSP,soLuong,donGia,thanhTien) VALUES
(1,1,1,689000,689000),
(1,3,1,459000,459000),
(2,8,1,759000,759000);
GO

INSERT INTO dbo.THANH_TOAN(maDH,phuongThuc,soTien,trangThai) VALUES
(1,'COD',1148000,'PENDING'),
(2,'COD',759000,'PENDING');
GO
