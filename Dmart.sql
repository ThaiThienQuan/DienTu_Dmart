create database Dmart;
go
use Dmart;
GO

CREATE TABLE Accounts
(
    Username NVARCHAR(50) NOT NULL,
    Password NVARCHAR(50) NOT NULL,
    Fullname NVARCHAR(50) NOT NULL,
    Email NVARCHAR(50) NOT NULL,

    CONSTRAINT PK_Accounts
    PRIMARY KEY (Username)
);
GO
CREATE TABLE Categories
(
    Id CHAR(4) NOT NULL,
    Name NVARCHAR(50) NOT NULL,

    CONSTRAINT PK_Categories
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Roles
(
    Id NVARCHAR(10) NOT NULL,
    Name NVARCHAR(50) NOT NULL,

    CONSTRAINT PK_Roles
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Products
(
    Id INT IDENTITY(1,1) NOT NULL,
    Name NVARCHAR(50) NOT NULL,
    Image NVARCHAR(50) NOT NULL,
    Price INT NOT NULL,
    CreateDate DATE NOT NULL,
    Available BIT NOT NULL,
    CategoryId CHAR(4) NOT NULL,

    CONSTRAINT PK_Products
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Authorities
(
    Id INT IDENTITY(1,1) NOT NULL,
    Username NVARCHAR(50) NOT NULL,
    RoleId NVARCHAR(10) NOT NULL,

    CONSTRAINT PK_Authorities
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Comments
(
    Id INT IDENTITY(1,1) NOT NULL,
    Username NVARCHAR(50) NOT NULL,
    Contents NVARCHAR(50),
    [Date] DATETIME,

    CONSTRAINT PK_Comments
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Manufactures
(
    Id INT IDENTITY(1,1) NOT NULL,
    Name NVARCHAR(50) NOT NULL,
    Logo NVARCHAR(50) NOT NULL,
    Banner NVARCHAR(50) NOT NULL,
    Description NVARCHAR(50) NOT NULL,

    CONSTRAINT PK_Manufactures
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Orders
(
    Id BIGINT IDENTITY(1,1) NOT NULL,
    Username NVARCHAR(50) NOT NULL,
    Phone NVARCHAR(10) NOT NULL,
    CreateDate DATETIME NOT NULL,
    Address NVARCHAR(100) NOT NULL,

    CONSTRAINT PK_Orders
    PRIMARY KEY (Id)
);
GO
CREATE TABLE OrderDetails
(
    Id BIGINT IDENTITY(1,1) NOT NULL,
    OrderId BIGINT NOT NULL,
    ProductId INT NOT NULL,
    Price INT NOT NULL,
    Quantity INT NOT NULL,

    CONSTRAINT PK_OrderDetails
    PRIMARY KEY (Id)
);
GO
CREATE TABLE Product_Distribute
(
    Id INT IDENTITY(1,1) NOT NULL,
    Manu_id INT NOT NULL,
    Product_id INT NOT NULL,
    Product_image NVARCHAR(50) NOT NULL,
    Description NVARCHAR(50) NOT NULL,

    CONSTRAINT PK_Product_Distribute
    PRIMARY KEY (Id)
);
GO
ALTER TABLE Products
ADD CONSTRAINT FK_Categories_Products
FOREIGN KEY (CategoryId)
REFERENCES Categories(Id);
GO
ALTER TABLE Authorities
ADD CONSTRAINT FK_Authorities_Accounts
FOREIGN KEY (Username)
REFERENCES Accounts(Username)
ON UPDATE CASCADE
ON DELETE CASCADE;
GO
ALTER TABLE Authorities
ADD CONSTRAINT FK_Authorities_Roles
FOREIGN KEY (RoleId)
REFERENCES Roles(Id)
ON UPDATE CASCADE
ON DELETE CASCADE;
GO
ALTER TABLE Comments
ADD CONSTRAINT FK_Comments_Accounts
FOREIGN KEY (Username)
REFERENCES Accounts(Username);
GO
ALTER TABLE Orders
ADD CONSTRAINT FK_Orders_Accounts
FOREIGN KEY (Username)
REFERENCES Accounts(Username)
ON UPDATE CASCADE
ON DELETE CASCADE;
GO
ALTER TABLE OrderDetails
ADD CONSTRAINT FK_OrderDetails_Orders
FOREIGN KEY (OrderId)
REFERENCES Orders(Id)
ON UPDATE CASCADE
ON DELETE CASCADE;
GO
ALTER TABLE OrderDetails
ADD CONSTRAINT FK_OrderDetails_Products
FOREIGN KEY (ProductId)
REFERENCES Products(Id)
ON UPDATE CASCADE;
GO
ALTER TABLE Product_Distribute
ADD CONSTRAINT FK_Product_Distribute_Manufactures
FOREIGN KEY (Manu_id)
REFERENCES Manufactures(Id);
GO
ALTER TABLE Product_Distribute
ADD CONSTRAINT FK_Product_Distribute_Products
FOREIGN KEY (Product_id)
REFERENCES Products(Id);
GO
/* =========================================
   1. INSERT 6 ACCOUNTS
   ========================================= */

INSERT INTO Accounts (Username, Password, Fullname, Email)
VALUES
(N'Acc1', N'123', N'Nguyễn Văn Tèo', N'teonv@gmail.com'),
(N'khachhang01', N'123456', N'Nguyễn Văn An', N'an01@gmail.com'),
(N'khachhang02', N'123456', N'Trần Thị Bình', N'binh02@gmail.com'),
(N'khachhang03', N'123456', N'Lê Văn Cường', N'cuong03@gmail.com'),
(N'nhanvien01', N'123456', N'Phạm Minh Đức', N'duc01@gmail.com'),
(N'quanly01', N'123456', N'Hoàng Thị Mai', N'mai01@gmail.com');
GO
INSERT INTO Roles(Id, Name)
VALUES
(N'CUST', N'Customers'),
(N'Admin', N'Admin'),
(N'STAF', N'Staffs');
go
INSERT INTO Manufactures
(Name, Logo, Banner, Description)
VALUES
(N'Samsung', N'samsung.png',
 N'banner.png', N'Nhà sản xuất Samsung');
 go
 INSERT INTO Categories(Id, Name)
VALUES
(N'1000', N'Điện thoại Samsung'),
(N'1001', N'Điện thoại Apple'),
(N'1002', N'Laptop Apple'),
(N'1003', N'Điện thoại Xiaomi'),
(N'1004', N'Ipap Apple'),
(N'1005', N'Laptop HP'),
(N'1006', N'Laptop Asus');
 INSERT INTO Products
(Name, Image, Price, CreateDate, Available, CategoryId)
VALUES
-- 1. Điện thoại Samsung (CategoryId: 1000)\
(N'Điện Thoại SamSung Galaxy 20', N'ss-20.jpg', 210000, CAST(N'1985-11-28' AS Date), 0, N'1000'),
(N'Điện Thoại SamSung Galaxy A20S', N'ss-20.jpg', 190000, CAST(N'1980-03-29' AS Date), 0, N'1000'),
(N'Điện Thoại SamSung Note', N'ss-a20s.jpg', 190000, CAST(N'1982-12-18' AS Date), 0, N'1000'),
(N'Samsung Galaxy A20', N'samsung.jpg',5000000, CAST(N'2026-01-01' as DATE), 1, '1000'),
(N'Samsung Galaxy S24 Ultra', N'samsung-s24-ultra.jpg', 28000000, CAST(N'2026-01-02' AS DATE), 1, N'1000'),
(N'Samsung Galaxy S24+', N'samsung-s24-plus.jpg', 23000000, CAST(N'2026-01-03' AS DATE), 1, N'1000'),
(N'Samsung Galaxy S23 Ultra', N'samsung-s23-ultra.jpg', 25000000, CAST(N'2026-01-04' AS DATE), 1, N'1000'),
(N'Samsung Galaxy S23', N'samsung-s23.jpg', 16000000, CAST(N'2026-01-05' AS DATE), 0, N'1000'),
(N'Samsung Galaxy A55', N'samsung-a55.jpg', 9500000, CAST(N'2026-01-06' AS DATE), 1, N'1000'),
(N'Samsung Galaxy A35', N'samsung-a35.jpg', 7500000, CAST(N'2026-01-07' AS DATE), 1, N'1000'),
(N'Samsung Galaxy Z Flip5', N'samsung-z-flip5.jpg', 19000000, CAST(N'2026-01-08' AS DATE), 0, N'1000'),
(N'Samsung Galaxy Z Fold5', N'samsung-z-fold5.jpg', 35000000, CAST(N'2026-01-09' AS DATE), 1, N'1000'),

-- 2. Điện thoại Apple (CategoryId: 1001)
(N'Điện Thoại Iphone 8', N'ip-7.jpg', 380000, CAST(N'1988-08-27' AS Date), 1, N'1001'),
(N'Điện Thoại Iphone 6', N'ip-6.jpg', 60000, CAST(N'1973-06-14' AS Date), 1, N'1001'),
(N'Điện Thoại Iphone 7', N'ip-7.jpg', 80000, CAST(N'1976-03-10' AS Date), 0, N'1001'),
(N'iPhone 13', N'iphone.jpg',12000000, CAST(N'2026-01-01'as DATE), 1, '1001'),
(N'iPhone 15 Pro Max', N'iphone-15-pro-max.jpg', 29000000, CAST(N'2026-01-10' AS DATE), 1, N'1001'),
(N'iPhone 15 Pro', N'iphone-15-pro.jpg', 26000000, CAST(N'2026-01-11' AS DATE), 1, N'1001'),
(N'iPhone 15 Plus', N'iphone-15-plus.jpg', 22000000, CAST(N'2026-01-12' AS DATE), 0, N'1001'),
(N'iPhone 14 Pro Max', N'iphone-14-pro-max.jpg', 25000000, CAST(N'2026-01-13' AS DATE), 1, N'1001'),
(N'iPhone 14 Pro', N'iphone-14-pro.jpg', 22000000, CAST(N'2026-01-14' AS DATE), 1, N'1001'),
(N'iPhone 14', N'iphone-14.jpg', 17000000, CAST(N'2026-01-15' AS DATE), 0, N'1001'),
(N'iPhone 13 Pro Max', N'iphone-13-pro-max.jpg', 19000000, CAST(N'2026-01-16' AS DATE), 1, N'1001'),
(N'iPhone 12', N'iphone-12.jpg', 12000000, CAST(N'2026-01-17' AS DATE), 1, N'1001'),

-- 3. Laptop Apple (CategoryId: 1002)
(N'MacBook Air M1', N'macbook-air-m1.jpg', 18000000, CAST(N'2026-01-18' AS DATE), 1, N'1002'),
(N'MacBook Air M2', N'macbook-air-m2.jpg', 25000000, CAST(N'2026-01-19' AS DATE), 1, N'1002'),
(N'MacBook Air M3', N'macbook-air-m3.jpg', 29000000, CAST(N'2026-01-20' AS DATE), 0, N'1002'),
(N'MacBook Pro 14 M3', N'macbook-pro-14-m3.jpg', 42000000, CAST(N'2026-01-21' AS DATE), 1, N'1002'),
(N'MacBook Pro 16 M3 Pro', N'macbook-pro-16-m3.jpg', 55000000, CAST(N'2026-01-22' AS DATE), 1, N'1002'),

-- 4. Điện thoại Xiaomi (CategoryId: 1003)
(N'Điện thoại Xiaomi', N'dt-xaomi.jpg', 310000, CAST(N'1994-03-23' AS Date), 0, N'1003'),
(N'Xiaomi Redmi Note 13', N'redmi-note-13.jpg', 5500000, CAST(N'2026-01-23' AS DATE), 1, N'1003'),
(N'Xiaomi Redmi Note 13 Pro', N'redmi-note-13-pro.jpg', 7500000, CAST(N'2026-01-24' AS DATE), 1, N'1003'),
(N'Xiaomi 13T', N'xiaomi-13t.jpg', 11000000, CAST(N'2026-01-25' AS DATE), 0, N'1003'),
(N'Xiaomi 13T Pro', N'xiaomi-13t-pro.jpg', 14000000, CAST(N'2026-01-26' AS DATE), 1, N'1003'),
(N'Xiaomi Redmi 12', N'redmi-12.jpg', 3500000, CAST(N'2026-01-27' AS DATE), 1, N'1003'),

-- 5. Laptop Apple - theo danh mục 1004 (Ipap Apple)
(N'Laptop Apple', N'laptop-apple.webp', 300000, CAST(N'1983-03-13' AS Date), 0, N'1004'),
(N'MacBook Pro 13 M2', N'macbook-pro-13-m2.jpg', 32000000, CAST(N'2026-01-28' AS DATE), 1, N'1004'),
(N'MacBook Air 13 Retina', N'macbook-air-retina.jpg', 21000000, CAST(N'2026-01-29' AS DATE), 0, N'1004'),
(N'MacBook Pro 16 Intel', N'macbook-pro-16-intel.jpg', 28000000, CAST(N'2026-01-30' AS DATE), 1, N'1004'),

-- 6. Laptop HP (CategoryId: 1005)
(N'Laptop HP', N'laptop-hp.jpg', 400000, CAST(N'1972-02-26' AS Date), 0, N'1005'),
(N'HP Pavilion 15', N'hp-pavilion-15.jpg', 16000000, CAST(N'2026-02-01' AS DATE), 1, N'1005'),
(N'HP Victus 16', N'hp-victus-16.jpg', 22000000, CAST(N'2026-02-02' AS DATE), 1, N'1005'),
(N'HP Envy x360', N'hp-envy-x360.jpg', 26000000, CAST(N'2026-02-03' AS DATE), 0, N'1005'),
(N'HP EliteBook 840', N'hp-elitebook-840.jpg', 24000000, CAST(N'2026-02-04' AS DATE), 1, N'1005'),
(N'HP ProBook 450', N'hp-probook-450.jpg', 18000000, CAST(N'2026-02-05' AS DATE), 1, N'1005'),
(N'HP Omen 16', N'hp-omen-16.jpg', 35000000, CAST(N'2026-02-06' AS DATE), 0, N'1005'),

-- 7. Laptop Asus (CategoryId: 1006)
(N'Laptop Asus', N'laptop-as.webp', 500000, CAST(N'1985-12-10' AS Date), 0, N'1006'),
(N'Asus Vivobook 15', N'asus-vivobook-15.jpg', 14000000, CAST(N'2026-02-07' AS DATE), 1, N'1006'),
(N'Asus Zenbook 14', N'asus-zenbook-14.jpg', 24000000, CAST(N'2026-02-08' AS DATE), 1, N'1006'),
(N'Asus TUF Gaming F15', N'asus-tuf-f15.jpg', 23000000, CAST(N'2026-02-09' AS DATE), 0, N'1006'),
(N'Asus ROG Strix G16', N'asus-rog-strix-g16.jpg', 39000000, CAST(N'2026-02-10' AS DATE), 1, N'1006'),
(N'Asus ExpertBook B1', N'asus-expertbook-b1.jpg', 17000000, CAST(N'2026-02-11' AS DATE), 1, N'1006');
GO




/* =========================================
   2. INSERT 5 AUTHORITIES
   Liên kết Accounts và Roles
   ========================================= */
INSERT INTO Authorities (Username, RoleId)
VALUES
(N'Acc1', N'admin'),
(N'khachhang01', N'CUST'),
(N'khachhang02', N'CUST'),
(N'khachhang03', N'CUST'),
(N'nhanvien01', N'STAF'),
(N'quanly01', N'STAF');
GO


/* =========================================
   3. INSERT 5 COMMENTS
   Liên kết Accounts thông qua Username
   ========================================= */

INSERT INTO Comments (Username, Contents, [Date])
VALUES
(N'khachhang01', N'Sản phẩm sử dụng rất tốt', '2026-01-05 09:30:00'),
(N'khachhang02', N'Giao hàng nhanh chóng', '2026-01-06 10:15:00'),
(N'khachhang03', N'Giá cả hợp lý', '2026-01-07 14:20:00'),
(N'khachhang01', N'Chất lượng sản phẩm tốt', '2026-01-08 16:00:00'),
(N'khachhang02', N'Nhân viên tư vấn nhiệt tình', '2026-01-09 08:45:00');
GO


/* =========================================
   4. INSERT 5 MANUFACTURES
   ========================================= */

INSERT INTO Manufactures (Name, logo, Banner, Description)
VALUES
(N'Samsung', N'samsung-logo.png', N'samsung-banner.jpg', N'Thương hiệu điện tử Samsung'),
(N'Apple', N'apple-logo.png', N'apple-banner.jpg', N'Thương hiệu công nghệ Apple'),
(N'Xiaomi', N'xiaomi-logo.png', N'xiaomi-banner.jpg', N'Thương hiệu điện tử Xiaomi'),
(N'HP', N'hp-logo.png', N'hp-banner.jpg', N'Thương hiệu máy tính HP'),
(N'Asus', N'asus-logo.png', N'asus-banner.jpg', N'Thương hiệu máy tính Asus');
GO


/* =========================================
   5. INSERT 5 ORDERS
   Liên kết Accounts thông qua Username
   ========================================= */

DECLARE @NewOrders TABLE
(
    OrderId BIGINT,
    Username NVARCHAR(50)
);

INSERT INTO Orders (Username, Phone, CreateDate, Address)
OUTPUT INSERTED.Id, INSERTED.Username
INTO @NewOrders (OrderId, Username)
VALUES
(N'khachhang01', N'0901234567', '2026-02-01 09:00:00', N'Quận 1, TP.HCM'),
(N'khachhang02', N'0912345678', '2026-02-02 10:30:00', N'Quận 3, TP.HCM'),
(N'khachhang03', N'0923456789', '2026-02-03 14:00:00', N'Quận 5, TP.HCM'),
(N'khachhang01', N'0901234567', '2026-02-04 15:30:00', N'Quận 10, TP.HCM'),
(N'khachhang02', N'0912345678', '2026-02-05 11:00:00', N'Thủ Đức, TP.HCM');


/* =========================================
   6. INSERT 5 ORDERDETAILS
   Liên kết Orders và Products
   Tự lấy 5 đơn hàng và 5 sản phẩm hiện có
   ========================================= */

;WITH OrderList AS
(
    SELECT
        OrderId,
        ROW_NUMBER() OVER (ORDER BY OrderId) AS STT
    FROM @NewOrders
),
ProductList AS
(
    SELECT
        Id AS ProductId,
        Price,
        ROW_NUMBER() OVER (ORDER BY Id) AS STT
    FROM
    (
        SELECT TOP 5 Id, Price
        FROM Products
        ORDER BY Id
    ) AS P
)
INSERT INTO OrderDetails (OrderId, ProductId, Price, Quantity)
SELECT
    O.OrderId,
    P.ProductId,
    P.Price,
    O.STT
FROM OrderList O
INNER JOIN ProductList P ON O.STT = P.STT;
GO


/* =========================================
   7. INSERT 5 PRODUCT_DISTRIBUTE
   Liên kết Manufactures và Products
   ========================================= */

;WITH ManuList AS
(
    SELECT
        Id AS ManuId,
        ROW_NUMBER() OVER (ORDER BY Id) AS STT
    FROM
    (
        SELECT TOP 5 Id
        FROM Manufactures
        ORDER BY Id DESC
    ) AS M
),
ProductList AS
(
    SELECT
        Id AS ProductId,
        ROW_NUMBER() OVER (ORDER BY Id) AS STT
    FROM
    (
        SELECT TOP 5 Id
        FROM Products
        ORDER BY Id
    ) AS P
)
INSERT INTO Product_Distribute
(Manu_id, Product_id, Product_image, Description)
SELECT
    M.ManuId,
    P.ProductId,
    N'product-distribute.jpg',
    N'Sản phẩm do nhà sản xuất phân phối'
FROM ManuList M
INNER JOIN ProductList P ON M.STT = P.STT;
GO