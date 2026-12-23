# Dmart - Webapp Quản Lý Cửa Hàng Bán Máy Tính, Laptop & Điện Thoại

**Dmart** là một ứng dụng web (Full-stack) được xây dựng nhằm hỗ trợ việc kinh doanh và quản lý cửa hàng thiết bị công nghệ (máy tính, laptop, điện thoại). Dự án được phát triển trong khuôn khổ môn học Công nghệ phần mềm (DoAnCNPM) sử dụng nền tảng **Java Spring Boot** và cơ sở dữ liệu **SQL Server**.

---

## 🚀 Tính Năng Chính

### 1. Dành cho Khách hàng (User)
* **Xem & Tìm kiếm sản phẩm:** Duyệt danh mục máy tính, laptop, điện thoại qua `CatalogController`.
* **Giỏ hàng & Đặt hàng:** Thêm, sửa, xóa sản phẩm trong giỏ hàng (`CartController`) và tiến hành thanh toán (`OrderController`).
* **Lịch sử đơn hàng:** Theo dõi trạng thái các đơn hàng đã đặt (`OrderHistoryDTO`).
* **Đánh giá & Bình luận:** Gửi nhận xét, đánh giá sản phẩm (`CommentController`, `ProductReviewSummaryDTO`).
* **Trợ lý ảo (Chatbot):** Tích hợp Chatbot hỗ trợ tư vấn khách hàng trực tuyến (`ChatbotController`).
* **Xác thực tài khoản:** Đăng ký, đăng nhập và phân quyền bảo mật (`AuthController`, `SecurityConfig`).

### 2. Dành cho Quản trị viên (Admin)
* **Bảng điều khiển (Dashboard):** Thống kê tổng quan tình hình kinh doanh (`AdminDashboardController`, `DashboardSummaryDTO`).
* **Quản lý tài khoản:** Quản lý thông tin và phân quyền người dùng (`AdminAccountController`, `RoleInitializer`).
* **Quản lý bình luận:** Kiểm duyệt, quản lý các đánh giá từ khách hàng (`AdminCommentController`).
* **Quản lý tải lên (Upload):** Hỗ trợ lưu trữ và hiển thị hình ảnh sản phẩm (`UploadResourceConfig`).

---

## 🛠️ Công Nghệ Sử Dụng

* **Backend:** Java, Spring Boot, Spring Security (mã hóa mật khẩu với `CompactPasswordEncoder`).
* **Build Tool:** Apache Maven (kèm Maven Wrapper `mvnw`).
* **Database:** Microsoft SQL Server (Schema `Dmart`).
* **IDE Khuyến nghị:** IntelliJ IDEA.
* **Kiến trúc:** MVC (Model - View - Controller) kết hợp DTO (Data Transfer Object).

---

## 📂 Cấu Trúc Dự Án

```text
DoAnCNPM/
└── dmart/
    └── dmart/
        ├── .mvn/                         # Cấu hình Maven Wrapper
        ├── src/
        │   └── main/
        │       └── java/com/dmart/dmart/
        │           ├── config/           # Cấu hình Bảo mật, Phân quyền, Upload
        │           ├── controller/       # Xử lý API & Điều hướng (Admin, Cart, Order, Chatbot...)
        │           ├── dto/              # Các đối tượng truyền tải dữ liệu
        │           └── DmartApplication.java
        ├── mvnw & mvnw.cmd               # Script chạy Maven
        └── pom.xml                       # Khai báo thư viện (Dependencies)
```

---

## ⚙️ Hướng Dẫn Cài Đặt & Chạy Dự Án

### Yêu cầu hệ thống
* **JDK:** Phiên bản 17 trở lên (kiểm tra trong `pom.xml`).
* **Database:** Microsoft SQL Server.
* **Maven:** Đã tích hợp sẵn Maven Wrapper trong dự án.

### Các bước thực hiện

1. **Clone dự án về máy:**
   ```bash
   git clone <đường-dẫn-repository-của-bạn>
   cd DoAnCNPM/dmart/dmart
   ```

2. **Cấu hình Cơ sở dữ liệu:**
   * Tạo một database mới trong SQL Server với tên `Dmart`.
   * Mở file cấu hình `src/main/resources/application.properties` (hoặc `.yml`) và cập nhật thông tin kết nối (`url`, `username`, `password`) cho phù hợp với máy của bạn.

3. **Tải thư viện và Build dự án:**
   * Trên Windows:
     ```cmd
     mvnw.cmd clean install
     ```
   * Trên macOS/Linux:
     ```bash
     ./mvnw clean install
     ```

4. **Khởi chạy ứng dụng:**
   * Chạy trực tiếp file `DmartApplication.java` từ IntelliJ IDEA.
   * Hoặc chạy bằng dòng lệnh:
     ```bash
     ./mvnw spring-boot:run
     ```
   * Truy cập ứng dụng tại: `http://localhost:8080`

---

## 📝 Ghi Chú
* Hệ thống sẽ tự động khởi tạo các vai trò (Roles) mặc định khi chạy lần đầu thông qua `RoleInitializer`.
* Dự án được phát triển phục vụ mục đích học tập và nghiên cứu.