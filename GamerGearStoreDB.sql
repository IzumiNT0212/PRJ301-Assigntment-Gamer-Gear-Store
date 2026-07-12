/*
    GamerGearStoreDB_FINAL_ASSIGNMENT.sql
    -------------------------------------
    Final SQL Server database for the PRJ301 GamerGear Store assignment.

    CONTENT
    - 16 tables: 12 core models and 4 extended models.
    - 3 roles and 6 demo users.
    - BCrypt demo accounts (raw password: 123456).
    - 8 categories, 12 brands and 50 products.
    - 50 primary product images using direct HTTPS image URLs.
    - Cart, address, voucher, order, payment, shipment, review and wishlist data.
    - Indexes, constraints, dashboard views and final verification queries.

    IMPORTANT
    - This script DROPS and recreates GamerGearStoreDB.
    - Execute the whole file once in Microsoft SQL Server Management Studio.
    - The Java project should connect to databaseName=GamerGearStoreDB.
*/

SET NOCOUNT ON;
SET XACT_ABORT ON;
GO

-- Unicode data uses NVARCHAR and N'...' literals.
-- Product prices are already the current selling prices; discountPercent is 0 to avoid double discounting in Java.

-- =========================================================
-- PRJ301 FINAL ASSIGNMENT - GamerGear Store Database
-- DBMS: Microsoft SQL Server
-- Purpose: schema + sample data for JSP/Servlet/JPA demo
-- Includes 16 tables: 12 main models + 4 extended models
-- Demo password: 123456 for all demo users. passwordHash uses BCrypt (jBCrypt compatible $2a$10).
-- BCrypt hash in tblUsers matches raw password '123456'.
-- =========================================================

USE master;
GO
IF DB_ID('GamerGearStoreDB') IS NOT NULL
BEGIN
    ALTER DATABASE GamerGearStoreDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE GamerGearStoreDB;
END
GO
CREATE DATABASE GamerGearStoreDB;
GO
USE GamerGearStoreDB;
GO

-- Demo accounts for login (raw password for all): 123456
-- admin / 123456, staff01 / 123456, customer01 / 123456, customer02 / 123456
-- BCrypt hash value used below: $2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy



CREATE TABLE tblRoles (
    roleID INT IDENTITY(1,1) PRIMARY KEY,
    roleName NVARCHAR(50) NOT NULL UNIQUE,
    description NVARCHAR(255),
    isActive BIT NOT NULL DEFAULT 1
);
GO

CREATE TABLE tblUsers (
    userID INT IDENTITY(1,1) PRIMARY KEY,
    roleID INT NOT NULL,
    username NVARCHAR(50) NOT NULL UNIQUE,
    email NVARCHAR(150) NOT NULL UNIQUE,
    passwordHash NVARCHAR(255) NOT NULL,
    fullName NVARCHAR(150) NOT NULL,
    phone NVARCHAR(20),
    avatarUrl NVARCHAR(255),
    isEmailVerified BIT NOT NULL DEFAULT 0,
    resetToken NVARCHAR(255) NULL,
    resetTokenExpiry DATETIME2 NULL,
    verificationToken NVARCHAR(255) NULL,
    verificationTokenExpiry DATETIME2 NULL,
    status NVARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_Users_Roles FOREIGN KEY (roleID) REFERENCES tblRoles(roleID),
    CONSTRAINT CK_Users_Status CHECK (status IN ('ACTIVE', 'BLOCKED', 'DELETED'))
);
GO

CREATE TABLE tblCategories (
    categoryID INT IDENTITY(1,1) PRIMARY KEY,
    categoryName NVARCHAR(100) NOT NULL UNIQUE,
    description NVARCHAR(500),
    imageUrl NVARCHAR(255),
    isActive BIT NOT NULL DEFAULT 1,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

CREATE TABLE tblBrands (
    brandID INT IDENTITY(1,1) PRIMARY KEY,
    brandName NVARCHAR(100) NOT NULL UNIQUE,
    description NVARCHAR(500),
    logoUrl NVARCHAR(255),
    isActive BIT NOT NULL DEFAULT 1,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

CREATE TABLE tblProducts (
    productID INT IDENTITY(1,1) PRIMARY KEY,
    categoryID INT NOT NULL,
    brandID INT NOT NULL,
    productName NVARCHAR(200) NOT NULL,
    description NVARCHAR(MAX),
    price DECIMAL(18,2) NOT NULL,
    discountPercent DECIMAL(5,2) NOT NULL DEFAULT 0,
    stockQuantity INT NOT NULL DEFAULT 0,
    sku NVARCHAR(50) NOT NULL UNIQUE,
    warrantyMonths INT NOT NULL DEFAULT 12,
    thumbnailUrl NVARCHAR(1000),
    originalPrice DECIMAL(18,2) NULL,
    verifiedDiscountPercent DECIMAL(5,2) NULL,
    sourceName NVARCHAR(100) NULL,
    sourceUrl NVARCHAR(1000) NULL,
    imageSourceUrl NVARCHAR(1000) NULL,
    priceCheckedAt DATETIME2 NULL,
    availabilityStatus NVARCHAR(30) NOT NULL DEFAULT N'IN_STOCK',
    dataQuality NVARCHAR(30) NOT NULL DEFAULT N'DIRECT_PAGE',
    isFeatured BIT NOT NULL DEFAULT 0,
    isActive BIT NOT NULL DEFAULT 1,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_Products_Categories FOREIGN KEY (categoryID) REFERENCES tblCategories(categoryID),
    CONSTRAINT FK_Products_Brands FOREIGN KEY (brandID) REFERENCES tblBrands(brandID),
    CONSTRAINT CK_Products_Price CHECK (price >= 0),
    CONSTRAINT CK_Products_OriginalPrice CHECK (originalPrice IS NULL OR originalPrice >= price),
    CONSTRAINT CK_Products_Discount CHECK (discountPercent >= 0 AND discountPercent <= 100),
    CONSTRAINT CK_Products_Stock CHECK (stockQuantity >= 0),
    CONSTRAINT CK_Products_VerifiedDiscount CHECK (
        verifiedDiscountPercent IS NULL
        OR verifiedDiscountPercent BETWEEN 0 AND 100
    ),
    CONSTRAINT CK_Products_Availability CHECK (
        availabilityStatus IN (N'IN_STOCK', N'OUT_OF_STOCK', N'PRE_ORDER', N'DISCONTINUED')
    )
);
GO

CREATE TABLE tblProductImages (
    imageID INT IDENTITY(1,1) PRIMARY KEY,
    productID INT NOT NULL,
    imageUrl NVARCHAR(1000) NOT NULL,
    sourceUrl NVARCHAR(1000) NULL,
    altText NVARCHAR(255),
    isMain BIT NOT NULL DEFAULT 0,
    sortOrder INT NOT NULL DEFAULT 1,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_ProductImages_Products FOREIGN KEY (productID) REFERENCES tblProducts(productID)
);
GO

CREATE TABLE tblAddresses (
    addressID INT IDENTITY(1,1) PRIMARY KEY,
    userID INT NOT NULL,
    receiverName NVARCHAR(100) NOT NULL,
    receiverPhone NVARCHAR(20) NOT NULL,
    province NVARCHAR(100) NOT NULL,
    district NVARCHAR(100) NOT NULL,
    ward NVARCHAR(100) NOT NULL,
    detailAddress NVARCHAR(255) NOT NULL,
    isDefault BIT NOT NULL DEFAULT 0,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Addresses_Users FOREIGN KEY (userID) REFERENCES tblUsers(userID)
);
GO

CREATE TABLE tblCarts (
    cartID INT IDENTITY(1,1) PRIMARY KEY,
    userID INT NOT NULL UNIQUE,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_Carts_Users FOREIGN KEY (userID) REFERENCES tblUsers(userID)
);
GO

CREATE TABLE tblCartItems (
    cartItemID INT IDENTITY(1,1) PRIMARY KEY,
    cartID INT NOT NULL,
    productID INT NOT NULL,
    quantity INT NOT NULL,
    unitPrice DECIMAL(18,2) NOT NULL,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_CartItems_Carts FOREIGN KEY (cartID) REFERENCES tblCarts(cartID),
    CONSTRAINT FK_CartItems_Products FOREIGN KEY (productID) REFERENCES tblProducts(productID),
    CONSTRAINT UQ_CartItems_Cart_Product UNIQUE(cartID, productID),
    CONSTRAINT CK_CartItems_Quantity CHECK (quantity > 0),
    CONSTRAINT CK_CartItems_UnitPrice CHECK (unitPrice >= 0)
);
GO

CREATE TABLE tblVouchers (
    voucherID INT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(50) NOT NULL UNIQUE,
    description NVARCHAR(255),
    discountType NVARCHAR(20) NOT NULL,
    discountValue DECIMAL(18,2) NOT NULL,
    minOrderAmount DECIMAL(18,2) NOT NULL DEFAULT 0,
    maxDiscountAmount DECIMAL(18,2) NULL,
    quantity INT NOT NULL DEFAULT 0,
    startDate DATETIME2 NOT NULL,
    endDate DATETIME2 NOT NULL,
    isActive BIT NOT NULL DEFAULT 1,
    CONSTRAINT CK_Vouchers_Type CHECK (discountType IN ('PERCENT', 'AMOUNT')),
    CONSTRAINT CK_Vouchers_Value CHECK (discountValue >= 0),
    CONSTRAINT CK_Vouchers_Quantity CHECK (quantity >= 0),
    CONSTRAINT CK_Vouchers_Date CHECK (endDate > startDate),
    CONSTRAINT CK_Vouchers_Percent CHECK (
        discountType <> 'PERCENT' OR discountValue <= 100
    )
);
GO

CREATE TABLE tblOrders (
    orderID INT IDENTITY(1,1) PRIMARY KEY,
    orderNumber NVARCHAR(30) NOT NULL UNIQUE,
    userID INT NOT NULL,
    addressID INT NULL,
    voucherID INT NULL,
    orderStatus NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    subtotal DECIMAL(18,2) NOT NULL DEFAULT 0,
    discountAmount DECIMAL(18,2) NOT NULL DEFAULT 0,
    shippingFee DECIMAL(18,2) NOT NULL DEFAULT 0,
    totalAmount DECIMAL(18,2) NOT NULL DEFAULT 0,
    customerNote NVARCHAR(500),
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_Orders_Users FOREIGN KEY (userID) REFERENCES tblUsers(userID),
    CONSTRAINT FK_Orders_Addresses FOREIGN KEY (addressID) REFERENCES tblAddresses(addressID),
    CONSTRAINT FK_Orders_Vouchers FOREIGN KEY (voucherID) REFERENCES tblVouchers(voucherID),
    CONSTRAINT CK_Orders_Status CHECK (
        orderStatus IN ('PENDING', 'CONFIRMED', 'SHIPPING', 'COMPLETED', 'CANCELLED')
    ),
    CONSTRAINT CK_Orders_Amounts CHECK (
        subtotal >= 0 AND discountAmount >= 0 AND shippingFee >= 0 AND totalAmount >= 0
    )
);
GO

CREATE TABLE tblOrderDetails (
    orderDetailID INT IDENTITY(1,1) PRIMARY KEY,
    orderID INT NOT NULL,
    productID INT NOT NULL,
    productName NVARCHAR(200) NOT NULL,
    quantity INT NOT NULL,
    unitPrice DECIMAL(18,2) NOT NULL,
    discountPercent DECIMAL(5,2) NOT NULL DEFAULT 0,
    lineTotal DECIMAL(18,2) NOT NULL,
    CONSTRAINT FK_OrderDetails_Orders FOREIGN KEY (orderID) REFERENCES tblOrders(orderID),
    CONSTRAINT FK_OrderDetails_Products FOREIGN KEY (productID) REFERENCES tblProducts(productID),
    CONSTRAINT CK_OrderDetails_Quantity CHECK (quantity > 0),
    CONSTRAINT CK_OrderDetails_UnitPrice CHECK (unitPrice >= 0),
    CONSTRAINT CK_OrderDetails_LineTotal CHECK (lineTotal >= 0)
);
GO

CREATE TABLE tblPayments (
    paymentID INT IDENTITY(1,1) PRIMARY KEY,
    orderID INT NOT NULL UNIQUE,
    paymentMethod NVARCHAR(30) NOT NULL,
    paymentStatus NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(18,2) NOT NULL,
    transactionCode NVARCHAR(100),
    bankCode NVARCHAR(50),
    paymentDate DATETIME2 NULL,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Payments_Orders FOREIGN KEY (orderID) REFERENCES tblOrders(orderID),
    CONSTRAINT CK_Payments_Method CHECK (paymentMethod IN ('COD', 'VNPAY')),
    CONSTRAINT CK_Payments_Status CHECK (
        paymentStatus IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED')
    ),
    CONSTRAINT CK_Payments_Amount CHECK (amount >= 0)
);
GO

CREATE TABLE tblShipments (
    shipmentID INT IDENTITY(1,1) PRIMARY KEY,
    orderID INT NOT NULL UNIQUE,
    carrier NVARCHAR(100),
    trackingNumber NVARCHAR(100),
    shipmentStatus NVARCHAR(30) NOT NULL DEFAULT 'PREPARING',
    shippedDate DATETIME2 NULL,
    deliveredDate DATETIME2 NULL,
    shippingNote NVARCHAR(500),
    CONSTRAINT FK_Shipments_Orders FOREIGN KEY (orderID) REFERENCES tblOrders(orderID),
    CONSTRAINT CK_Shipments_Status CHECK (
        shipmentStatus IN ('PREPARING', 'SHIPPED', 'DELIVERED', 'CANCELLED')
    ),
    CONSTRAINT CK_Shipments_Dates CHECK (
        deliveredDate IS NULL OR shippedDate IS NULL OR deliveredDate >= shippedDate
    )
);
GO

CREATE TABLE tblReviews (
    reviewID INT IDENTITY(1,1) PRIMARY KEY,
    userID INT NOT NULL,
    productID INT NOT NULL,
    orderID INT NOT NULL,
    rating INT NOT NULL,
    comment NVARCHAR(1000),
    isApproved BIT NOT NULL DEFAULT 0,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updatedAt DATETIME2 NULL,
    CONSTRAINT FK_Reviews_Users FOREIGN KEY (userID) REFERENCES tblUsers(userID),
    CONSTRAINT FK_Reviews_Products FOREIGN KEY (productID) REFERENCES tblProducts(productID),
    CONSTRAINT FK_Reviews_Orders FOREIGN KEY (orderID) REFERENCES tblOrders(orderID),
    CONSTRAINT CK_Reviews_Rating CHECK (rating BETWEEN 1 AND 5)
);
GO

CREATE TABLE tblWishlist (
    wishlistID INT IDENTITY(1,1) PRIMARY KEY,
    userID INT NOT NULL,
    productID INT NOT NULL,
    createdAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Wishlist_Users FOREIGN KEY (userID) REFERENCES tblUsers(userID),
    CONSTRAINT FK_Wishlist_Products FOREIGN KEY (productID) REFERENCES tblProducts(productID),
    CONSTRAINT UQ_Wishlist_User_Product UNIQUE(userID, productID)
);
GO

CREATE INDEX IX_Products_Search
    ON tblProducts(productName, categoryID, brandID, price);

CREATE INDEX IX_Products_Active_Featured
    ON tblProducts(isActive, isFeatured);

CREATE INDEX IX_Orders_User_CreatedAt
    ON tblOrders(userID, createdAt DESC);

CREATE INDEX IX_Orders_Status
    ON tblOrders(orderStatus);

CREATE INDEX IX_Reviews_Product
    ON tblReviews(productID, createdAt DESC);

CREATE INDEX IX_Users_ResetToken
    ON tblUsers(resetToken);

CREATE INDEX IX_Users_VerificationToken
    ON tblUsers(verificationToken);

CREATE INDEX IX_Users_Role_Status
    ON tblUsers(roleID, status);

CREATE INDEX IX_Payments_Status
    ON tblPayments(paymentStatus);

CREATE UNIQUE INDEX UX_ProductImages_OneMainImage
    ON tblProductImages(productID)
    WHERE isMain = 1;

CREATE UNIQUE INDEX UX_Addresses_OneDefault
    ON tblAddresses(userID)
    WHERE isDefault = 1;

CREATE UNIQUE INDEX UX_Reviews_User_Product_Order
    ON tblReviews(userID, productID, orderID);
GO

-- =======================
-- Seed data
-- =======================
INSERT INTO tblRoles(roleName, description) VALUES
(N'Admin', N'Quản trị toàn hệ thống'),
(N'Staff', N'Nhân viên quản lý đơn hàng và sản phẩm'),
(N'Customer', N'Khách hàng mua sản phẩm');
GO

INSERT INTO tblUsers(roleID, username, email, passwordHash, fullName, phone, isEmailVerified, status) VALUES
(1, N'admin', N'admin@gamergear.vn', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'System Administrator', N'0901000001', 1, N'ACTIVE'),
(2, N'staff01', N'staff01@gamergear.vn', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'Nguyen Van Staff', N'0901000002', 1, N'ACTIVE'),
(3, N'customer01', N'customer01@gmail.com', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'Tran Minh Quan', N'0912000001', 1, N'ACTIVE'),
(3, N'customer02', N'customer02@gmail.com', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'Le Gia Huy', N'0912000002', 1, N'ACTIVE'),
(3, N'customer03', N'customer03@gmail.com', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'Pham Ngoc Anh', N'0912000003', 1, N'ACTIVE'),
(3, N'customer04', N'customer04@gmail.com', N'$2a$10$rIs01FmpVeHF.7iinzxqCuWd1xszymcyymxB5JvOw//c7UL/rpwsy', N'Hoang Bao Nam', N'0912000004', 0, N'ACTIVE');
GO

INSERT INTO tblCategories(categoryName, description, imageUrl) VALUES
(N'Keyboard', N'Bàn phím cơ, bàn phím wireless, keycap và phụ kiện bàn phím', N'assets/images/categories/01.jpg'),
(N'Mouse', N'Chuột gaming, chuột wireless, chuột văn phòng', N'assets/images/categories/02.jpg'),
(N'Headset', N'Tai nghe gaming, tai nghe wireless, tai nghe học online', N'assets/images/categories/03.jpg'),
(N'Monitor', N'Màn hình gaming, màn hình 2K, màn hình tần số quét cao', N'assets/images/categories/04.jpg'),
(N'Mousepad', N'Lót chuột thường, lót chuột cỡ lớn, lót chuột RGB', N'assets/images/categories/05.jpg'),
(N'Micro/Webcam', N'Micro stream, webcam học online, webcam livestream', N'assets/images/categories/06.jpg'),
(N'SSD/RAM', N'SSD NVMe, SSD SATA, RAM DDR4/DDR5', N'assets/images/categories/07.jpg'),
(N'Chair/Desk', N'Ghế gaming, bàn gaming và phụ kiện setup góc máy', N'assets/images/categories/08.jpg');
GO

INSERT INTO tblBrands(brandName, description, logoUrl) VALUES
(N'Logitech', N'Thương hiệu phụ kiện máy tính và gaming gear nổi tiếng', N'assets/images/brands/01.png'),
(N'Razer', N'Thương hiệu gaming gear cao cấp', N'assets/images/brands/02.png'),
(N'Corsair', N'Linh kiện PC, RAM, bàn phím, chuột và phụ kiện gaming', N'assets/images/brands/03.png'),
(N'SteelSeries', N'Chuột, tai nghe, bàn phím và phụ kiện esport', N'assets/images/brands/04.png'),
(N'HyperX', N'Tai nghe, bàn phím, micro và gaming accessory', N'assets/images/brands/05.png'),
(N'ASUS ROG', N'Dòng sản phẩm gaming của ASUS', N'assets/images/brands/06.png'),
(N'MSI', N'Màn hình, linh kiện và thiết bị gaming', N'assets/images/brands/07.png'),
(N'AOC', N'Màn hình gaming và màn hình văn phòng', N'assets/images/brands/08.png'),
(N'Kingston', N'RAM, SSD và thiết bị lưu trữ', N'assets/images/brands/09.png'),
(N'Samsung', N'SSD, màn hình và linh kiện công nghệ', N'assets/images/brands/10.png'),
(N'Secretlab', N'Ghế gaming cao cấp', N'assets/images/brands/11.png'),
(N'DXRacer', N'Ghế gaming và bàn gaming', N'assets/images/brands/12.png');
GO

INSERT INTO tblProducts(categoryID, brandID, productName, description, price, discountPercent, stockQuantity, sku, warrantyMonths, thumbnailUrl, originalPrice, verifiedDiscountPercent, sourceName, sourceUrl, imageSourceUrl, priceCheckedAt, availabilityStatus, dataQuality, isFeatured, isActive)
VALUES
(1, 1, N'Logitech PRO X TKL RAPID White', N'Bàn phím cơ TKL màu trắng dành cho game thủ, thiết kế gọn bàn và hỗ trợ thao tác nhanh trong các tựa game FPS. Phiên bản RAPID hướng đến phản hồi phím nhanh và khả năng tùy chỉnh cho nhu cầu thi đấu.', 3590000.00, 0.00, 18, N'REAL-KB-001', 24, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_white_typing-min_8862d9660075496abbd81fcb0a42fff3_master.png', 4690000.00, 23.45, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-white', N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_white_typing-min_8862d9660075496abbd81fcb0a42fff3_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(1, 1, N'Logitech PRO X TKL RAPID Black', N'Bàn phím cơ TKL màu đen dành cho game thủ, thiết kế gọn bàn và hỗ trợ thao tác nhanh trong các tựa game FPS. Phiên bản RAPID phù hợp người cần phản hồi phím nhanh và góc máy tối giản.', 3590000.00, 0.00, 16, N'REAL-KB-002', 24, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_ra_9bf40e3a51fb4a7ea8a6a5794279350f_master.png', 4690000.00, 23.45, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-black-1', N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_ra_9bf40e3a51fb4a7ea8a6a5794279350f_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(1, 1, N'Logitech PRO X TKL RAPID Magenta', N'Bàn phím cơ TKL màu magenta nổi bật, thiết kế nhỏ gọn cho góc máy gaming. Dòng PRO X TKL RAPID phù hợp game thủ cần thao tác phím nhanh và nhiều không gian rê chuột.', 3590000.00, 0.00, 10, N'REAL-KB-003', 24, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_magenta_3qtr_r-min_c26d07ae680241489a002a39a8313375_master.png', 4690000.00, 23.45, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-white', N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_magenta_3qtr_r-min_c26d07ae680241489a002a39a8313375_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(1, 1, N'Logitech G Pro X TKL LIGHTSPEED Tactile Black', N'Bàn phím TKL không dây LIGHTSPEED màu đen với switch tactile, phù hợp chơi game và làm việc. Thiết kế tenkeyless giúp tiết kiệm diện tích trong khi vẫn giữ cụm phím chức năng cần thiết.', 3990000.00, 0.00, 14, N'REAL-KB-004', 24, N'https://product.hstatic.net/200000722513/product/1_5b2f7891bf434a7aab9f1abdba56c17e_master.jpg', 4790000.00, 16.70, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-black', N'https://product.hstatic.net/200000722513/product/1_5b2f7891bf434a7aab9f1abdba56c17e_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(1, 1, N'Logitech G Pro X TKL LIGHTSPEED Tactile White', N'Bàn phím TKL không dây LIGHTSPEED màu trắng với switch tactile, phù hợp góc máy sáng màu. Kết nối không dây ổn định và bố cục gọn giúp dễ bố trí cùng chuột gaming.', 3990000.00, 0.00, 12, N'REAL-KB-005', 24, N'https://product.hstatic.net/200000722513/product/earvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-white-1_d383291768ef4233b0c2b2491c4f89d0_master.jpg', 4790000.00, 16.70, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-white', N'https://product.hstatic.net/200000722513/product/earvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-white-1_d383291768ef4233b0c2b2491c4f89d0_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 1, N'Logitech G Pro X TKL LIGHTSPEED Tactile Pink', N'Bàn phím TKL không dây LIGHTSPEED màu hồng với switch tactile. Sản phẩm kết hợp thiết kế gọn, phản hồi rõ tay và phong cách màu sắc nổi bật.', 3990000.00, 0.00, 8, N'REAL-KB-006', 24, N'https://product.hstatic.net/200000722513/product/gearvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-pink-1_24946e56209e49bf9ae6a6431bec80bc_master.png', 4790000.00, 16.70, N'GEARVN', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-pink', N'https://product.hstatic.net/200000722513/product/gearvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-pink-1_24946e56209e49bf9ae6a6431bec80bc_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 2, N'Razer BlackWidow V4 Green Switch', N'Bàn phím full-size dùng Razer Green Switch cho cảm giác bấm clicky rõ ràng. Sản phẩm có hệ thống đèn Chroma RGB, cụm phím media và phù hợp người thích phản hồi phím mạnh.', 4040000.00, 0.00, 15, N'REAL-KB-007', 24, N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', 4590000.00, 11.98, N'GEARVN', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-green-switch', N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(1, 2, N'Razer BlackWidow V4 Yellow Switch', N'Bàn phím full-size dùng Razer Yellow Switch tuyến tính, thao tác êm và nhanh. Sản phẩm có Chroma RGB, cụm điều khiển media và phù hợp cả chơi game lẫn nhập liệu.', 4040000.00, 0.00, 15, N'REAL-KB-008', 24, N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', 4590000.00, 11.98, N'GEARVN', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-yellow-switch', N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 2, N'Razer BlackWidow V4 75% Black Tactile', N'Bàn phím layout 75% màu đen, sử dụng switch tactile và hỗ trợ hot-swap. Kích thước gọn nhưng vẫn giữ hàng phím chức năng, phù hợp góc máy gaming hiện đại.', 3770000.00, 0.00, 13, N'REAL-KB-009', 24, N'https://product.hstatic.net/200000722513/product/5ukigevd_4991bc01b2c14305877fd26223ccef8f_master.png', 5090000.00, 25.93, N'GEARVN', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-75-black-tactile', N'https://product.hstatic.net/200000722513/product/5ukigevd_4991bc01b2c14305877fd26223ccef8f_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(1, 2, N'Razer BlackWidow V4 75% White Tactile', N'Bàn phím layout 75% màu trắng, sử dụng switch tactile và hỗ trợ hot-swap. Thiết kế nhỏ gọn, Chroma RGB và phù hợp người thích phối setup sáng màu.', 3690000.00, 0.00, 11, N'REAL-KB-010', 24, N'https://product.hstatic.net/200000722513/product/b3ver24z_39c09f4db42b4078ac82013a19385b21_master.png', 5090000.00, 27.50, N'GEARVN', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-75-white-tactile', N'https://product.hstatic.net/200000722513/product/b3ver24z_39c09f4db42b4078ac82013a19385b21_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 3, N'Corsair K70 PRO Brown Switch', N'Bàn phím full-size Corsair K70 PRO sử dụng Cherry MX Brown cho cảm giác tactile cân bằng. Sản phẩm có đèn RGB, khung chắc chắn và hỗ trợ xử lý tín hiệu tốc độ cao.', 3490000.00, 0.00, 14, N'REAL-KB-011', 24, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', 3990000.00, 12.53, N'GEARVN', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-brown-switch', N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 3, N'Corsair K70 PRO Red Switch', N'Bàn phím full-size Corsair K70 PRO sử dụng Cherry MX Red tuyến tính, phù hợp chơi game tốc độ cao. Hệ thống RGB và phần mềm iCUE hỗ trợ tùy chỉnh hiệu ứng và macro.', 3490000.00, 0.00, 14, N'REAL-KB-012', 24, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', 3990000.00, 12.53, N'GEARVN', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-red-switch', N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(1, 3, N'Corsair K70 PRO Blue Switch', N'Bàn phím full-size Corsair K70 PRO sử dụng Cherry MX Blue cho cảm giác clicky rõ ràng. Sản phẩm phù hợp người thích phản hồi âm thanh và lực nhấn đặc trưng của switch Blue.', 3490000.00, 0.00, 9, N'REAL-KB-013', 24, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', 3990000.00, 12.53, N'GEARVN', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-brown-switch', N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(1, 3, N'Corsair K70 PRO MINI Wireless RGB MX Red Black', N'Bàn phím cơ 60% không dây màu đen, dùng Cherry MX Red và keycap PBT double-shot. K70 PRO MINI hỗ trợ kết nối linh hoạt, RGB và phù hợp setup cần tiết kiệm không gian.', 2290000.00, 0.00, 7, N'REAL-KB-014', 24, N'https://product.hstatic.net/200000722513/product/ban-phim-co-khong-day-corsair-k7_e98505220fb44a4f88e56bfb936ec073_master.png', 4489000.00, 48.99, N'GEARVN', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-mini-wireless-rgb-mx-red-black', N'https://product.hstatic.net/200000722513/product/ban-phim-co-khong-day-corsair-k7_e98505220fb44a4f88e56bfb936ec073_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 1, N'Logitech G Pro X Superlight Wireless Black', N'Chuột gaming không dây siêu nhẹ màu đen, thiết kế hướng đến thi đấu esports. Cảm biến HERO và kết nối LIGHTSPEED giúp theo dõi chính xác, ổn định trong game FPS.', 2530000.00, 0.00, 20, N'REAL-MS-001', 24, N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-black-666_83650815ce2e486f9108dbbb17c29159_1450bb4a9bd34dcb92fc77f627eb600d_master.jpg', 3800000.00, 33.42, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-black-666_83650815ce2e486f9108dbbb17c29159_1450bb4a9bd34dcb92fc77f627eb600d_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 1, N'Logitech G Pro X Superlight Wireless White', N'Chuột gaming không dây siêu nhẹ màu trắng, thiết kế hướng đến thi đấu esports. Trọng lượng thấp và cảm biến HERO giúp thực hiện tracking, flick chuột nhanh.', 2530000.00, 0.00, 18, N'REAL-MS-002', 24, N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-white-666_1b449789ba424d6bb38370ca7bdecf2a_01499c0fa7d14e60902fea481990bdd1_master.jpg', 3800000.00, 33.42, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-white-666_1b449789ba424d6bb38370ca7bdecf2a_01499c0fa7d14e60902fea481990bdd1_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(2, 1, N'Logitech G Pro X Superlight Wireless Red', N'Chuột gaming không dây siêu nhẹ màu đỏ, phù hợp người thích setup nổi bật. Thiết kế tối giản, cảm biến HERO và kết nối LIGHTSPEED phục vụ tốt game FPS.', 2530000.00, 0.00, 10, N'REAL-MS-003', 24, N'https://product.hstatic.net/200000722513/product/ech-g-pro-x-superlight-wireless-red-1_e9b9c83c5b014121b05142091ca1a7b7_004abc48664340e79e53c5af323a2355_master.jpg', 3800000.00, 33.42, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'https://product.hstatic.net/200000722513/product/ech-g-pro-x-superlight-wireless-red-1_e9b9c83c5b014121b05142091ca1a7b7_004abc48664340e79e53c5af323a2355_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(2, 1, N'Logitech G Pro X Superlight Wireless Pink', N'Chuột gaming không dây siêu nhẹ màu hồng, phù hợp góc máy pastel. Form chuột đối xứng và kết nối LIGHTSPEED hỗ trợ thao tác nhanh, chính xác.', 2530000.00, 0.00, 9, N'REAL-MS-004', 24, N'https://product.hstatic.net/200000722513/product/1_81fcd168337f4753b00f14e761806a93_accbc40c9e3140a2a6a18cace29cb11a_master.png', 3800000.00, 33.42, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'https://product.hstatic.net/200000722513/product/1_81fcd168337f4753b00f14e761806a93_accbc40c9e3140a2a6a18cace29cb11a_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(2, 2, N'Razer DeathAdder V3 Pro Wireless Black', N'Chuột gaming không dây công thái học màu đen, trang bị cảm biến Focus Pro 30K và switch quang học Gen 3. Trọng lượng nhẹ, pin dài và form cầm phải phù hợp chơi game lâu.', 2170000.00, 0.00, 17, N'REAL-MS-005', 24, N'https://product.hstatic.net/200000722513/product/thumbchuot_acc1428f2df24917bbb963b7e16098ed_c67ceca043874fd69d778f62c28c63f4_master.png', 3590000.00, 39.55, N'GEARVN', N'https://gearvn.com/products/chuot-razer-deathadder-v3-pro-wireless', N'https://product.hstatic.net/200000722513/product/thumbchuot_acc1428f2df24917bbb963b7e16098ed_c67ceca043874fd69d778f62c28c63f4_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 2, N'Razer DeathAdder V3 Pro Wireless White', N'Chuột gaming không dây công thái học màu trắng, trang bị cảm biến Focus Pro 30K và switch quang học Gen 3. Thiết kế nhẹ, pin dài và phù hợp setup trắng.', 2170000.00, 0.00, 13, N'REAL-MS-006', 24, N'https://product.hstatic.net/200000722513/product/f7a42cd48b1a7f325af695b3dba_1024x1024_d0730f9347bd45858c1a36aa992b51fb_64e87797e31545279c73ab9f23cf1228_master.png', 3590000.00, 39.55, N'GEARVN', N'https://gearvn.com/products/chuot-razer-deathadder-v3-pro-wireless', N'https://product.hstatic.net/200000722513/product/f7a42cd48b1a7f325af695b3dba_1024x1024_d0730f9347bd45858c1a36aa992b51fb_64e87797e31545279c73ab9f23cf1228_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(2, 1, N'Logitech G502 X Plus LIGHTSPEED White', N'Chuột gaming không dây màu trắng với cảm biến HERO 25K, đèn RGB và nhiều nút tùy chỉnh. Form công thái học phù hợp game cần nhiều phím chức năng và công việc năng suất.', 3490000.00, 0.00, 12, N'REAL-MS-007', 24, N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-white_69229c9ba5534ad5bfae7d827037a28f_365394a31b6342e4949249099adb755e_master.png', 3890000.00, 10.28, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g502-x-plus-lightspeed-white', N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-white_69229c9ba5534ad5bfae7d827037a28f_365394a31b6342e4949249099adb755e_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 1, N'Logitech G502 X Plus LIGHTSPEED Black', N'Chuột gaming không dây màu đen với cảm biến HERO 25K, đèn RGB và nhiều nút tùy chỉnh. Sản phẩm phù hợp game MMO, MOBA và người cần thao tác macro.', 3490000.00, 0.00, 11, N'REAL-MS-008', 24, N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-black_1db5bbb43d2f443ea2eaf758a6f97e77_ba770c37d454493f986eaaf4e81bddcf_master.png', 3890000.00, 10.28, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g502-x-plus-lightspeed-white', N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-black_1db5bbb43d2f443ea2eaf758a6f97e77_ba770c37d454493f986eaaf4e81bddcf_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(2, 2, N'Razer Viper V3 Pro Wireless Black', N'Chuột gaming không dây Razer Viper V3 Pro màu đen, form đối xứng nhẹ dành cho esports. Cảm biến Focus Pro 35K Gen 2 và polling rate cao hỗ trợ tracking chính xác.', 4490000.00, 0.00, 10, N'REAL-MS-009', 24, N'https://cdn.hstatic.net/products/200000722513/chuot-razer-khong-day-viper-v4-pro-den-1_87e1cc28460d4463bf93f4dad931cb86_master.jpg', 4490000.00, 0.00, N'GEARVN', N'https://gearvn.com/products/chuot-razer-khong-day-viper-v3-pro-den', N'https://cdn.hstatic.net/products/200000722513/chuot-razer-khong-day-viper-v4-pro-den-1_87e1cc28460d4463bf93f4dad931cb86_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 1, N'Logitech G Pro X Superlight 2 Black', N'Chuột gaming không dây siêu nhẹ màu đen, sử dụng cảm biến HERO 2 và switch LIGHTFORCE. Thiết kế khoảng 60 g phù hợp game thủ FPS cần tốc độ và độ chính xác.', 3190000.00, 0.00, 14, N'REAL-MS-010', 24, N'https://product.hstatic.net/200000722513/product/3_7c1bf2ff4e504450a42de78e6cc48087_master.jpg', 3890000.00, 17.99, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-2-black', N'https://product.hstatic.net/200000722513/product/3_7c1bf2ff4e504450a42de78e6cc48087_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(2, 1, N'Logitech G Pro X Superlight 2 White', N'Chuột gaming không dây siêu nhẹ màu trắng, sử dụng cảm biến HERO 2 và switch LIGHTFORCE. Form tối giản phù hợp setup trắng và các tựa game thi đấu.', 3190000.00, 0.00, 12, N'REAL-MS-011', 24, N'https://product.hstatic.net/200000722513/product/11_4da101515945434e8296a6530a4aa643_master.jpg', 3890000.00, 17.99, N'GEARVN', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-2-white', N'https://product.hstatic.net/200000722513/product/11_4da101515945434e8296a6530a4aa643_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(2, 2, N'Razer DeathAdder V3 HyperSpeed Wireless', N'Chuột gaming không dây công thái học trọng lượng khoảng 55 g, sử dụng cảm biến Focus X 26K. Sản phẩm có 8 nút, switch quang học và thời lượng pin dài.', 2130000.00, 0.00, 16, N'REAL-MS-012', 24, N'https://product.hstatic.net/200000722513/product/v9amb50o_6df2fc1a8a944bdbbf598f3f0dd408e4_master.png', 2990000.00, 28.76, N'GEARVN', N'https://gearvn.com/products/chuot-razer-deathadder-v3-hyperspeed-wireless', N'https://product.hstatic.net/200000722513/product/v9amb50o_6df2fc1a8a944bdbbf598f3f0dd408e4_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(3, 1, N'Logitech G733 LIGHTSPEED Wireless Black', N'Tai nghe gaming không dây màu đen, thiết kế nhẹ với đèn RGB và mic tháo rời. Kết nối LIGHTSPEED phù hợp chơi game, chat voice và sử dụng hằng ngày.', 2390000.00, 0.00, 16, N'REAL-HS-001', 24, N'https://product.hstatic.net/200000722513/product/ch-g733-lightspeed-wireless-black-666_2eb1a71d562e4a6d853a0f086723cbe3_f7f15fa3c25c4d6190c05c6db168fbf7_master.png', 2890000.00, 17.30, N'GEARVN', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-black', N'https://product.hstatic.net/200000722513/product/ch-g733-lightspeed-wireless-black-666_2eb1a71d562e4a6d853a0f086723cbe3_f7f15fa3c25c4d6190c05c6db168fbf7_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(3, 1, N'Logitech G733 LIGHTSPEED Wireless White', N'Tai nghe gaming không dây màu trắng, thiết kế nhẹ với đèn RGB và mic tháo rời. Sản phẩm phù hợp setup sáng màu và nhu cầu chơi game lâu.', 2390000.00, 0.00, 14, N'REAL-HS-002', 24, N'https://product.hstatic.net/200000722513/product/-g733-lightspeed-wireless-white-66666_142abc4187744aa7b7fe009d7486696c_5a3256dbfe0746d9a5549eb5e11bf773_master.png', 2890000.00, 17.30, N'GEARVN', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-white', N'https://product.hstatic.net/200000722513/product/-g733-lightspeed-wireless-white-66666_142abc4187744aa7b7fe009d7486696c_5a3256dbfe0746d9a5549eb5e11bf773_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(3, 1, N'Logitech G733 LIGHTSPEED Wireless Lilac', N'Tai nghe gaming không dây màu lilac, thiết kế nhẹ và nổi bật. Đèn RGB, mic tháo rời và kết nối LIGHTSPEED hỗ trợ chơi game không vướng dây.', 2390000.00, 0.00, 8, N'REAL-HS-003', 24, N'https://product.hstatic.net/200000722513/product/71ffzv1rkzl._ac_sl1500_1_866730414efa4f1e9477e7bc6472bd2d_361fa5af17db4aed818cc91c377cc2d6_master.jpg', 2890000.00, 17.30, N'GEARVN', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-lilac', N'https://product.hstatic.net/200000722513/product/71ffzv1rkzl._ac_sl1500_1_866730414efa4f1e9477e7bc6472bd2d_361fa5af17db4aed818cc91c377cc2d6_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(3, 1, N'Logitech G733 K/DA LIGHTSPEED Wireless', N'Phiên bản Logitech G733 K/DA với họa tiết đặc biệt, kết nối LIGHTSPEED và thiết kế nhẹ. Tai nghe có RGB và mic tháo rời, phù hợp người yêu thích phong cách K/DA.', 2390000.00, 0.00, 6, N'REAL-HS-004', 24, N'https://product.hstatic.net/200000722513/product/g733_6f97109db5774b769bf60c5d225d8254_4de33d965aa442f29e9c7ac94fea34af_master.png', 3999000.00, 40.24, N'GEARVN', N'https://gearvn.com/products/tai-nghe-logitech-g733-k-da-lightspeed-wireless', N'https://product.hstatic.net/200000722513/product/g733_6f97109db5774b769bf60c5d225d8254_4de33d965aa442f29e9c7ac94fea34af_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(3, 5, N'HyperX Cloud III Wired Black', N'Tai nghe gaming có dây HyperX Cloud III màu đen, sử dụng driver 53 mm và mic tháo rời. Hỗ trợ jack 3.5 mm, USB-A, USB-C và âm thanh vòm 7.1.', 2290000.00, 0.00, 12, N'REAL-HS-005', 24, N'https://product.hstatic.net/200000722513/product/hinh-1_06b4ca8ba58943b19ace76203ecc8b01_db698b18b73a43a7955f45f105ba989e_master.gif', 3300000.00, 30.61, N'GEARVN', N'https://gearvn.com/products/tai-nghe-hp-hyperx-cloud-iii-black', N'https://product.hstatic.net/200000722513/product/hinh-1_06b4ca8ba58943b19ace76203ecc8b01_db698b18b73a43a7955f45f105ba989e_master.gif', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(3, 5, N'HyperX Cloud III Wireless Black', N'Tai nghe gaming không dây HyperX Cloud III màu đen, thiết kế over-ear êm và mic tháo rời. Sản phẩm phù hợp chơi game dài giờ và cần không gian sử dụng gọn dây.', 3290000.00, 0.00, 10, N'REAL-HS-006', 24, N'https://product.hstatic.net/200000722513/product/q0wcp8h5_955f4a8d44b14005a4be5f6ecdb1f429_master.png', 4390000.00, 25.06, N'GEARVN', N'https://gearvn.com/products/tai-nghe-hp-hyperx-cloud-iii-wireless-black', N'https://product.hstatic.net/200000722513/product/q0wcp8h5_955f4a8d44b14005a4be5f6ecdb1f429_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(3, 2, N'Razer BlackShark V2 Pro Black 2023', N'Tai nghe esports không dây màu đen với mic chất lượng cao và thiết kế cách âm thụ động. BlackShark V2 Pro 2023 phù hợp game FPS và giao tiếp đội nhóm.', 5290000.00, 0.00, 7, N'REAL-HS-007', 24, N'https://product.hstatic.net/200000722513/product/hinh-1_4cbc386feec34fcfb9d471183ed17ab5_compact_b3f56466da534d85b770e72763d03342_master.gif', 5290000.00, 0.00, N'GEARVN', N'https://gearvn.com/products/tai-nghe-razer-black-shark-v2-pro-black-2023', N'https://product.hstatic.net/200000722513/product/hinh-1_4cbc386feec34fcfb9d471183ed17ab5_compact_b3f56466da534d85b770e72763d03342_master.gif', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(3, 2, N'Razer BlackShark V2 Pro White 2023', N'Tai nghe esports không dây màu trắng với mic chất lượng cao và thiết kế cách âm thụ động. Phiên bản 2023 phù hợp setup trắng và nhu cầu thi đấu.', 5290000.00, 0.00, 6, N'REAL-HS-008', 24, N'https://product.hstatic.net/200000722513/product/hinh_1e290568009448acbbef8de22f7e3982_large_da055198833b4699b89eb8016c310f63_master.gif', 5290000.00, 0.00, N'GEARVN', N'https://gearvn.com/products/tai-nghe-razer-black-shark-v2-pro-white-2023', N'https://product.hstatic.net/200000722513/product/hinh_1e290568009448acbbef8de22f7e3982_large_da055198833b4699b89eb8016c310f63_master.gif', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(6, 5, N'HyperX QuadCast 2S RGB Microphone Black', N'Micro USB condenser màu đen dành cho stream, podcast và voice chat. QuadCast 2S có đèn RGB, giá chống rung tích hợp và nhiều chế độ thu âm.', 5290000.00, 0.00, 9, N'REAL-MIC-001', 24, N'https://product.hstatic.net/200000722513/product/hyperx_quadcast_2_s_9a273aa_main_d08e250e7c244a8e9eac7f8ddab010c7_master.png', 5590000.00, 5.37, N'GEARVN', N'https://gearvn.com/products/micro-kingston-hyperx-quadcast-2s-rgb', N'https://product.hstatic.net/200000722513/product/hyperx_quadcast_2_s_9a273aa_main_d08e250e7c244a8e9eac7f8ddab010c7_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(6, 5, N'HyperX QuadCast 2 Microphone White', N'Micro USB condenser HyperX QuadCast 2 màu trắng, hỗ trợ độ phân giải 24-bit/96 kHz và bốn hướng thu. Thiết kế phù hợp stream, podcast và họp trực tuyến.', 3750000.00, 0.00, 7, N'REAL-MIC-002', 24, N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-kingston-hyperx-quadcast-2-white-8_68a5a7bb655c43f4b54d113a3230d5e6_master.jpg', 4190000.00, 10.50, N'GEARVN', N'https://gearvn.com/products/micro-kingston-hyperx-quadcast-2-white', N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-kingston-hyperx-quadcast-2-white-8_68a5a7bb655c43f4b54d113a3230d5e6_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(6, 2, N'Razer Seiren V3 Mini White', N'Micro USB condenser cỡ nhỏ màu trắng, hướng thu supercardioid giúp tập trung vào giọng nói. Thiết kế plug-and-play phù hợp stream, học online và voice chat.', 1290000.00, 0.00, 15, N'REAL-MIC-003', 12, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_white_2023__render_01_551f10b96f4448e788b5f14b76ef2592_master.png', 1370000.00, 5.84, N'GEARVN', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_white_2023__render_01_551f10b96f4448e788b5f14b76ef2592_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(6, 2, N'Razer Seiren V3 Mini Black', N'Micro USB condenser cỡ nhỏ màu đen, hướng thu supercardioid giúp giảm âm thanh từ hai bên. Sản phẩm phù hợp bàn làm việc nhỏ và nhu cầu thu giọng trực tiếp.', 1290000.00, 0.00, 15, N'REAL-MIC-004', 12, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini___2023__render_01_826b6625c73a4629aceb74f25bca9550_master.png', 1370000.00, 5.84, N'GEARVN', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'https://product.hstatic.net/200000722513/product/seiren_v3_mini___2023__render_01_826b6625c73a4629aceb74f25bca9550_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(6, 2, N'Razer Seiren V3 Mini Quartz', N'Micro USB condenser cỡ nhỏ màu quartz, thiết kế nổi bật cho setup pastel. Hướng thu tập trung vào giọng nói, phù hợp stream và họp trực tuyến.', 1290000.00, 0.00, 8, N'REAL-MIC-005', 12, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_quartz__2023__render_01_3ae3913fe0eb481c8d61908af61b9d32_master.png', 1370000.00, 5.84, N'GEARVN', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_quartz__2023__render_01_3ae3913fe0eb481c8d61908af61b9d32_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'EXACT_VARIANT_IMAGE', 0, 1),
(6, 5, N'HyperX SoloCast 2 Microphone Black', N'Micro USB condenser HyperX SoloCast 2 màu đen với capsule 14 mm và hướng thu cardioid. Kết nối USB-C, thao tác chạm để tắt tiếng và phù hợp thu giọng đơn giản.', 1650000.00, 0.00, 10, N'REAL-MIC-006', 24, N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-hyperx-solocast-2-black-1_6970929c319b482495b55084c4f1a8ee_master.jpg', 1990000.00, 17.09, N'GEARVN', N'https://gearvn.com/products/micro-hyperx-solocast-2-black', N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-hyperx-solocast-2-black-1_6970929c319b482495b55084c4f1a8ee_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(5, 2, N'Razer Gigantus V2 Large', N'Lót chuột Razer Gigantus V2 kích thước Large 450 x 400 x 3 mm. Bề mặt vải dệt tối ưu kiểm soát và đế cao su giúp pad bám chắc mặt bàn.', 690000.00, 0.00, 20, N'REAL-PAD-001', 0, N'https://product.hstatic.net/200000722513/product/lot-chuot-razer-gigantus-v2-large-666_2feb401d03c7477687570a956024dc2a_6eca58a00f414e8ea64df20755f71a2e_master.jpg', 690000.00, 0.00, N'GEARVN', N'https://gearvn.com/products/lot-chuot-razer-gigantus-v2-large', N'https://product.hstatic.net/200000722513/product/lot-chuot-razer-gigantus-v2-large-666_2feb401d03c7477687570a956024dc2a_6eca58a00f414e8ea64df20755f71a2e_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(5, 2, N'Razer Gigantus V2 Counter-Strike 2 Edition', N'Lót chuột Razer Gigantus V2 phiên bản Counter-Strike 2, kích thước Large 450 x 400 x 3 mm. Bề mặt vải hỗ trợ tracking ổn định và họa tiết CS2 tạo điểm nhấn cho setup.', 1120000.00, 0.00, 12, N'REAL-PAD-002', 0, N'https://cdn.hstatic.net/products/200000722513/gearvn-lot-chuot-razer-gigantus-v2-counter-strike-2-edition-1_b97f1e7396874a0f9fae1fbeb8636dce_master.png', 1190000.00, 5.88, N'GEARVN', N'https://gearvn.com/products/lot-chuot-razer-gigantus-v2-counter-strike-2-edition', N'https://cdn.hstatic.net/products/200000722513/gearvn-lot-chuot-razer-gigantus-v2-counter-strike-2-edition-1_b97f1e7396874a0f9fae1fbeb8636dce_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(5, 4, N'SteelSeries QcK Mini', N'Lót chuột SteelSeries QcK Mini kích thước 250 x 210 x 2 mm. Bề mặt vải micro-woven và đế cao su phù hợp bàn nhỏ, laptop hoặc nhu cầu di chuyển.', 170000.00, 0.00, 30, N'REAL-PAD-003', 0, N'https://product.hstatic.net/200000722513/product/9017_1_403877065bc54e3a9c5098fdfeb709ce_master.jpg', 250000.00, 32.00, N'GEARVN', N'https://gearvn.com/products/steelseries-qck-mini', N'https://product.hstatic.net/200000722513/product/9017_1_403877065bc54e3a9c5098fdfeb709ce_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(5, 4, N'SteelSeries QcK Heavy Large', N'Lót chuột SteelSeries QcK Heavy Large kích thước 450 x 400 x 6 mm. Bề mặt vải mịn, đế cao su dày và không gian rê chuột rộng cho game FPS.', 590000.00, 0.00, 22, N'REAL-PAD-004', 0, N'https://cdn11.bigcommerce.com/s-ms4wz8cgi2/images/stencil/608x608/products/95260/22684/MOSSTEQCKHL__00881.1696667109.jpg?c=1', 750000.00, 21.33, N'GEARVN', N'https://gearvn.com/products/steelseries-qck-heavy-mousepad', N'https://cdn11.bigcommerce.com/s-ms4wz8cgi2/images/stencil/608x608/products/95260/22684/MOSSTEQCKHL__00881.1696667109.jpg?c=1', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(5, 4, N'SteelSeries QcK XXL', N'Lót chuột SteelSeries QcK XXL kích thước 900 x 400 x 4 mm. Pad phủ rộng cả bàn, bề mặt vải mịn và đế cao su chống trượt.', 890000.00, 0.00, 18, N'REAL-PAD-005', 0, N'https://product.hstatic.net/200000722513/product/azaudio-steelseries-qckxxl_fa15ce30c4824264a5635f0f42c51e99_master.jpg', 1090000.00, 18.35, N'GEARVN', N'https://gearvn.com/products/steelseries-qck-xxl', N'https://product.hstatic.net/200000722513/product/azaudio-steelseries-qckxxl_fa15ce30c4824264a5635f0f42c51e99_master.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(7, 9, N'Kingston NV2 1TB M.2 PCIe 4.0 NVMe', N'SSD Kingston NV2 dung lượng 1 TB, chuẩn M.2 2280 PCIe 4.0 NVMe. Phù hợp nâng cấp máy tính, laptop để tăng tốc khởi động hệ điều hành và tải game.', 1690000.00, 0.00, 18, N'REAL-SSD-001', 36, N'https://product.hstatic.net/200000722513/product/ktc-product-ssd-snv2s-1000g-3-lg_359789fb8cd44b7d923935579b504c0e_c763526c5f4844d9a0b8c17d50a90460_master.png', 1990000.00, 15.08, N'GEARVN', N'https://gearvn.com/products/ssd-kingston-nv2-1tb-m-2-pcie-nvme-gen4', N'https://product.hstatic.net/200000722513/product/ktc-product-ssd-snv2s-1000g-3-lg_359789fb8cd44b7d923935579b504c0e_c763526c5f4844d9a0b8c17d50a90460_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(7, 10, N'Samsung 990 PRO 1TB M.2 PCIe 4.0 NVMe', N'SSD Samsung 990 PRO dung lượng 1 TB, chuẩn M.2 PCIe 4.0 NVMe. Dòng hiệu năng cao phù hợp máy gaming, workstation và tác vụ cần tốc độ truy xuất lớn.', 3490000.00, 0.00, 10, N'REAL-SSD-002', 60, N'https://multimedia.bbycastatic.ca/multimedia/products/500x500/166/16624/16624802.jpg', 4390000.00, 20.50, N'GEARVN', N'https://gearvn.com/products/o-cung-ssd-samsung-990-pro-1tb-m-2-pcie-gen4-nvme-mz-v9p1t0bw', N'https://multimedia.bbycastatic.ca/multimedia/products/500x500/166/16624/16624802.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(7, 10, N'Samsung 990 PRO 2TB M.2 PCIe 4.0 NVMe', N'SSD Samsung 990 PRO dung lượng 2 TB, chuẩn M.2 PCIe 4.0 NVMe. Dung lượng lớn phù hợp cài nhiều game, phần mềm và dữ liệu dự án.', 6490000.00, 0.00, 8, N'REAL-SSD-003', 60, N'https://itg-direct.biz/uploads/NVMe_SSD/990%20PRO/2TB/MZ-V9P2T0BW_001_Front_Black_1600x1600.jpg', 7590000.00, 14.49, N'GEARVN', N'https://gearvn.com/products/ssd-samsung-990-pro-2tb-m-2-pcie-gen-4-nvme-mz-v9p2t0bw', N'https://itg-direct.biz/uploads/NVMe_SSD/990%20PRO/2TB/MZ-V9P2T0BW_001_Front_Black_1600x1600.jpg', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 1, 1),
(7, 10, N'Samsung 990 PRO 4TB M.2 PCIe 4.0 NVMe', N'SSD Samsung 990 PRO dung lượng 4 TB, chuẩn M.2 PCIe 4.0 NVMe. Lựa chọn dung lượng cao cho máy gaming, sáng tạo nội dung và workstation.', 21990000.00, 0.00, 5, N'REAL-SSD-004', 60, N'https://product.hstatic.net/200000722513/product/vn-990pro-nvme-m2-ssd-mz-v9p4t0b__3__6be2da12adb145f0901041df2b0d723f_master.png', 24990000.00, 12.00, N'GEARVN', N'https://gearvn.com/products/o-cung-ssd-samsung-990-pro-4tb-m2-pcie-gen4-nvme', N'https://product.hstatic.net/200000722513/product/vn-990pro-nvme-m2-ssd-mz-v9p4t0b__3__6be2da12adb145f0901041df2b0d723f_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1),
(7, 10, N'Samsung T5 EVO Portable SSD 2TB', N'SSD di động Samsung T5 EVO dung lượng 2 TB, kết nối USB 3.2 Gen 1. Tốc độ đọc ghi tuần tự lên đến 460 MB/s, vỏ bọc chắc chắn và tiện mang theo.', 2990000.00, 0.00, 9, N'REAL-SSD-005', 36, N'https://product.hstatic.net/200000722513/product/vn-portable-ssd-t5-evo-mu-ph2t0s_8007858882c04bde80db2e9a9f820f82_master.png', 2990000.00, 0.00, N'GEARVN', N'https://gearvn.com/products/o-cung-di-dong-ssd-samsung-t5-evo-2tb-mu-ph2t0s-ww', N'https://product.hstatic.net/200000722513/product/vn-portable-ssd-t5-evo-mu-ph2t0s_8007858882c04bde80db2e9a9f820f82_master.png', '2026-07-12T00:00:00', N'IN_STOCK', N'DIRECT_PAGE', 0, 1);
GO

INSERT INTO tblProductImages(productID, imageUrl, sourceUrl, altText, isMain, sortOrder)
VALUES
(1, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_white_typing-min_8862d9660075496abbd81fcb0a42fff3_master.png', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-white', N'Logitech PRO X TKL RAPID White - main image', 1, 1),
(2, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_ra_9bf40e3a51fb4a7ea8a6a5794279350f_master.png', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-black-1', N'Logitech PRO X TKL RAPID Black - main image', 1, 1),
(3, N'https://product.hstatic.net/200000722513/product/high_resolution_png-pro_x_tkl_rapid_magenta_3qtr_r-min_c26d07ae680241489a002a39a8313375_master.png', N'https://gearvn.com/products/ban-phim-logitech-pro-x-tkl-rapid-white', N'Logitech PRO X TKL RAPID Magenta - main image', 1, 1),
(4, N'https://product.hstatic.net/200000722513/product/1_5b2f7891bf434a7aab9f1abdba56c17e_master.jpg', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-black', N'Logitech G Pro X TKL LIGHTSPEED Tactile Black - main image', 1, 1),
(5, N'https://product.hstatic.net/200000722513/product/earvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-white-1_d383291768ef4233b0c2b2491c4f89d0_master.jpg', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-white', N'Logitech G Pro X TKL LIGHTSPEED Tactile White - main image', 1, 1),
(6, N'https://product.hstatic.net/200000722513/product/gearvn-ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-pink-1_24946e56209e49bf9ae6a6431bec80bc_master.png', N'https://gearvn.com/products/ban-phim-logitech-g-pro-x-tkl-light-speed-tactile-switch-pink', N'Logitech G Pro X TKL LIGHTSPEED Tactile Pink - main image', 1, 1),
(7, N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-green-switch', N'Razer BlackWidow V4 Green Switch - main image', 1, 1),
(8, N'https://product.hstatic.net/200000722513/product/2_f69a2d419371436083b3a5521ebec66c_master.jpg', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-yellow-switch', N'Razer BlackWidow V4 Yellow Switch - main image', 1, 1),
(9, N'https://product.hstatic.net/200000722513/product/5ukigevd_4991bc01b2c14305877fd26223ccef8f_master.png', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-75-black-tactile', N'Razer BlackWidow V4 75% Black Tactile - main image', 1, 1),
(10, N'https://product.hstatic.net/200000722513/product/b3ver24z_39c09f4db42b4078ac82013a19385b21_master.png', N'https://gearvn.com/products/ban-phim-razer-blackwidow-v4-75-white-tactile', N'Razer BlackWidow V4 75% White Tactile - main image', 1, 1),
(11, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-brown-switch', N'Corsair K70 PRO Brown Switch - main image', 1, 1),
(12, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-red-switch', N'Corsair K70 PRO Red Switch - main image', 1, 1),
(13, N'https://product.hstatic.net/200000722513/product/a3aab289f9746468afc73decb791dab_c11241e0d957430cb85e9a67cfc84c0f_large_b716a7d97d7d4759976563d54afacad5_master.png', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-brown-switch', N'Corsair K70 PRO Blue Switch - main image', 1, 1),
(14, N'https://product.hstatic.net/200000722513/product/ban-phim-co-khong-day-corsair-k7_e98505220fb44a4f88e56bfb936ec073_master.png', N'https://gearvn.com/products/ban-phim-corsair-k70-pro-mini-wireless-rgb-mx-red-black', N'Corsair K70 PRO MINI Wireless RGB MX Red Black - main image', 1, 1),
(15, N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-black-666_83650815ce2e486f9108dbbb17c29159_1450bb4a9bd34dcb92fc77f627eb600d_master.jpg', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'Logitech G Pro X Superlight Wireless Black - main image', 1, 1),
(16, N'https://product.hstatic.net/200000722513/product/g-pro-x-superlight-wireless-white-666_1b449789ba424d6bb38370ca7bdecf2a_01499c0fa7d14e60902fea481990bdd1_master.jpg', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'Logitech G Pro X Superlight Wireless White - main image', 1, 1),
(17, N'https://product.hstatic.net/200000722513/product/ech-g-pro-x-superlight-wireless-red-1_e9b9c83c5b014121b05142091ca1a7b7_004abc48664340e79e53c5af323a2355_master.jpg', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'Logitech G Pro X Superlight Wireless Red - main image', 1, 1),
(18, N'https://product.hstatic.net/200000722513/product/1_81fcd168337f4753b00f14e761806a93_accbc40c9e3140a2a6a18cace29cb11a_master.png', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-wireless-black', N'Logitech G Pro X Superlight Wireless Pink - main image', 1, 1),
(19, N'https://product.hstatic.net/200000722513/product/thumbchuot_acc1428f2df24917bbb963b7e16098ed_c67ceca043874fd69d778f62c28c63f4_master.png', N'https://gearvn.com/products/chuot-razer-deathadder-v3-pro-wireless', N'Razer DeathAdder V3 Pro Wireless Black - main image', 1, 1),
(20, N'https://product.hstatic.net/200000722513/product/f7a42cd48b1a7f325af695b3dba_1024x1024_d0730f9347bd45858c1a36aa992b51fb_64e87797e31545279c73ab9f23cf1228_master.png', N'https://gearvn.com/products/chuot-razer-deathadder-v3-pro-wireless', N'Razer DeathAdder V3 Pro Wireless White - main image', 1, 1),
(21, N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-white_69229c9ba5534ad5bfae7d827037a28f_365394a31b6342e4949249099adb755e_master.png', N'https://gearvn.com/products/chuot-logitech-g502-x-plus-lightspeed-white', N'Logitech G502 X Plus LIGHTSPEED White - main image', 1, 1),
(22, N'https://product.hstatic.net/200000722513/product/g502x-plus-gallery-2-black_1db5bbb43d2f443ea2eaf758a6f97e77_ba770c37d454493f986eaaf4e81bddcf_master.png', N'https://gearvn.com/products/chuot-logitech-g502-x-plus-lightspeed-white', N'Logitech G502 X Plus LIGHTSPEED Black - main image', 1, 1),
(23, N'https://cdn.hstatic.net/products/200000722513/chuot-razer-khong-day-viper-v4-pro-den-1_87e1cc28460d4463bf93f4dad931cb86_master.jpg', N'https://gearvn.com/products/chuot-razer-khong-day-viper-v3-pro-den', N'Razer Viper V3 Pro Wireless Black - main image', 1, 1),
(24, N'https://product.hstatic.net/200000722513/product/3_7c1bf2ff4e504450a42de78e6cc48087_master.jpg', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-2-black', N'Logitech G Pro X Superlight 2 Black - main image', 1, 1),
(25, N'https://product.hstatic.net/200000722513/product/11_4da101515945434e8296a6530a4aa643_master.jpg', N'https://gearvn.com/products/chuot-logitech-g-pro-x-superlight-2-white', N'Logitech G Pro X Superlight 2 White - main image', 1, 1),
(26, N'https://product.hstatic.net/200000722513/product/v9amb50o_6df2fc1a8a944bdbbf598f3f0dd408e4_master.png', N'https://gearvn.com/products/chuot-razer-deathadder-v3-hyperspeed-wireless', N'Razer DeathAdder V3 HyperSpeed Wireless - main image', 1, 1),
(27, N'https://product.hstatic.net/200000722513/product/ch-g733-lightspeed-wireless-black-666_2eb1a71d562e4a6d853a0f086723cbe3_f7f15fa3c25c4d6190c05c6db168fbf7_master.png', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-black', N'Logitech G733 LIGHTSPEED Wireless Black - main image', 1, 1),
(28, N'https://product.hstatic.net/200000722513/product/-g733-lightspeed-wireless-white-66666_142abc4187744aa7b7fe009d7486696c_5a3256dbfe0746d9a5549eb5e11bf773_master.png', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-white', N'Logitech G733 LIGHTSPEED Wireless White - main image', 1, 1),
(29, N'https://product.hstatic.net/200000722513/product/71ffzv1rkzl._ac_sl1500_1_866730414efa4f1e9477e7bc6472bd2d_361fa5af17db4aed818cc91c377cc2d6_master.jpg', N'https://gearvn.com/products/tai-nghe-logitech-g733-lightspeed-wireless-lilac', N'Logitech G733 LIGHTSPEED Wireless Lilac - main image', 1, 1),
(30, N'https://product.hstatic.net/200000722513/product/g733_6f97109db5774b769bf60c5d225d8254_4de33d965aa442f29e9c7ac94fea34af_master.png', N'https://gearvn.com/products/tai-nghe-logitech-g733-k-da-lightspeed-wireless', N'Logitech G733 K/DA LIGHTSPEED Wireless - main image', 1, 1),
(31, N'https://product.hstatic.net/200000722513/product/hinh-1_06b4ca8ba58943b19ace76203ecc8b01_db698b18b73a43a7955f45f105ba989e_master.gif', N'https://gearvn.com/products/tai-nghe-hp-hyperx-cloud-iii-black', N'HyperX Cloud III Wired Black - main image', 1, 1),
(32, N'https://product.hstatic.net/200000722513/product/q0wcp8h5_955f4a8d44b14005a4be5f6ecdb1f429_master.png', N'https://gearvn.com/products/tai-nghe-hp-hyperx-cloud-iii-wireless-black', N'HyperX Cloud III Wireless Black - main image', 1, 1),
(33, N'https://product.hstatic.net/200000722513/product/hinh-1_4cbc386feec34fcfb9d471183ed17ab5_compact_b3f56466da534d85b770e72763d03342_master.gif', N'https://gearvn.com/products/tai-nghe-razer-black-shark-v2-pro-black-2023', N'Razer BlackShark V2 Pro Black 2023 - main image', 1, 1),
(34, N'https://product.hstatic.net/200000722513/product/hinh_1e290568009448acbbef8de22f7e3982_large_da055198833b4699b89eb8016c310f63_master.gif', N'https://gearvn.com/products/tai-nghe-razer-black-shark-v2-pro-white-2023', N'Razer BlackShark V2 Pro White 2023 - main image', 1, 1),
(35, N'https://product.hstatic.net/200000722513/product/hyperx_quadcast_2_s_9a273aa_main_d08e250e7c244a8e9eac7f8ddab010c7_master.png', N'https://gearvn.com/products/micro-kingston-hyperx-quadcast-2s-rgb', N'HyperX QuadCast 2S RGB Microphone Black - main image', 1, 1),
(36, N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-kingston-hyperx-quadcast-2-white-8_68a5a7bb655c43f4b54d113a3230d5e6_master.jpg', N'https://gearvn.com/products/micro-kingston-hyperx-quadcast-2-white', N'HyperX QuadCast 2 Microphone White - main image', 1, 1),
(37, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_white_2023__render_01_551f10b96f4448e788b5f14b76ef2592_master.png', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'Razer Seiren V3 Mini White - main image', 1, 1),
(38, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini___2023__render_01_826b6625c73a4629aceb74f25bca9550_master.png', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'Razer Seiren V3 Mini Black - main image', 1, 1),
(39, N'https://product.hstatic.net/200000722513/product/seiren_v3_mini_quartz__2023__render_01_3ae3913fe0eb481c8d61908af61b9d32_master.png', N'https://gearvn.com/products/microphone-razer-seiren-v3-mini-white', N'Razer Seiren V3 Mini Quartz - main image', 1, 1),
(40, N'https://cdn.hstatic.net/products/200000722513/gearvn-micro-hyperx-solocast-2-black-1_6970929c319b482495b55084c4f1a8ee_master.jpg', N'https://gearvn.com/products/micro-hyperx-solocast-2-black', N'HyperX SoloCast 2 Microphone Black - main image', 1, 1),
(41, N'https://product.hstatic.net/200000722513/product/lot-chuot-razer-gigantus-v2-large-666_2feb401d03c7477687570a956024dc2a_6eca58a00f414e8ea64df20755f71a2e_master.jpg', N'https://gearvn.com/products/lot-chuot-razer-gigantus-v2-large', N'Razer Gigantus V2 Large - main image', 1, 1),
(42, N'https://cdn.hstatic.net/products/200000722513/gearvn-lot-chuot-razer-gigantus-v2-counter-strike-2-edition-1_b97f1e7396874a0f9fae1fbeb8636dce_master.png', N'https://gearvn.com/products/lot-chuot-razer-gigantus-v2-counter-strike-2-edition', N'Razer Gigantus V2 Counter-Strike 2 Edition - main image', 1, 1),
(43, N'https://product.hstatic.net/200000722513/product/9017_1_403877065bc54e3a9c5098fdfeb709ce_master.jpg', N'https://gearvn.com/products/steelseries-qck-mini', N'SteelSeries QcK Mini - main image', 1, 1),
(44, N'https://cdn11.bigcommerce.com/s-ms4wz8cgi2/images/stencil/608x608/products/95260/22684/MOSSTEQCKHL__00881.1696667109.jpg?c=1', N'https://gearvn.com/products/steelseries-qck-heavy-mousepad', N'SteelSeries QcK Heavy Large - main image', 1, 1),
(45, N'https://product.hstatic.net/200000722513/product/azaudio-steelseries-qckxxl_fa15ce30c4824264a5635f0f42c51e99_master.jpg', N'https://gearvn.com/products/steelseries-qck-xxl', N'SteelSeries QcK XXL - main image', 1, 1),
(46, N'https://product.hstatic.net/200000722513/product/ktc-product-ssd-snv2s-1000g-3-lg_359789fb8cd44b7d923935579b504c0e_c763526c5f4844d9a0b8c17d50a90460_master.png', N'https://gearvn.com/products/ssd-kingston-nv2-1tb-m-2-pcie-nvme-gen4', N'Kingston NV2 1TB M.2 PCIe 4.0 NVMe - main image', 1, 1),
(47, N'https://multimedia.bbycastatic.ca/multimedia/products/500x500/166/16624/16624802.jpg', N'https://gearvn.com/products/o-cung-ssd-samsung-990-pro-1tb-m-2-pcie-gen4-nvme-mz-v9p1t0bw', N'Samsung 990 PRO 1TB M.2 PCIe 4.0 NVMe - main image', 1, 1),
(48, N'https://itg-direct.biz/uploads/NVMe_SSD/990%20PRO/2TB/MZ-V9P2T0BW_001_Front_Black_1600x1600.jpg', N'https://gearvn.com/products/ssd-samsung-990-pro-2tb-m-2-pcie-gen-4-nvme-mz-v9p2t0bw', N'Samsung 990 PRO 2TB M.2 PCIe 4.0 NVMe - main image', 1, 1),
(49, N'https://product.hstatic.net/200000722513/product/vn-990pro-nvme-m2-ssd-mz-v9p4t0b__3__6be2da12adb145f0901041df2b0d723f_master.png', N'https://gearvn.com/products/o-cung-ssd-samsung-990-pro-4tb-m2-pcie-gen4-nvme', N'Samsung 990 PRO 4TB M.2 PCIe 4.0 NVMe - main image', 1, 1),
(50, N'https://product.hstatic.net/200000722513/product/vn-portable-ssd-t5-evo-mu-ph2t0s_8007858882c04bde80db2e9a9f820f82_master.png', N'https://gearvn.com/products/o-cung-di-dong-ssd-samsung-t5-evo-2tb-mu-ph2t0s-ww', N'Samsung T5 EVO Portable SSD 2TB - main image', 1, 1);
GO

INSERT INTO tblAddresses(userID, receiverName, receiverPhone, province, district, ward, detailAddress, isDefault) VALUES
(3, N'Tran Minh Quan', N'0912000001', N'TP. Hồ Chí Minh', N'Quận 1', N'Phường Bến Nghé', N'12 Nguyễn Huệ', 1),
(3, N'Tran Minh Quan', N'0912000001', N'TP. Hồ Chí Minh', N'Quận 7', N'Phường Tân Phong', N'25 Nguyễn Thị Thập', 0),
(4, N'Le Gia Huy', N'0912000002', N'Hà Nội', N'Cầu Giấy', N'Dịch Vọng', N'88 Trần Thái Tông', 1),
(5, N'Pham Ngoc Anh', N'0912000003', N'Đà Nẵng', N'Hải Châu', N'Thạch Thang', N'19 Bạch Đằng', 1),
(6, N'Hoang Bao Nam', N'0912000004', N'Cần Thơ', N'Ninh Kiều', N'An Khánh', N'45 Nguyễn Văn Cừ', 1);
GO

INSERT INTO tblCarts(userID) VALUES (3), (4), (5), (6);
GO

INSERT INTO tblCartItems(cartID, productID, quantity, unitPrice) VALUES
(1, 1, 1, 3590000.00),
(1, 15, 1, 2530000.00),
(1, 39, 1, 690000.00),
(2, 7, 1, 4040000.00),
(2, 27, 1, 2390000.00),
(3, 33, 1, 5290000.00),
(3, 45, 1, 890000.00),
(4, 47, 1, 3490000.00);
GO

INSERT INTO tblVouchers(code, description, discountType, discountValue, minOrderAmount, maxDiscountAmount, quantity, startDate, endDate) VALUES
(N'WELCOME10', N'Giảm 10% cho khách hàng mới', N'PERCENT', 10.00, 500000.00, 300000.00, 100, '2026-01-01', '2030-12-31'),
(N'GEAR50K', N'Giảm trực tiếp 50.000đ cho đơn từ 1.000.000đ', N'AMOUNT', 50000.00, 1000000.00, NULL, 200, '2026-01-01', '2030-12-31'),
(N'FREESHIP', N'Hỗ trợ phí vận chuyển 30.000đ', N'AMOUNT', 30000.00, 300000.00, NULL, 300, '2026-01-01', '2030-12-31'),
(N'VIP15', N'Giảm 15% tối đa 700.000đ cho đơn lớn', N'PERCENT', 15.00, 5000000.00, 700000.00, 50, '2026-01-01', '2030-12-31');
GO

INSERT INTO tblOrders(
    orderNumber, userID, addressID, voucherID, orderStatus,
    subtotal, discountAmount, shippingFee, totalAmount,
    customerNote, createdAt
) VALUES
(N'GGS20260001', 3, 1, 1, N'COMPLETED',
 6120000.00, 300000.00, 30000.00, 5850000.00,
 N'Giao giờ hành chính', '2026-06-01T10:00:00'),

(N'GGS20260002', 4, 3, NULL, N'SHIPPING',
 6430000.00, 0.00, 30000.00, 6460000.00,
 N'Gọi trước khi giao', '2026-06-05T14:30:00'),

(N'GGS20260003', 5, 4, 2, N'CONFIRMED',
 7870000.00, 50000.00, 30000.00, 7850000.00,
 NULL, '2026-06-10T09:15:00'),

(N'GGS20260004', 6, 5, NULL, N'PENDING',
 6490000.00, 0.00, 30000.00, 6520000.00,
 N'Thanh toán VNPay', '2026-06-12T19:20:00');
GO

INSERT INTO tblOrderDetails(orderID, productID, productName, quantity, unitPrice, discountPercent, lineTotal) VALUES
(1, 1, N'Logitech PRO X TKL RAPID White', 1, 3590000.00, 0.00, 3590000.00),
(1, 15, N'Logitech G Pro X Superlight Wireless Black', 1, 2530000.00, 0.00, 2530000.00),
(2, 7, N'Razer BlackWidow V4 Green Switch', 1, 4040000.00, 0.00, 4040000.00),
(2, 27, N'Logitech G733 LIGHTSPEED Wireless Black', 1, 2390000.00, 0.00, 2390000.00),
(3, 33, N'HyperX QuadCast 2S RGB Microphone Black', 1, 5290000.00, 0.00, 5290000.00),
(3, 45, N'SteelSeries QcK Heavy XXL', 1, 890000.00, 0.00, 890000.00),
(3, 46, N'Kingston NV2 1TB M.2 PCIe 4.0 NVMe', 1, 1690000.00, 0.00, 1690000.00),
(4, 48, N'Samsung 990 PRO 2TB M.2 PCIe 4.0 NVMe', 1, 6490000.00, 0.00, 6490000.00);
GO

INSERT INTO tblPayments(orderID, paymentMethod, paymentStatus, amount, transactionCode, bankCode, paymentDate) VALUES
(1, N'COD', N'PAID', 5850000.00, N'COD-GGS20260001', NULL, '2026-06-01T10:05:00'),
(2, N'VNPAY', N'PAID', 6460000.00, N'VNPAY-20260605-0002', N'NCB', '2026-06-05T14:35:00'),
(3, N'COD', N'PENDING', 7850000.00, N'COD-GGS20260003', NULL, NULL),
(4, N'VNPAY', N'PENDING', 6520000.00, NULL, NULL, NULL);
GO

INSERT INTO tblShipments(orderID, carrier, trackingNumber, shipmentStatus, shippedDate, deliveredDate, shippingNote) VALUES
(1, N'GHN', N'GHN000001', N'DELIVERED', '2026-06-02T08:00:00', '2026-06-04T15:30:00', N'Đã giao thành công'),
(2, N'GHTK', N'GHTK000002', N'SHIPPED', '2026-06-04T10:00:00', NULL, N'Đang giao hàng'),
(3, N'Viettel Post', N'VTP000003', N'PREPARING', NULL, NULL, N'Đang đóng gói'),
(4, NULL, NULL, N'PREPARING', NULL, NULL, N'Chờ thanh toán');
GO

INSERT INTO tblReviews(userID, productID, orderID, rating, comment, isApproved, createdAt) VALUES
(3, 1, 1, 5, N'Bàn phím phản hồi nhanh, phù hợp game FPS.', 1, '2026-06-08T09:00:00'),
(3, 15, 1, 5, N'Chuột nhẹ và pin tốt.', 1, '2026-06-08T09:10:00'),
(4, 7, 2, 4, N'Hoàn thiện tốt, switch rõ tiếng.', 1, '2026-06-12T20:00:00'),
(4, 27, 2, 4, N'Tai nghe nhẹ, kết nối ổn định.', 1, '2026-06-12T20:10:00');
GO

INSERT INTO tblWishlist(userID, productID) VALUES
(3, 9),
(3, 21),
(4, 33),
(5, 47),
(6, 48);
GO


-- Useful views for dashboard/demo
CREATE VIEW vw_ProductList AS
SELECT
    p.productID,
    p.sku,
    p.productName,
    c.categoryName,
    b.brandName,
    p.price AS salePrice,
    p.originalPrice,
    p.discountPercent,
    p.verifiedDiscountPercent,
    CAST(ROUND(p.price - (p.price * p.discountPercent / 100.0), 0) AS DECIMAL(18,2)) AS finalPrice,
    p.stockQuantity,
    p.thumbnailUrl,
    p.sourceName,
    p.sourceUrl,
    p.priceCheckedAt,
    p.availabilityStatus,
    p.dataQuality,
    p.isFeatured,
    p.isActive
FROM tblProducts p
JOIN tblCategories c ON p.categoryID = c.categoryID
JOIN tblBrands b ON p.brandID = b.brandID;
GO

CREATE VIEW vw_OrderSummary AS
SELECT o.orderID, o.orderNumber, u.username, u.fullName, o.orderStatus,
       p.paymentMethod, p.paymentStatus, o.totalAmount, o.createdAt
FROM tblOrders o
JOIN tblUsers u ON o.userID = u.userID
LEFT JOIN tblPayments p ON o.orderID = p.orderID;
GO

CREATE VIEW vw_DashboardStats AS
SELECT
    (SELECT COUNT(*)
     FROM tblProducts
     WHERE isActive = 1) AS totalProducts,

    (SELECT COUNT(*)
     FROM tblUsers u
     INNER JOIN tblRoles r ON r.roleID = u.roleID
     WHERE r.roleName = N'Customer'
       AND u.status = N'ACTIVE') AS totalCustomers,

    (SELECT COUNT(*)
     FROM tblOrders) AS totalOrders,

    (SELECT ISNULL(SUM(totalAmount), 0)
     FROM tblOrders
     WHERE orderStatus = N'COMPLETED') AS totalRevenue;
GO

-- =========================================================
-- Final verification
-- Expected: 16 tables, 50 products, 50 main product images
-- =========================================================
SELECT COUNT(*) AS TotalTables
FROM sys.tables
WHERE name LIKE N'tbl%';

SELECT COUNT(*) AS TotalProducts
FROM tblProducts;

SELECT COUNT(*) AS TotalMainImages
FROM tblProductImages
WHERE isMain = 1;

SELECT COUNT(*) AS TotalUsers
FROM tblUsers;

SELECT COUNT(*) AS TotalOrders
FROM tblOrders;

SELECT sku, productName, thumbnailUrl
FROM tblProducts
WHERE sku IN (
    N'REAL-SSD-002',
    N'REAL-SSD-003',
    N'REAL-SSD-004',
    N'REAL-PAD-004'
)
ORDER BY sku;

SELECT *
FROM vw_DashboardStats;
GO

PRINT N'GamerGearStoreDB final assignment database created successfully.';
GO
