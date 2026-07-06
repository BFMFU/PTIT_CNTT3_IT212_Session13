# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS) - HỆ THỐNG SMART E-SHOP
## Khách hàng: TechNova Retail
## Tài liệu chuẩn hóa theo tiêu chuẩn IEEE 830

---

## MỤC LỤC
1. [Mở Đầu (Introduction)](#1-mo-dau-introduction)
   - 1.1. Mục đích tài liệu (Purpose)
   - 1.2. Phạm vi dự án (Scope)
   - 1.3. Định nghĩa và Thuật ngữ (Definitions & Acronyms)
   - 1.4. Tài liệu tham chiếu (References)
2. [Mô Tả Tổng Quan (Overall Description)](#2-mo-ta-tong-quan-overall-description)
   - 2.1. Bối cảnh sản phẩm (Product Perspective)
   - 2.2. Các mục tiêu kinh doanh (Business Goals)
   - 2.3. Các bên liên quan (Stakeholders)
   - 2.4. Các tác nhân hệ thống (Actors)
   - 2.5. Các chức năng chính (Product Functions)
   - 2.6. Nhóm người dùng đặc trưng (User Classes)
   - 2.7. Môi trường vận hành (Operating Environment)
   - 2.8. Ràng buộc thiết kế và triển khai (Constraints)
   - 2.9. Giả định và Phụ thuộc (Assumptions & Dependencies)
3. [Yêu Cầu Chức Năng (Functional Requirements)](#3-yeu-cau-chuc-nang-functional-requirements)
   - 3.1. Danh sách yêu cầu chức năng (FR-001 đến FR-013)
4. [Yêu Cầu Phi Chức Năng (Non-Functional Requirements)](#4-yeu-cau-phi-chuc-nang-non-functional-requirements)
   - 4.1. Hiệu năng (Performance)
   - 4.2. Bảo mật (Security)
   - 4.3. Khả năng mở rộng (Scalability)
   - 4.4. Tính sẵn sàng (Availability)
   - 4.5. Độ tin cậy (Reliability)
   - 4.6. Khả năng bảo trì (Maintainability)
   - 4.7. Nhật ký hệ thống (Logging)
   - 4.8. Giám sát hệ thống (Monitoring)
   - 4.9. Kiểm toán hệ thống (Audit)
   - 4.10. Sao lưu và Khôi phục (Backup & Disaster Recovery)
   - 4.11. Tính tương thích (Compatibility)
5. [Đặc Tả Kịch Bản Sử Dụng (Use Cases)](#5-dac-ta-kich-ban-su-dung-use-cases)
   - 5.1. UC-01: Đăng ký & Đăng nhập tài khoản
   - 5.2. UC-02: Xem sản phẩm, Quản lý giỏ hàng & Đặt hàng
   - 5.3. UC-03: CRUD Sản phẩm (Nhân viên kho)
   - 5.4. UC-04: Xem Báo cáo Doanh thu (Manager)
   - 5.5. UC-05: Quản lý & Phân quyền nhân viên (Manager)
6. [Thiết Kế Cơ Sở Dữ Liệu (Database Design)](#6-thiet-ke-co-so-du-lieu-database-design)
   - 6.1. Danh sách thực thể (Entities)
   - 6.2. Thiết kế bảng chi tiết (Table Schemas)
   - 6.3. Ràng buộc & Tối ưu hóa (Constraints & Database Indexes)
7. [Đề Xuất RESTful API (API Suggestions)](#7-de-xuat-restful-api-api-suggestions)
   - 7.1. API Authentication & Authorization
   - 7.2. API danh mục & Sản phẩm (Public & Staff)
   - 7.3. API Giỏ hàng & Đơn hàng (Customer)
   - 7.4. API Báo cáo & Phân quyền (Manager)
8. [Biểu Đồ Hệ Thống (Mermaid Diagrams)](#8-bieu-do-he-thong-mermaid-diagrams)
   - 8.1. Use Case Diagram
   - 8.2. Entity-Relationship Diagram (ERD)
   - 8.3. Login Sequence Flow
   - 8.4. Order Activity Flow
9. [Quy Tắc Nghiệp Vụ & Giao Diện Ngoài (Business Rules & External Interfaces)](#9-quy-tac-nghiep-vu-giao-dien-ngoai-business-rules--external-interfaces)
10. [Phụ Lục (Appendix)](#10-phu-luc-appendix)

---

## 1. MỞ ĐẦU (INTRODUCTION)

### 1.1. Mục đích tài liệu (Purpose)
Tài liệu Đặc tả Yêu cầu Phần mềm (SRS) này nhằm mô tả chi tiết các yêu cầu chức năng, phi chức năng, kiến trúc dữ liệu và API cho hệ thống thương mại điện tử **Smart E-Shop** của **TechNova**. Đối tượng sử dụng tài liệu này bao gồm khách hàng (Ban giám đốc TechNova), kiến trúc sư giải pháp (Solution Architect), đội ngũ phát triển phần mềm (Software Engineers), kỹ sư kiểm thử (QA/QC) và đội ngũ vận hành hệ thống (DevOps).

### 1.2. Phạm vi dự án (Scope)
Hệ thống **Smart E-Shop** là một giải pháp web thương mại điện tử hoàn chỉnh thay thế quy trình quản lý thủ công (bằng sổ sách và Excel) hiện tại của TechNova. Hệ thống bao gồm hai phân hệ chính:
- **Phân hệ Khách hàng (Storefront Website):** Cho phép người dùng đăng ký, đăng nhập, tìm kiếm, xem chi tiết điện thoại, laptop, quản lý giỏ hàng, đặt hàng và thanh toán trực tuyến hoặc COD.
- **Phân hệ Quản trị (Admin Portal):** Phân quyền chi tiết cho nhân viên kho (CRUD sản phẩm, cập nhật tồn kho) và cấp quản lý (xem báo cáo doanh thu, cấp quyền nhân viên). Hệ thống không cho phép khách hàng thông thường truy cập trang quản trị.

### 1.3. Định nghĩa và Thuật ngữ (Definitions & Acronyms)
| Thuật ngữ / Viết tắt | Định nghĩa |
| :--- | :--- |
| **SRS** | Software Requirements Specification (Đặc tả yêu cầu phần mềm) |
| **TechNova** | Đơn vị chủ quản hệ thống Smart E-Shop |
| **CRUD** | Create, Read, Update, Delete (Tạo, Đọc, Sửa, Xóa) |
| **RBAC** | Role-Based Access Control (Kiểm soát truy cập dựa trên vai trò) |
| **JWT** | JSON Web Token (Phương thức xác thực phi trạng thái) |
| **COD** | Cash on Delivery (Thanh toán khi nhận hàng) |
| **IPN** | Instant Payment Notification (Thông báo thanh toán tức thời từ cổng thanh toán) |
| **NFR** | Non-Functional Requirement (Yêu cầu phi chức năng) |
| **Bcrypt** | Hàm băm mật khẩu mã hóa một chiều an toàn |

### 1.4. Tài liệu tham chiếu (References)
- Tiêu chuẩn IEEE Std 830-1998 cho việc soạn thảo Đặc tả Yêu cầu Phần mềm.
- Tài liệu yêu cầu thô (Raw Requirements) cung cấp bởi TechNova.
- Nghị định 52/2013/NĐ-CP của Chính phủ Việt Nam về Thương mại điện tử.

---

## 2. MÔ TẢ TỔNG QUAN (OVERALL DESCRIPTION)

### 2.1. Bối cảnh sản phẩm (Product Perspective)
Smart E-Shop là một hệ thống web độc lập hoạt động theo mô hình Client-Server. Hệ thống giao tiếp qua giao thức HTTPS bảo mật. Phía Frontend được xây dựng dưới dạng Single Page Application (SPA) nhằm mang lại trải nghiệm mượt mà, và Backend được phát triển dưới dạng RESTful API hiệu năng cao kết hợp cơ sở dữ liệu quan hệ (PostgreSQL) và bộ nhớ đệm (Redis).

### 2.2. Các mục tiêu kinh doanh (Business Goals)
- **Số hóa quy trình:** Chuyển đổi 100% việc quản lý sản phẩm, đơn hàng từ Excel/sổ sách sang hệ thống tự động.
- **Tăng doanh số:** Tiếp cận khách hàng trực tuyến, cung cấp kênh mua sắm 24/7 tiện lợi.
- **Tối ưu hóa kho hàng:** Giúp nhân viên kho theo dõi tồn kho thời gian thực, giảm thiểu sai sót mất mát dữ liệu.
- **Hỗ trợ ra quyết định:** Cung cấp cho cấp quản lý số liệu doanh thu chính xác, trực quan theo thời gian thực để đưa ra các kế hoạch kinh doanh phù hợp.

### 2.3. Các bên liên quan (Stakeholders)
- **TechNova Management (Ban giám đốc):** Nhà đầu tư dự án, cần hệ thống hoạt động ổn định, sinh lời và báo cáo rõ ràng.
- **End-users (Khách hàng):** Cần trải nghiệm mua sắm nhanh chóng, giao diện đẹp mắt, tìm kiếm dễ dàng và thanh toán bảo mật.
- **Store Staff (Nhân viên kho):** Cần một công cụ CRUD sản phẩm nhanh chóng, giao diện dễ thao tác.
- **Store Manager (Quản lý cửa hàng):** Cần theo dõi sát sao doanh thu và kiểm soát quyền hạn nhân sự.
- **Development & Operations Team (Đội ngũ kỹ thuật):** Cần mã nguồn dễ bảo trì, hạ tầng dễ mở rộng.

### 2.4. Các tác nhân hệ thống (Actors)
- **Visitor (Khách vãng lai):** Người dùng chưa đăng nhập, chỉ có thể xem danh sách và chi tiết sản phẩm.
- **Customer (Khách hàng):** Người dùng đã đăng ký và đăng nhập, có thể quản lý giỏ hàng, đặt hàng, thanh toán và xem lịch sử đơn hàng.
- **Warehouse Staff (Nhân viên kho):** Nhân viên có tài khoản được cấp quyền truy cập Admin để CRUD sản phẩm và quản lý kho hàng.
- **Manager (Quản lý):** Người có quyền xem báo cáo doanh thu tổng quan và phân quyền cho nhân viên (cấp quyền Warehouse Staff hoặc Manager).
- **System Admin (Quản trị viên hệ thống):** Thực hiện bảo trì, xem logs hệ thống (vai trò kỹ thuật).
- **Payment Gateway (Cổng thanh toán điện tử):** Hệ thống bên thứ ba hỗ trợ thanh toán trực tuyến.

### 2.5. Các chức năng chính (Product Functions)
1. Đăng ký tài khoản, đăng nhập xác thực bằng JWT, phân quyền theo vai trò (RBAC).
2. Tìm kiếm, lọc và phân loại sản phẩm (laptop, điện thoại) với các thuộc tính động.
3. Quản lý giỏ hàng (thêm, sửa số lượng, xóa sản phẩm).
4. Quy trình checkout: nhập thông tin giao hàng, chọn thanh toán COD hoặc cổng thanh toán.
5. Trang Admin quản lý sản phẩm dành riêng cho nhân viên kho.
6. Trang Admin quản lý nhân sự, phân quyền và Dashboard doanh thu dành riêng cho Manager.
7. Cơ chế bảo mật chặn tuyệt đối khách hàng thường truy cập các link admin.

### 2.6. Nhóm người dùng đặc trưng (User Classes)
- **Khách hàng:** Trình độ công nghệ thông tin từ cơ bản trở lên. Sử dụng máy tính cá nhân hoặc thiết bị di động. Số lượng truy cập ước tính lên tới hàng chục nghìn người cùng lúc.
- **Nhân viên kho:** Trình độ tin học văn phòng cơ bản. Cần thao tác nhập liệu đơn giản, chính xác.
- **Quản lý:** Yêu cầu các biểu đồ trực quan, rõ ràng, thông tin doanh thu tổng hợp chính xác.

### 2.7. Môi trường vận hành (Operating Environment)
- **Client side:** Chạy tốt trên các trình duyệt web hiện đại (Google Chrome, Apple Safari, Mozilla Firefox, Microsoft Edge) trên cả thiết bị di động, tablet và desktop.
- **Server side:** Hỗ trợ chạy trên container (Docker/Kubernetes), triển khai trên nền tảng Cloud (AWS/GCP/Azure) hoặc máy chủ Linux (Ubuntu Server 20.04+).
- **Database:** PostgreSQL 15+ cho dữ liệu quan hệ ổn định; Redis 7+ làm Cache lưu trữ session và catalog sản phẩm.

### 2.8. Ràng buộc thiết kế và triển khai (Constraints)
- Phải tuân thủ các chuẩn bảo mật HTTPS và mã hóa dữ liệu nhạy cảm (mật khẩu).
- API được thiết kế theo chuẩn RESTful JSON.
- Không sử dụng các thư viện ngoài không rõ nguồn gốc hoặc thiếu tính bảo mật để tránh lỗ hổng bảo mật nghiêm trọng (như log4j hoặc XSS injection).
- Tiến độ phát triển yêu cầu hoàn thiện bản thiết kế hệ thống chi tiết trước khi lập trình.

### 2.9. Giả định và Phụ thuộc (Assumptions & Dependencies)
- **Giả định:** Khách hàng luôn cung cấp đầy đủ thông tin giao hàng hợp lệ. Cổng thanh toán tích hợp có môi trường Sandbox ổn định để kiểm thử.
- **Phụ thuộc:** Hệ thống phụ thuộc vào sự hoạt động ổn định của các dịch vụ bên thứ ba bao gồm: Cổng thanh toán (VNPAY/MoMo), dịch vụ gửi Email thông báo (SendGrid/Amazon SES).

---

## 3. YÊU CẦU CHỨC NĂNG (FUNCTIONAL REQUIREMENTS)

Dưới đây là bảng chi tiết các yêu cầu chức năng của hệ thống Smart E-Shop, được thiết kế kỹ lưỡng để không bỏ sót bất cứ nghiệp vụ nào được đề xuất:

### 3.1. Danh sách yêu cầu chức năng chi tiết

#### **FR-001: Đăng ký tài khoản Khách hàng**
* **Tên chức năng:** Đăng ký tài khoản.
* **Mô tả:** Cho phép khách vãng lai tạo tài khoản để có thể thực hiện mua hàng.
* **Priority (Độ ưu tiên):** High (Bắt buộc).
* **Pre-condition (Điều kiện tiên quyết):** Khách hàng chưa đăng nhập hệ thống.
* **Post-condition (Điều kiện sau thực hiện):** Một tài khoản khách hàng mới được lưu vào DB với trạng thái `ACTIVE`.
* **Acceptance Criteria (Tiêu chí nghiệm thu):**
  - Hệ thống yêu cầu nhập: Họ tên, Email (độc nhất), Số điện thoại, Mật khẩu, Địa chỉ mặc định.
  - Kiểm tra định dạng Email hợp lệ. Mật khẩu tối thiểu 8 ký tự, bao gồm chữ hoa, chữ thường và chữ số.
  - Mật khẩu phải được băm bằng thuật toán `Bcrypt` trước khi lưu vào DB.
  - Gửi email thông báo đăng ký thành công cho người dùng.

#### **FR-002: Đăng nhập và Xác thực**
* **Tên chức năng:** Đăng nhập hệ thống.
* **Mô tả:** Xác thực người dùng bằng Email và Mật khẩu, trả về JWT Access Token để gọi các API bảo mật.
* **Priority:** High.
* **Pre-condition:** Người dùng đã có tài khoản hoạt động trong hệ thống.
* **Post-condition:** Phiên đăng nhập được thiết lập, trả về JWT Token và quyền (Role) của người dùng.
* **Acceptance Criteria:**
  - So khớp mật khẩu đã nhập với mật khẩu băm trong cơ sở dữ liệu.
  - Nếu thành công, trả về JWT Token (thời hạn 1 giờ) và Refresh Token (thời hạn 7 ngày).
  - Khóa tài khoản tạm thời trong 15 phút nếu nhập sai mật khẩu quá 5 lần liên tiếp để chống Brute Force.
  - Phân luồng chuyển hướng người dùng dựa vào Role (Khách hàng về trang chủ, Nhân viên/Quản lý về trang quản trị).

#### **FR-003: Xem danh sách và Lọc sản phẩm**
* **Tên chức năng:** Tra cứu danh mục sản phẩm.
* **Mô tả:** Khách hàng hoặc khách vãng lai xem danh sách điện thoại và laptop với các bộ lọc thông minh.
* **Priority:** High.
* **Pre-condition:** Không có.
* **Post-condition:** Hiển thị danh sách sản phẩm khớp với bộ lọc của người dùng.
* **Acceptance Criteria:**
  - Tìm kiếm theo từ khóa tên sản phẩm (không phân biệt chữ hoa, chữ thường, hỗ trợ tìm kiếm không dấu tương đối).
  - Lọc theo: Danh mục (Laptop/Điện thoại), Thương hiệu (Apple, Samsung, Dell, Asus...), Khoảng giá (Từ - Đến).
  - Sắp xếp theo: Giá tăng dần, Giá giảm dần, Sản phẩm mới nhất.
  - Phân trang mặc định 20 sản phẩm/trang.
  - Tích hợp Redis cache cho kết quả tìm kiếm/lọc phổ biến để tăng tốc truy vấn.

#### **FR-004: Xem chi tiết sản phẩm**
* **Tên chức năng:** Xem chi tiết sản phẩm.
* **Mô tả:** Hiển thị đầy đủ thông số kỹ thuật, hình ảnh, giá bán và số lượng tồn kho của một sản phẩm.
* **Priority:** High.
* **Pre-condition:** Không có.
* **Post-condition:** Thông tin chi tiết sản phẩm được hiển thị đầy đủ trên giao diện.
* **Acceptance Criteria:**
  - Hiển thị đầy đủ các thông tin: Tên sản phẩm, Giá, Thương hiệu, Mô tả, Danh sách hình ảnh, Tồn kho.
  - Hiển thị thông số kỹ thuật động dưới dạng JSON (Ví dụ Laptop: CPU, RAM, SSD, VGA. Điện thoại: Kích thước màn hình, Camera, Dung lượng Pin).
  - Hiển thị trạng thái sản phẩm: "Còn hàng" (nếu tồn kho > 0) hoặc "Hết hàng" (nếu tồn kho = 0).

#### **FR-005: Quản lý giỏ hàng**
* **Tên chức năng:** Quản lý giỏ hàng.
* **Mô tả:** Cho phép khách hàng thêm sản phẩm vào giỏ hàng, cập nhật số lượng hoặc xóa sản phẩm khỏi giỏ hàng.
* **Priority:** High.
* **Pre-condition:** Không có (Cho phép khách vãng lai thêm vào giỏ hàng lưu ở LocalStorage, nhưng bắt buộc đăng nhập để đồng bộ lên Database khi thanh toán).
* **Post-condition:** Thông tin giỏ hàng được cập nhật.
* **Acceptance Criteria:**
  - Thêm sản phẩm vào giỏ hàng: Kiểm tra số lượng thêm không vượt quá tồn kho thực tế của sản phẩm.
  - Cập nhật số lượng: Cho phép tăng/giảm số lượng trực tiếp trong giỏ hàng.
  - Xóa sản phẩm: Xóa từng sản phẩm hoặc làm trống toàn bộ giỏ hàng.
  - Tính toán tổng tiền tự động thời gian thực (Giá gốc * Số lượng).

#### **FR-006: Đặt hàng và Thanh toán**
* **Tên chức năng:** Thanh toán và Tạo đơn hàng.
* **Mô tả:** Khách hàng chuyển giỏ hàng thành đơn hàng chính thức bằng cách nhập thông tin giao hàng và chọn phương thức thanh toán.
* **Priority:** High.
* **Pre-condition:** Khách hàng đã đăng nhập, giỏ hàng có ít nhất 1 sản phẩm.
* **Post-condition:** Đơn hàng được tạo thành công, số lượng tồn kho sản phẩm bị trừ tương ứng trong Database.
* **Acceptance Criteria:**
  - Nhập thông tin người nhận (Họ tên, SĐT, Địa chỉ giao hàng).
  - Chọn phương thức thanh toán: COD (Giao hàng thu tiền) hoặc Thanh toán trực tuyến (VNPAY/MoMo).
  - Khi nhấn "Đặt hàng", hệ thống phải tạo một Transaction Database để khóa hàng tồn kho (Row lock) tránh Over-selling.
  - Nếu chọn COD: Đơn hàng ở trạng thái `PROCESSING`, trạng thái thanh toán `PENDING`.
  - Nếu chọn Online: Trả về URL thanh toán của bên thứ ba để người dùng thao tác.

#### **FR-007: Xử lý thanh toán trực tuyến**
* **Tên chức năng:** Xử lý cổng thanh toán trực tuyến.
* **Mô tả:** Tiếp nhận kết quả thanh toán từ VNPAY/MoMo thông qua Webhook (IPN) và cập nhật trạng thái đơn hàng.
* **Priority:** High.
* **Pre-condition:** Đơn hàng trực tuyến đã được tạo và khách hàng đã hoàn thành thanh toán trên cổng thanh toán.
* **Post-condition:** Trạng thái đơn hàng và trạng thái thanh toán được cập nhật tương ứng.
* **Acceptance Criteria:**
  - Xử lý API Webhook (IPN) từ cổng thanh toán gửi sang.
  - Xác thực chữ ký số (Checksum) của cổng thanh toán để chống giả mạo.
  - Nếu giao dịch thành công: Cập nhật đơn hàng sang trạng thái `PROCESSING` và trạng thái thanh toán là `PAID`.
  - Nếu giao dịch thất bại/hủy: Cập nhật đơn hàng sang trạng thái `CANCELLED`, trạng thái thanh toán `FAILED`, đồng thời cộng trả lại số lượng tồn kho sản phẩm tương ứng.

#### **FR-008: CRUD Sản phẩm (Dành riêng cho Nhân viên kho)**
* **Tên chức năng:** Quản lý sản phẩm.
* **Mô tả:** Nhân viên kho có quyền thêm, sửa thông tin, xem danh sách và xóa (ẩn) sản phẩm trong hệ thống.
* **Priority:** High.
* **Pre-condition:** Nhân viên kho đã đăng nhập vào trang quản trị và có Role là `WAREHOUSE_STAFF`.
* **Post-condition:** Dữ liệu sản phẩm được cập nhật trong Database.
* **Acceptance Criteria:**
  - Thêm sản phẩm mới: Yêu cầu nhập đầy đủ thông tin, kiểm tra tính hợp lệ của ảnh tải lên (chỉ nhận định dạng png, jpg, jpeg, tối đa 5MB).
  - Sửa sản phẩm: Cập nhật các thông tin cơ bản hoặc thông số kỹ thuật JSON.
  - Xóa sản phẩm: Sử dụng cơ chế Soft Delete (cập nhật thuộc tính `status` = 'INACTIVE') để giữ toàn vẹn dữ liệu lịch sử đơn hàng.
  - Ngăn chặn hoàn toàn nhân viên kho truy cập vào trang Báo cáo doanh thu hoặc Phân quyền tài khoản.

#### **FR-009: Quản lý và Cập nhật tồn kho (Dành riêng cho Nhân viên kho)**
* **Tên chức năng:** Quản lý tồn kho.
* **Mô tả:** Cho phép nhân viên kho nhập thêm số lượng hàng hóa và kiểm kê tồn kho.
* **Priority:** High.
* **Pre-condition:** Nhân viên kho đã đăng nhập thành công.
* **Post-condition:** Số lượng tồn kho vật lý của sản phẩm thay đổi.
* **Acceptance Criteria:**
  - Ghi nhận lịch sử nhập kho (số lượng nhập, ngày nhập, người nhập).
  - Hiển thị danh sách cảnh báo tồn kho thấp (các sản phẩm có tồn kho dưới 5 cái) để nhân viên kịp thời bổ sung.

#### **FR-010: Xem báo cáo Doanh thu (Dành riêng cho Manager)**
* **Tên chức năng:** Báo cáo doanh thu.
* **Mô tả:** Cung cấp biểu đồ và bảng dữ liệu doanh thu bán hàng theo thời gian cho Quản lý.
* **Priority:** High.
* **Pre-condition:** Manager đã đăng nhập thành công vào Admin Portal và có Role là `MANAGER`.
* **Post-condition:** Hiển thị doanh số bán hàng, số đơn hàng và danh sách sản phẩm bán chạy.
* **Acceptance Criteria:**
  - Chọn lọc thời gian báo cáo: Hôm nay, Tuần này, Tháng này, hoặc khoảng ngày tùy chọn (Từ ngày - Đến ngày).
  - Hiển thị các chỉ số cốt lõi: Tổng doanh thu, Tổng số đơn hàng thành công, Tỷ lệ hủy đơn.
  - Hiển thị biểu đồ doanh thu theo ngày/tháng (sử dụng dữ liệu tổng hợp từ database kết hợp Redis cache để giảm tải).
  - Hỗ trợ xuất dữ liệu báo cáo ra file Excel (.xlsx).

#### **FR-011: Quản lý nhân viên và Phân quyền (Dành riêng cho Manager)**
* **Tên chức năng:** Quản lý nhân sự và Cấp quyền.
* **Mô tả:** Manager có quyền tạo tài khoản nhân viên mới và thay đổi quyền hạn của họ.
* **Priority:** High.
* **Pre-condition:** Manager đã đăng nhập thành công.
* **Post-condition:** Quyền hạn tài khoản nhân viên được cập nhật tức thời trong hệ thống.
* **Acceptance Criteria:**
  - Xem danh sách tài khoản nhân viên cửa hàng.
  - Tạo tài khoản nhân viên mới: Nhập Email, Họ tên, SĐT, mật khẩu khởi tạo và chọn Vai trò (`WAREHOUSE_STAFF` hoặc `MANAGER`).
  - Thay đổi vai trò hoặc trạng thái hoạt động (Khóa/Mở khóa) của nhân viên.
  - Ghi nhật ký kiểm toán (Audit Log) đối với hành động cấp quyền này.

#### **FR-012: Chặn quyền truy cập Admin đối với Khách hàng**
* **Tên chức năng:** Kiểm soát an ninh phân hệ Admin.
* **Mô tả:** Ngăn chặn tuyệt đối các tài khoản có vai trò `CUSTOMER` hoặc khách vãng lai truy cập các API hoặc giao diện quản trị.
* **Priority:** Critical (Bắt buộc tuyệt đối).
* **Pre-condition:** Có yêu cầu truy cập từ Client tới các đường dẫn dạng `/admin/*` hoặc API `/api/v1/admin/*`.
* **Post-condition:** Yêu cầu không hợp lệ bị từ chối ngay lập tức tại Gateway hoặc Middleware.
* **Acceptance Criteria:**
  - Viết Middleware xác thực ở tầng API. Nếu JWT không chứa Role là `MANAGER`, `WAREHOUSE_STAFF` hoặc `ADMIN`, hệ thống lập tức trả về mã lỗi `403 Forbidden` và không xử lý tiếp.
  - Ở phía SPA Frontend, chặn Route Guard không cho phép chuyển hướng sang trang quản trị.
  - Ẩn hoàn toàn các nút/menu dẫn đến trang quản trị đối với giao diện khách hàng.

#### **FR-013: Xem lịch sử đơn hàng (Khách hàng)**
* **Tên chức năng:** Theo dõi đơn hàng cá nhân.
* **Mô tả:** Khách hàng có thể kiểm tra danh sách đơn hàng đã mua và trạng thái vận chuyển hiện tại.
* **Priority:** Medium.
* **Pre-condition:** Khách hàng đã đăng nhập tài khoản.
* **Post-condition:** Danh sách đơn hàng được hiển thị.
* **Acceptance Criteria:**
  - Hiển thị danh sách đơn hàng từ mới nhất đến cũ nhất.
  - Hiển thị các trạng thái đơn hàng: Chờ thanh toán, Đang xử lý, Đang giao, Đã giao, Đã hủy.
  - Cho phép Khách hàng nhấn "Hủy đơn hàng" nếu đơn hàng ở trạng thái Chờ thanh toán (`PENDING`).

---

## 4. YÊU CẦU PHI CHỨC NĂNG (NON-FUNCTIONAL REQUIREMENTS)

Hệ thống Smart E-Shop phục vụ hàng chục nghìn người dùng truy cập đồng thời, yêu cầu kiến trúc phải đáp ứng nghiêm ngặt các tiêu chuẩn phi chức năng dưới đây:

### 4.1. Hiệu năng (Performance)
- **Thời gian phản hồi API (Latency):** 95% số yêu cầu API đọc thông tin sản phẩm và danh mục phải phản hồi dưới **200ms** (khi sử dụng caching). Các API ghi dữ liệu (tạo đơn hàng, CRUD sản phẩm) phải phản hồi dưới **500ms** trong điều kiện tải bình thường.
- **Tốc độ tải trang Frontend:** Chỉ số FCP (First Contentful Paint) trên trình duyệt phải nhỏ hơn **1.5 giây**.
- **Tối ưu hóa Database:** Mọi truy vấn tìm kiếm sản phẩm phải sử dụng cơ chế Index của PostgreSQL để tránh quét toàn bộ bảng (Table Scan).

### 4.2. Bảo mật (Security)
- **Mã hóa đường truyền:** Bắt buộc sử dụng giao thức **HTTPS (TLS 1.3)** cho toàn bộ website và API.
- **Bảo vệ mật khẩu:** Mật khẩu khách hàng và nhân viên phải được băm bằng thuật toán **Bcrypt** với cost factor = 12 trước khi lưu vào DB. Hệ thống tuyệt đối không lưu mật khẩu dạng plain text.
- **Xác thực và Phân quyền:** Sử dụng **JWT (JSON Web Token)** được ký bằng thuật toán bảo mật RS256 (khóa bất đối xứng). Token được lưu ở HttpOnly Cookie ở phía client để hạn chế tối đa nguy cơ bị tấn công XSS (Cross-Site Scripting).
- **Phòng chống tấn công:**
  - **SQL Injection:** Sử dụng ORM hoặc Prepared Statements cho mọi truy vấn SQL.
  - **XSS:** Thực hiện kiểm tra, làm sạch dữ liệu đầu vào (Input Sanitization) và mã hóa dữ liệu đầu ra (Output Encoding).
  - **CSRF:** Tích hợp CSRF tokens cho các request dạng state-changing (POST, PUT, DELETE).
  - **DDoS/Brute Force:** Sử dụng Rate Limiter hạn chế tối đa **100 request/phút** trên mỗi địa chỉ IP đối với các API công khai.

### 4.3. Khả năng mở rộng (Scalability)
- **Kiến trúc Microservices hoặc Modular Monolith:** Sẵn sàng tách biệt phân hệ Order, Catalog và Report thành các dịch vụ riêng biệt khi lượng truy cập tăng vượt ngưỡng dự kiến.
- **Tách biệt Đọc/Ghi Database:** Thiết kế cơ sở dữ liệu theo mô hình **Primary-Replica (Master-Slave)**. Các nghiệp vụ ghi dữ liệu (Đặt hàng, CRUD sản phẩm) chạy trên Master Node. Các nghiệp vụ đọc (Xem sản phẩm, Xem báo cáo doanh thu) chạy trên Replica Nodes.
- **Caching Layer:** Sử dụng **Redis Cluster** để lưu cache danh mục sản phẩm, cấu hình hệ thống và các phiên đăng nhập nhằm giảm tải trực tiếp cho cơ sở dữ liệu.

### 4.4. Tính sẵn sàng (Availability)
- **Mục tiêu Uptime:** Đạt tối thiểu **99.9%** hoạt động liên tục (tối đa thời gian chết không quá 8.76 giờ/năm).
- **Thiết kế phân tán:** Hệ thống được container hóa và chạy trên Kubernetes (K8s) với cơ chế tự động khởi động lại (Self-healing) và tự động cân bằng tải (Load Balancer - Nginx/AWS ALB) phân phối request tới nhiều pod backend.

### 4.5. Độ tin cậy (Reliability)
- **Tính toàn vẹn dữ liệu (ACID):** Đảm bảo cơ chế Transaction trong Database khi thực hiện đặt hàng. Nếu có bất kỳ lỗi nào xảy ra trong quá trình trừ tồn kho hoặc tạo hóa đơn, toàn bộ tiến trình phải được rollback hoàn toàn để tránh tình trạng đơn hàng ảo hoặc mất mát hàng tồn kho.
- **Cơ chế Retry:** Hệ thống gọi API bên thứ ba (Cổng thanh toán, Email) phải có cơ chế retry tự động tối đa 3 lần với khoảng cách thời gian lũy thừa (Exponential Backoff).

### 4.6. Khả năng bảo trì (Maintainability)
- **Kiến trúc rõ ràng:** Phát triển phần mềm theo mô hình Clean Architecture (hoặc Layered Architecture) phân tách rõ ràng các tầng: Controller, Service, Repository, Entity.
- **Kiểm thử tự động (Automation Testing):** Dự án phải đạt tỷ lệ bao phủ mã nguồn (Unit Test Coverage) tối thiểu **75%** cho các lớp dịch vụ nghiệp vụ cốt lõi (Đặt hàng, Xác thực).
- **Tài liệu hóa API:** Sử dụng công cụ **Swagger / OpenAPI 3.0** để tự động cập nhật tài liệu API phục vụ tích hợp.

### 4.7. Nhật ký hệ thống (Logging)
- **Định dạng Log:** Ghi log tập trung dưới dạng JSON cấu trúc (Structured Logging) để dễ dàng phân tích bằng hệ thống ELK Stack hoặc Loki.
- **Nội dung Log:** Mỗi dòng log phải chứa: Timestamp, Log Level (INFO, WARN, ERROR), Trace ID (dùng để truy vết request qua các tầng), IP Address, API Route, và Message.
- **Quy tắc an toàn thông tin:** Tuyệt đối không ghi log các thông tin nhạy cảm của người dùng như: Mật khẩu, Số thẻ tín dụng, Token xác thực.

### 4.8. Giám sát hệ thống (Monitoring)
- **Công cụ:** Tích hợp **Prometheus** để thu thập metrics hệ thống và **Grafana** để trực quan hóa hiệu năng phần cứng (CPU, RAM, Disk I/O, Network traffic), số lượng request/giây (RPS), và tỷ lệ lỗi HTTP 5xx.
- **Cảnh báo (Alerting):** Thiết lập cảnh báo tự động qua Telegram/Slack/Email khi tỷ lệ lỗi HTTP 5xx vượt quá 1% trong vòng 5 phút hoặc CPU server vượt quá 85% liên tục trong 10 phút.

### 4.9. Kiểm toán hệ thống (Audit)
- **Mục đích:** Ghi nhận mọi thay đổi dữ liệu mang tính quản trị để phục vụ công tác thanh tra khi xảy ra tranh chấp hoặc lỗi hệ thống.
- **Đối tượng:** Bắt buộc ghi nhận vào bảng `audit_logs` đối với các hành động:
  - Manager thay đổi quyền hạn nhân viên.
  - Nhân viên kho thêm/sửa/xóa sản phẩm hoặc điều chỉnh tồn kho vật lý.
  - Hệ thống hủy đơn hàng do lỗi thanh toán.
- **Nội dung:** Ghi rõ: Mã người thực hiện, Thời điểm, Loại hành động, Dữ liệu cũ (JSON), Dữ liệu mới (JSON).

### 4.10. Sao lưu và Khôi phục (Backup & Disaster Recovery)
- **Sao lưu tự động:** Thực hiện sao lưu tự động cơ sở dữ liệu hàng ngày (Daily Auto Backup) vào lúc 02:00 sáng. Bản sao lưu được nén, mã hóa và đẩy lên dịch vụ lưu trữ đám mây độc lập (ví dụ AWS S3 với chính sách khóa phiên bản).
- **Thời gian lưu trữ:** Giữ các bản sao lưu hàng ngày trong vòng **30 ngày**, bản sao lưu tháng trong vòng **1 năm**.
- **Kịch bản khôi phục:** Thời gian khôi phục dữ liệu (RTO - Recovery Time Objective) dưới 2 giờ và mức độ mất mát dữ liệu tối đa chấp nhận được (RPO - Recovery Point Objective) là 24 giờ.

### 4.11. Tính tương thích (Compatibility)
- **Đa trình duyệt:** Tương thích hoàn toàn với Chrome (v90+), Safari (v14+), Firefox (v88+), Edge (v90+).
- **Responsive Web Design (RWD):** Giao diện store-front hiển thị tối ưu trên 3 kích thước màn hình tiêu chuẩn: Desktop (>= 1200px), Tablet (>= 768px), Mobile (>= 375px).

---

## 5. ĐẶC TẢ KỊCH BẢN SỬ DỤNG (USE CASES)

### 5.1. UC-01: Đăng ký & Đăng nhập tài khoản
* **Name:** Đăng ký & Đăng nhập tài khoản.
* **Actor:** Khách vãng lai, Khách hàng, Nhân viên kho, Manager.
* **Description:** Người dùng truy cập hệ thống thực hiện đăng ký tài khoản khách hàng hoặc đăng nhập bằng tài khoản đã được cấp để sử dụng các chức năng theo phân quyền.
* **Trigger:** Người dùng click vào nút "Đăng nhập" hoặc "Đăng ký" trên thanh điều hướng.
* **Main Flow (Luồng chính - Đăng nhập):**
  1. Người dùng nhập Email và Mật khẩu vào form Đăng nhập.
  2. Người dùng nhấn nút "Đăng nhập".
  3. Hệ thống kiểm tra định dạng email và gửi yêu cầu xác thực về Server.
  4. Server xác thực thông tin, tính toán mã băm mật khẩu và kiểm tra trạng thái hoạt động của tài khoản.
  5. Server tạo mã JWT Access Token và Refresh Token, lưu Refresh Token vào Database/Redis và trả về Client.
  6. Client lưu JWT vào bộ nhớ bảo mật và chuyển hướng người dùng đến giao diện tương ứng (Trang chủ đối với Khách hàng, Trang quản trị đối với Nhân viên kho/Manager).
* **Alternative Flow (Luồng thay thế - Đăng ký):**
  - Tại bước 1, người dùng chọn "Đăng ký tài khoản".
  - Người dùng điền đầy đủ thông tin: Họ tên, Email, Số điện thoại, Mật khẩu, Địa chỉ.
  - Hệ thống kiểm tra tính hợp lệ và tính duy nhất của Email.
  - Hệ thống tạo tài khoản mới với vai trò mặc định là `CUSTOMER`, trạng thái `ACTIVE` và thông báo đăng ký thành công, yêu cầu người dùng đăng nhập.
* **Exception (Ngoại lệ):**
  - **Sai thông tin đăng nhập:** Hệ thống thông báo lỗi "Email hoặc mật khẩu không chính xác", cho phép nhập lại.
  - **Tài khoản bị khóa:** Hệ thống hiển thị thông báo "Tài khoản của bạn tạm thời bị khóa. Vui lòng liên hệ bộ phận hỗ trợ".
  - **Email đăng ký đã tồn tại:** Hệ thống thông báo "Email này đã được đăng ký sử dụng trong hệ thống", yêu cầu nhập email khác.

### 5.2. UC-02: Xem sản phẩm, Quản lý giỏ hàng & Đặt hàng
* **Name:** Mua sắm và Đặt hàng trực tuyến.
* **Actor:** Khách hàng, Cổng thanh toán (External System).
* **Description:** Khách hàng tìm kiếm sản phẩm điện tử, thêm vào giỏ hàng và thực hiện thanh toán trực tuyến hoặc COD để mua hàng.
* **Trigger:** Khách hàng truy cập trang chủ Smart E-Shop.
* **Main Flow (Thanh toán COD):**
  1. Khách hàng xem danh sách sản phẩm, lọc theo khoảng giá hoặc loại laptop/điện thoại.
  2. Khách hàng click vào sản phẩm để xem chi tiết và nhấn "Thêm vào giỏ hàng".
  3. Khách hàng nhấn biểu tượng giỏ hàng, xem lại danh sách sản phẩm và nhấn "Tiến hành thanh toán".
  4. Hệ thống yêu cầu kiểm tra trạng thái đăng nhập. (Nếu chưa đăng nhập, chuyển sang luồng đăng nhập/đăng ký).
  5. Khách hàng nhập Địa chỉ giao hàng và Số điện thoại nhận hàng.
  6. Khách hàng chọn phương thức thanh toán là "COD (Thanh toán khi nhận hàng)" và xác nhận đặt hàng.
  7. Hệ thống mở Transaction DB: Khóa dòng tồn kho sản phẩm, kiểm tra số lượng đủ đáp ứng, trừ tồn kho vật lý của sản phẩm và tạo bản ghi Đơn hàng với trạng thái `PENDING` (chờ xử lý), thanh toán `PENDING`.
  8. Hệ thống xóa sạch giỏ hàng hiện tại của khách hàng.
  9. Hệ thống hiển thị trang thông báo đặt hàng thành công kèm theo mã đơn hàng và gửi Email xác nhận đơn hàng cho khách hàng.
* **Alternative Flow (Thanh toán trực tuyến qua cổng thanh toán):**
  - Tại bước 6, khách hàng chọn phương thức thanh toán là "Thanh toán trực tuyến qua VNPAY/MoMo".
  - Hệ thống tạo hóa đơn giao dịch tạm thời, sinh liên kết (URL) dẫn sang trang thanh toán của cổng thanh toán và chuyển hướng trình duyệt của khách hàng.
  - Khách hàng thực hiện quét mã QR hoặc nhập thẻ ngân hàng để hoàn thành giao dịch trên trang của cổng thanh toán.
  - Cổng thanh toán gọi API Webhook (IPN) của hệ thống Smart E-Shop để thông báo kết quả.
  - Hệ thống Smart E-Shop xác thực chữ ký số, cập nhật trạng thái thanh toán của đơn hàng thành `PAID` và chuyển trạng thái đơn sang `PROCESSING`, đồng thời trừ tồn kho vật lý.
  - Khách hàng được chuyển hướng quay lại trang Smart E-Shop hiển thị thông báo giao dịch thành công.
* **Exception:**
  - **Sản phẩm hết hàng đột ngột:** Tại bước 7, nếu số lượng tồn kho thực tế không đủ đáp ứng do có người khác mua trước, hệ thống rollback transaction, hiển thị thông báo lỗi "Sản phẩm [Tên] đã hết hàng hoặc không đủ số lượng trong kho. Vui lòng cập nhật lại giỏ hàng".
  - **Thanh toán trực tuyến thất bại:** Khách hàng hủy giao dịch hoặc thẻ không đủ số dư. Cổng thanh toán báo lỗi về Webhook. Hệ thống cập nhật trạng thái đơn hàng thành `CANCELLED`, trạng thái thanh toán là `FAILED` và hiển thị trang thông báo thanh toán thất bại kèm theo hướng dẫn thực hiện lại hoặc chuyển sang COD.

### 5.3. UC-03: CRUD Sản phẩm (Nhân viên kho)
* **Name:** Quản lý danh mục sản phẩm và tồn kho.
* **Actor:** Nhân viên kho.
* **Description:** Nhân viên kho cập nhật thông tin sản phẩm mới hoặc sửa đổi giá bán, số lượng tồn kho của các sản phẩm hiện tại.
* **Trigger:** Nhân viên kho truy cập vào phân hệ Admin Dashboard và click chọn quản lý sản phẩm.
* **Main Flow:**
  1. Nhân viên kho xem danh sách sản phẩm hiện có trong hệ thống kèm thông số tồn kho.
  2. Nhân viên kho chọn "Thêm sản phẩm mới".
  3. Nhân viên kho điền thông tin: Tên sản phẩm, Thương hiệu, Danh mục (Laptop/Điện thoại), Giá bán, Số lượng nhập kho ban đầu, tải lên hình ảnh sản phẩm và điền thông số kỹ thuật dạng JSON.
  4. Hệ thống kiểm tra tính hợp lệ của dữ liệu (Giá bán >= 0, tồn kho >= 0, định dạng ảnh hợp lệ).
  5. Hệ thống lưu sản phẩm mới vào Database, đồng thời xóa cache danh sách sản phẩm cũ trên Redis để người dùng cập nhật thông tin mới nhất.
  6. Hệ thống hiển thị thông báo "Thêm sản phẩm thành công".
* **Alternative Flow (Sửa sản phẩm):**
  - Tại bước 1, nhân viên kho click chọn "Sửa" sản phẩm cụ thể.
  - Chỉnh sửa các thông số cần thiết (ví dụ: cập nhật lại số lượng tồn kho vật lý sau khi kiểm kho hoặc đổi giá bán).
  - Hệ thống lưu các thay đổi và cập nhật lại cache Redis.
* **Alternative Flow (Xóa sản phẩm):**
  - Nhân viên kho chọn sản phẩm và click "Xóa".
  - Hệ thống thực hiện Soft Delete (Đặt thuộc tính `status` = 'INACTIVE' của sản phẩm) để không ảnh hưởng đến các đơn hàng cũ đã mua sản phẩm này trong lịch sử.
* **Exception:**
  - **Thiếu thông tin bắt buộc:** Hệ thống tô đỏ các trường thiếu và hiển thị cảnh báo "Vui lòng nhập đầy đủ thông tin bắt buộc".

### 5.4. UC-04: Xem Báo cáo Doanh thu (Manager)
* **Name:** Xem báo cáo doanh thu bán hàng.
* **Actor:** Manager.
* **Description:** Quản lý xem thống kê doanh thu tổng quan của cửa hàng trực quan theo thời gian thực để phục vụ phân tích kinh doanh.
* **Trigger:** Manager đăng nhập vào Admin Portal và chọn mục "Báo cáo doanh thu".
* **Main Flow:**
  1. Manager chọn khoảng thời gian cần xem báo cáo (ví dụ: từ ngày 01/07/2026 đến ngày 06/07/2026).
  2. Hệ thống tiếp nhận yêu cầu, truy vấn dữ liệu từ DB (hoặc Cache tổng hợp nếu khoảng thời gian lớn) để tính toán: tổng doanh thu, số đơn thành công, số đơn bị hủy.
  3. Hệ thống trả về dữ liệu và vẽ biểu đồ đường (Line Chart) biểu thị sự biến động doanh thu theo từng ngày trong khoảng thời gian đã chọn, kèm danh sách top 5 sản phẩm bán chạy nhất.
  4. Manager xem báo cáo trên giao diện.
* **Alternative Flow (Xuất báo cáo Excel):**
  - Manager nhấn vào nút "Xuất báo cáo Excel".
  - Hệ thống tạo file định dạng `.xlsx` chứa dữ liệu chi tiết của các đơn hàng và sản phẩm đã bán trong khoảng thời gian đã chọn và gửi liên kết tải về cho trình duyệt của Manager.
* **Exception:**
  - **Không có dữ liệu:** Nếu khoảng thời gian chọn không phát sinh đơn hàng nào, hệ thống hiển thị biểu đồ rỗng và thông báo "Không có dữ liệu giao dịch trong thời gian đã chọn".

### 5.5. UC-05: Quản lý & Phân quyền nhân viên (Manager)
* **Name:** Quản lý nhân viên và Cấp quyền.
* **Actor:** Manager.
* **Description:** Manager cấp tài khoản mới hoặc sửa đổi phân quyền hoạt động của nhân viên khác.
* **Trigger:** Manager truy cập mục "Quản lý nhân viên" trong Admin Portal.
* **Main Flow:**
  1. Manager xem danh sách toàn bộ nhân viên hệ thống kèm theo Vai trò hiện tại.
  2. Manager chọn tài khoản của một nhân viên cụ thể và nhấn "Chỉnh sửa quyền".
  3. Manager chọn thay đổi vai trò (ví dụ từ `WAREHOUSE_STAFF` lên `MANAGER`) hoặc khóa tài khoản nhân viên (đổi trạng thái sang `INACTIVE`).
  4. Manager nhấn "Lưu thay đổi".
  5. Hệ thống cập nhật quyền hạn mới vào Database, ghi nhận nhật ký hành động (Audit Log) bao gồm: Ai thực hiện, Thay đổi tài khoản nào, Từ quyền gì sang quyền gì.
  6. Hệ thống gửi email thông báo thay đổi quyền hạn cho nhân viên được điều chỉnh.
  7. Lần tiếp theo nhân viên đó gọi API, JWT cũ bị thu hồi hoặc kiểm tra lại quyền trong DB và áp dụng quyền hạn mới ngay lập tức.
* **Exception:**
  - **Tự khóa chính mình:** Hệ thống chặn không cho phép Manager tự đổi trạng thái của chính tài khoản đang đăng nhập và hiển thị thông báo lỗi "Bạn không thể tự khóa hoặc hạ quyền của chính mình".

---

## 6. THIẾT KẾ CƠ SỞ DỮ LIỆU (DATABASE DESIGN)

Hệ thống sử dụng cơ sở dữ liệu quan hệ PostgreSQL nhằm đảm bảo tính toàn vẹn dữ liệu (ACID) của các giao dịch mua hàng. Dưới đây là mô tả chi tiết cấu trúc các bảng:

### 6.1. Thực thể và Mối quan hệ (Entities)
- `users`: Lưu trữ thông tin tài khoản của khách hàng, nhân viên kho, quản lý.
- `categories`: Danh mục sản phẩm (ví dụ: Điện thoại, Laptop).
- `products`: Thông tin sản phẩm điện tử, bao gồm cấu hình kỹ thuật động lưu dưới dạng JSONB.
- `orders`: Thông tin chung của đơn đặt hàng.
- `order_items`: Chi tiết các sản phẩm trong mỗi đơn hàng.
- `payment_transactions`: Lịch sử giao dịch thanh toán trực tuyến qua cổng thanh toán.
- `audit_logs`: Nhật ký kiểm toán ghi lại các hoạt động nhạy cảm của nhân viên/quản lý.

### 6.2. Thiết kế bảng chi tiết (Table Schemas)

#### **Bảng 1: users (Người dùng)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính tự tăng |
| `email` | VARCHAR(150) | UNIQUE, NOT NULL | Địa chỉ email đăng nhập |
| `password_hash` | VARCHAR(255) | NOT NULL | Mật khẩu băm bằng Bcrypt |
| `name` | VARCHAR(100) | NOT NULL | Họ và tên người dùng |
| `phone` | VARCHAR(20) | NOT NULL | Số điện thoại liên hệ |
| `address` | TEXT | NOT NULL | Địa chỉ giao nhận hàng mặc định |
| `role` | VARCHAR(20) | CHECK (role IN ('CUSTOMER', 'WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')) | Vai trò phân quyền trong hệ thống |
| `status` | VARCHAR(20) | DEFAULT 'ACTIVE' | Trạng thái hoạt động ('ACTIVE', 'INACTIVE') |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo tài khoản |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật tài khoản |

#### **Bảng 2: categories (Danh mục sản phẩm)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính tự tăng |
| `name` | VARCHAR(100) | NOT NULL | Tên danh mục (ví dụ: Điện thoại, Laptop) |
| `slug` | VARCHAR(120) | UNIQUE, NOT NULL | Chuỗi định danh URL thân thiện |
| `description` | TEXT | | Mô tả chi tiết danh mục |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật |

#### **Bảng 3: products (Sản phẩm)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính |
| `category_id` | INT | FOREIGN KEY REFERENCES `categories(id)` | Liên kết danh mục sản phẩm |
| `name` | VARCHAR(255) | NOT NULL | Tên sản phẩm điện thoại/laptop |
| `slug` | VARCHAR(255) | UNIQUE, NOT NULL | Đường dẫn thân thiện URL |
| `brand` | VARCHAR(50) | NOT NULL | Thương hiệu sản phẩm (Apple, Asus, Dell...) |
| `price` | DECIMAL(15,2) | CHECK (price >= 0) | Giá bán sản phẩm |
| `stock_quantity`| INT | CHECK (stock_quantity >= 0) | Số lượng tồn kho vật lý hiện tại |
| `attributes` | JSONB | | Chứa cấu hình động (RAM, CPU, pin, màn hình...) |
| `description` | TEXT | | Bài viết mô tả sản phẩm |
| `image_url` | VARCHAR(500) | | URL ảnh đại diện sản phẩm |
| `status` | VARCHAR(20) | DEFAULT 'ACTIVE' | Trạng thái sản phẩm ('ACTIVE', 'INACTIVE') |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm tạo |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm cập nhật |

#### **Bảng 4: orders (Đơn hàng)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính đơn hàng |
| `user_id` | INT | FOREIGN KEY REFERENCES `users(id)` | Khách hàng thực hiện đặt đơn |
| `status` | VARCHAR(20) | CHECK (status IN ('PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')) | Trạng thái đơn hàng |
| `total_amount` | DECIMAL(15,2) | CHECK (total_amount >= 0) | Tổng số tiền thanh toán của đơn |
| `payment_method`| VARCHAR(20) | CHECK (payment_method IN ('COD', 'ONLINE_GATEWAY')) | Hình thức thanh toán |
| `payment_status`| VARCHAR(20) | CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED')) | Trạng thái thanh toán |
| `shipping_address`| TEXT | NOT NULL | Địa chỉ nhận hàng thực tế |
| `shipping_phone`| VARCHAR(20) | NOT NULL | Số điện thoại nhận hàng thực tế |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Ngày đặt hàng |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Ngày cập nhật trạng thái đơn |

#### **Bảng 5: order_items (Chi tiết đơn hàng)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính |
| `order_id` | INT | FOREIGN KEY REFERENCES `orders(id)` ON DELETE CASCADE | Thuộc đơn hàng nào |
| `product_id` | INT | FOREIGN KEY REFERENCES `products(id)` | Sản phẩm được chọn mua |
| `quantity` | INT | CHECK (quantity > 0) | Số lượng mua |
| `unit_price` | DECIMAL(15,2) | CHECK (unit_price >= 0) | Giá tại thời điểm mua |
| `subtotal` | DECIMAL(15,2) | CHECK (subtotal >= 0) | Thành tiền (quantity * unit_price) |

#### **Bảng 6: payment_transactions (Giao dịch thanh toán)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | SERIAL (INT) | PRIMARY KEY | Khóa chính |
| `order_id` | INT | FOREIGN KEY REFERENCES `orders(id)` | Liên kết đơn hàng |
| `transaction_reference` | VARCHAR(100) | UNIQUE, NOT NULL | Mã giao dịch từ MoMo/VNPAY |
| `amount` | DECIMAL(15,2) | NOT NULL | Số tiền giao dịch thanh toán thực tế |
| `status` | VARCHAR(20) | NOT NULL | Trạng thái giao dịch ('SUCCESS', 'FAILED') |
| `gateway_response` | JSONB | | Phản hồi đầy đủ từ API cổng thanh toán |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm giao dịch |

#### **Bảng 7: audit_logs (Nhật ký kiểm toán)**
| Column Name | Data Type | Key / Constraint | Description |
| :--- | :--- | :--- | :--- |
| `id` | BIGSERIAL | PRIMARY KEY | Khóa chính |
| `user_id` | INT | FOREIGN KEY REFERENCES `users(id)` | Nhân viên/Manager thực hiện hành động |
| `action` | VARCHAR(100) | NOT NULL | Hành động (ví dụ: 'UPDATE_STOCK', 'GRANT_PERMISSION') |
| `target_table` | VARCHAR(50) | NOT NULL | Bảng chịu tác động |
| `target_id` | INT | NOT NULL | Khóa chính của dòng chịu tác động |
| `old_value` | JSONB | | Giá trị dữ liệu cũ trước khi thay đổi |
| `new_value` | JSONB | | Giá trị dữ liệu mới sau khi thay đổi |
| `ip_address` | VARCHAR(45) | | Địa chỉ IP của Client thực hiện |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Thời điểm thực hiện |

### 6.3. Ràng buộc & Tối ưu hóa (Constraints & Database Indexes)

Để đảm bảo hệ thống phản hồi API cực nhanh và chịu tải lớn cho hàng chục nghìn lượt truy cập, cấu trúc DB bắt buộc phải thiết lập các Index sau:

1. **`idx_products_slug` (B-Tree):** Tăng tốc API xem chi tiết sản phẩm qua đường dẫn URL (`slug`).
2. **`idx_products_search` (GIN/GiST):** Tạo chỉ mục cho cột `name` và `brand` để hỗ trợ tìm kiếm sản phẩm nhanh chóng.
3. **`idx_products_category_price` (Composite Index):** Tối ưu hóa truy vấn lọc sản phẩm theo danh mục kết hợp khoảng giá và sắp xếp.
4. **`idx_orders_user_id` (B-Tree):** Tăng tốc độ lấy lịch sử mua hàng của một Khách hàng cụ thể.
5. **`idx_order_items_order_id` (B-Tree):** Tăng tốc lấy danh sách chi tiết sản phẩm của một đơn hàng cụ thể.

---

## 7. ĐỀ XUẤT RESTFUL API (API SUGGESTIONS)

Hệ thống Smart E-Shop giao tiếp giữa Frontend và Backend thông qua bộ RESTful API chuẩn hóa dưới đây. Tất cả các dữ liệu truyền nhận đều ở định dạng JSON.

### 7.1. API Authentication & Authorization

#### **POST /api/v1/auth/register**
* **Mô tả:** Đăng ký tài khoản Khách hàng mới.
* **Request Body:**
```json
{
  "name": "Nguyen Van A",
  "email": "customer@gmail.com",
  "phone": "0987654321",
  "password": "SecurePassword123",
  "address": "123 Đường Lê Lợi, Quận 1, TP. HCM"
}
```
* **Response Body (201 Created):**
```json
{
  "success": true,
  "message": "Đăng ký tài khoản thành công",
  "data": {
    "userId": 45,
    "email": "customer@gmail.com",
    "role": "CUSTOMER"
  }
}
```
* **Status Code:** `201 Created`, `400 Bad Request` (Email đã tồn tại hoặc dữ liệu nhập không hợp lệ).

#### **POST /api/v1/auth/login**
* **Mô tả:** Đăng nhập hệ thống, lấy Token xác thực.
* **Request Body:**
```json
{
  "email": "customer@gmail.com",
  "password": "SecurePassword123"
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "d8f6g7h8j9k0...",
  "user": {
    "id": 45,
    "name": "Nguyen Van A",
    "role": "CUSTOMER"
  }
}
```
* **Status Code:** `200 OK`, `401 Unauthorized` (Sai email/mật khẩu), `403 Forbidden` (Tài khoản bị khóa).

---

### 7.2. API danh mục & Sản phẩm (Public & Staff)

#### **GET /api/v1/products**
* **Mô tả:** Xem danh sách sản phẩm có phân trang, tìm kiếm và lọc. (Public API)
* **Query Parameters:** `page=1`, `limit=20`, `search=iphone`, `category=dien-thoai`, `minPrice=10000000`, `maxPrice=30000000`, `sortBy=price_asc`.
* **Response Body (200 OK):**
```json
{
  "success": true,
  "meta": {
    "currentPage": 1,
    "totalPages": 5,
    "totalItems": 95
  },
  "data": [
    {
      "id": 101,
      "name": "iPhone 15 Pro Max 256GB",
      "slug": "iphone-15-pro-max-256gb",
      "brand": "Apple",
      "price": 29990000.00,
      "stockQuantity": 15,
      "imageUrl": "https://cdn.technova.com/iphone-15.jpg",
      "category": "Điện thoại"
    }
  ]
}
```

#### **POST /api/v1/admin/products**
* **Mô tả:** Thêm sản phẩm mới. (Chỉ dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "categoryId": 1,
  "name": "MacBook Pro M3 14 inch",
  "slug": "macbook-pro-m3-14-inch-2026",
  "brand": "Apple",
  "price": 39990000.00,
  "stockQuantity": 50,
  "imageUrl": "https://cdn.technova.com/macbook-pro.jpg",
  "attributes": {
    "cpu": "Apple M3 Pro",
    "ram": "18GB",
    "storage": "512GB SSD",
    "display": "14.2 inch Liquid Retina XDR"
  },
  "description": "Dòng Macbook chuyên nghiệp mới nhất của Apple..."
}
```
* **Response Body (201 Created):**
```json
{
  "success": true,
  "message": "Thêm sản phẩm thành công",
  "data": { "id": 102 }
}
```
* **Status Code:** `201 Created`, `401 Unauthorized` (Thiếu token), `403 Forbidden` (Khách hàng truy cập bị chặn), `400 Bad Request` (Trùng slug hoặc thiếu dữ liệu).

---

### 7.3. API Giỏ hàng & Đơn hàng (Customer)

#### **POST /api/v1/orders**
* **Mô tả:** Đặt mua hàng và thanh toán. (Chỉ dành cho `CUSTOMER` đã đăng nhập).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "shippingAddress": "456 Đường Trần Hưng Đạo, Quận 5, TP. HCM",
  "shippingPhone": "0909123456",
  "paymentMethod": "ONLINE_GATEWAY",
  "items": [
    {
      "productId": 101,
      "quantity": 1
    }
  ]
}
```
* **Response Body (201 Created - Thanh toán trực tuyến):**
```json
{
  "success": true,
  "message": "Đơn hàng đã được tạo thành công",
  "data": {
    "orderId": 12004,
    "totalAmount": 29990000.00,
    "paymentMethod": "ONLINE_GATEWAY",
    "paymentStatus": "PENDING",
    "paymentUrl": "https://sandbox.vnpay.vn/payment/gateway?orderId=12004&amount=29990000..."
  }
}
```
* **Status Code:** `201 Created`, `400 Bad Request` (Hết hàng hoặc không đủ tồn kho), `401 Unauthorized`.

---

### 7.4. API Báo cáo & Phân quyền (Manager)

#### **GET /api/v1/admin/reports/revenue**
* **Mô tả:** Xem số liệu báo cáo doanh thu theo thời gian. (Chỉ dành cho `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `startDate=2026-07-01&endDate=2026-07-06`
* **Response Body (200 OK):**
```json
{
  "success": true,
  "data": {
    "totalRevenue": 158400000.00,
    "totalOrders": 12,
    "cancelledOrders": 1,
    "chartData": [
      { "date": "2026-07-01", "revenue": 45000000 },
      { "date": "2026-07-02", "revenue": 29900000 },
      { "date": "2026-07-03", "revenue": 0 },
      { "date": "2026-07-04", "revenue": 53500000 },
      { "date": "2026-07-05", "revenue": 30000000 },
      { "date": "2026-07-06", "revenue": 0 }
    ],
    "topSellingProducts": [
      { "productId": 101, "name": "iPhone 15 Pro Max 256GB", "soldQuantity": 4 }
    ]
  }
}
```
* **Status Code:** `200 OK`, `403 Forbidden` (Khách hàng hoặc Nhân viên kho truy cập).

#### **GET /api/v1/admin/reports/revenue/export**
* **Mô tả:** Xuất báo cáo doanh thu ra file Excel. (Chỉ dành cho `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `startDate=2026-07-01&endDate=2026-07-31`
* **Response:** File `.xlsx` được trả về dưới dạng binary stream với header `Content-Disposition: attachment; filename=revenue-report.xlsx`.
* **Status Code:** `200 OK` (Trả về file), `403 Forbidden`, `400 Bad Request` (Khoảng ngày không hợp lệ).

---

### 7.5. API Quản lý Sản phẩm - CRUD đầy đủ (Warehouse Staff)

#### **GET /api/v1/admin/products**
* **Mô tả:** Xem danh sách toàn bộ sản phẩm kể cả INACTIVE trong Admin. (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `page=1`, `limit=20`, `status=ACTIVE`, `search=macbook`.
* **Response Body (200 OK):**
```json
{
  "success": true,
  "meta": { "currentPage": 1, "totalPages": 3, "totalItems": 55 },
  "data": [
    {
      "id": 102,
      "name": "MacBook Pro M3 14 inch",
      "brand": "Apple",
      "price": 39990000.00,
      "stockQuantity": 48,
      "status": "ACTIVE",
      "category": "Laptop"
    }
  ]
}
```
* **Status Code:** `200 OK`, `401 Unauthorized`, `403 Forbidden`.

#### **GET /api/v1/products/:slug**
* **Mô tả:** Xem chi tiết một sản phẩm cụ thể theo đường dẫn slug. (Public API).
* **Response Body (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 101,
    "name": "iPhone 15 Pro Max 256GB",
    "slug": "iphone-15-pro-max-256gb",
    "brand": "Apple",
    "price": 29990000.00,
    "stockQuantity": 15,
    "imageUrl": "https://cdn.technova.com/iphone-15.jpg",
    "category": "Điện thoại",
    "status": "ACTIVE",
    "description": "Dòng iPhone mới nhất...",
    "attributes": {
      "screen": "6.7 inch OLED Super Retina XDR",
      "chip": "Apple A17 Pro",
      "storage": "256GB",
      "camera": "48MP + 12MP + 12MP",
      "battery": "4422mAh"
    }
  }
}
```
* **Status Code:** `200 OK`, `404 Not Found` (Slug không tồn tại hoặc sản phẩm INACTIVE).

#### **PUT /api/v1/admin/products/:id**
* **Mô tả:** Cập nhật thông tin sản phẩm đã có. (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:** (Các trường cần cập nhật, không bắt buộc điền tất cả)
```json
{
  "price": 37990000.00,
  "stockQuantity": 60,
  "attributes": {
    "cpu": "Apple M3 Pro",
    "ram": "18GB",
    "storage": "1TB SSD",
    "display": "14.2 inch Liquid Retina XDR"
  }
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Cập nhật sản phẩm thành công",
  "data": { "id": 102 }
}
```
* **Status Code:** `200 OK`, `404 Not Found`, `403 Forbidden`, `400 Bad Request`.

#### **DELETE /api/v1/admin/products/:id**
* **Mô tả:** Xóa mềm sản phẩm (Soft Delete - đặt status = INACTIVE). (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Sản phẩm đã được ẩn khỏi hệ thống"
}
```
* **Status Code:** `200 OK`, `404 Not Found`, `403 Forbidden`.

---

### 7.6. API Đơn hàng (Customer + Admin)

#### **GET /api/v1/orders**
* **Mô tả:** Xem lịch sử đơn hàng của Khách hàng đang đăng nhập. (Chỉ trả về đơn hàng của chính tài khoản đó).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `page=1`, `limit=10`, `status=DELIVERED`.
* **Response Body (200 OK):**
```json
{
  "success": true,
  "meta": { "currentPage": 1, "totalPages": 2, "totalItems": 13 },
  "data": [
    {
      "orderId": 12004,
      "status": "DELIVERED",
      "totalAmount": 29990000.00,
      "paymentMethod": "COD",
      "paymentStatus": "PAID",
      "createdAt": "2026-07-04T09:32:00Z",
      "items": [
        { "productName": "iPhone 15 Pro Max 256GB", "quantity": 1, "unitPrice": 29990000.00 }
      ]
    }
  ]
}
```
* **Status Code:** `200 OK`, `401 Unauthorized`.

#### **DELETE /api/v1/orders/:id**
* **Mô tả:** Khách hàng tự hủy đơn hàng (chỉ được phép khi đơn ở trạng thái PENDING và phương thức COD).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Đơn hàng đã được hủy thành công"
}
```
* **Status Code:** `200 OK`, `400 Bad Request` (Không đủ điều kiện hủy), `403 Forbidden` (Hủy đơn của người khác), `404 Not Found`.

#### **GET /api/v1/admin/orders**
* **Mô tả:** Xem toàn bộ đơn hàng hệ thống dành cho nhân viên/quản lý xử lý. (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `page=1`, `limit=20`, `status=PROCESSING`, `startDate=2026-07-01`.
* **Response Body (200 OK):**
```json
{
  "success": true,
  "meta": { "currentPage": 1, "totalPages": 4, "totalItems": 72 },
  "data": [
    {
      "orderId": 12004,
      "customerName": "Nguyen Van A",
      "customerPhone": "0987654321",
      "shippingAddress": "456 Trần Hưng Đạo, Quận 5, TP. HCM",
      "status": "PROCESSING",
      "totalAmount": 29990000.00,
      "paymentMethod": "COD",
      "paymentStatus": "PENDING",
      "createdAt": "2026-07-05T14:22:00Z"
    }
  ]
}
```
* **Status Code:** `200 OK`, `403 Forbidden`, `401 Unauthorized`.

#### **PUT /api/v1/admin/orders/:id/status**
* **Mô tả:** Cập nhật trạng thái vận chuyển đơn hàng (PROCESSING → SHIPPED → DELIVERED). (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "status": "SHIPPED"
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Trạng thái đơn hàng đã được cập nhật thành SHIPPED"
}
```
* **Status Code:** `200 OK`, `400 Bad Request` (Trạng thái chuyển đổi không hợp lệ), `404 Not Found`, `403 Forbidden`.

---

### 7.7. API Quản lý Nhân viên (Manager)

#### **GET /api/v1/admin/staff**
* **Mô tả:** Xem danh sách tất cả nhân viên hệ thống. (Chỉ dành cho `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Query Parameters:** `page=1`, `limit=20`, `role=WAREHOUSE_STAFF`, `status=ACTIVE`.
* **Response Body (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 12,
      "name": "Tran Thi B",
      "email": "staff.b@technova.com",
      "phone": "0912345678",
      "role": "WAREHOUSE_STAFF",
      "status": "ACTIVE",
      "createdAt": "2026-01-15T08:00:00Z"
    }
  ]
}
```
* **Status Code:** `200 OK`, `403 Forbidden` (Khách hàng / Nhân viên kho truy cập).

#### **POST /api/v1/admin/staff**
* **Mô tả:** Manager tạo tài khoản nhân viên mới.
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "name": "Le Van C",
  "email": "levanc@technova.com",
  "phone": "0901234567",
  "password": "InitialPass@123",
  "role": "WAREHOUSE_STAFF",
  "address": "789 Nguyễn Huệ, Quận 1, TP. HCM"
}
```
* **Response Body (201 Created):**
```json
{
  "success": true,
  "message": "Tài khoản nhân viên đã được tạo thành công",
  "data": { "staffId": 13, "role": "WAREHOUSE_STAFF" }
}
```
* **Status Code:** `201 Created`, `400 Bad Request` (Email đã tồn tại), `403 Forbidden`.

#### **PUT /api/v1/admin/staff/:id/role**
* **Mô tả:** Manager thay đổi vai trò hoặc trạng thái hoạt động của nhân viên. (Chỉ dành cho `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "role": "MANAGER",
  "status": "ACTIVE"
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Quyền hạn nhân viên đã được cập nhật thành công"
}
```
* **Status Code:** `200 OK`, `400 Bad Request` (Tự khóa chính mình), `403 Forbidden`, `404 Not Found`.

---

### 7.8. API Hàng tồn kho & Token (Warehouse Staff + Auth)

#### **GET /api/v1/admin/products/low-stock**
* **Mô tả:** Xem danh sách sản phẩm có tồn kho thấp (dưới 5 cái) để nhân viên kho theo dõi và nhập thêm hàng. (Dành cho `WAREHOUSE_STAFF` và `MANAGER`).
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Response Body (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 55,
      "name": "Samsung Galaxy S25 Ultra",
      "stockQuantity": 3,
      "brand": "Samsung",
      "category": "Điện thoại"
    }
  ]
}
```
* **Status Code:** `200 OK`, `403 Forbidden`.

#### **POST /api/v1/auth/refresh-token**
* **Mô tả:** Lấy JWT Access Token mới khi token cũ hết hạn bằng Refresh Token.
* **Request Body:**
```json
{
  "refreshToken": "d8f6g7h8j9k0..."
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "accessToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
* **Status Code:** `200 OK`, `401 Unauthorized` (Refresh Token hết hạn hoặc đã bị thu hồi).

#### **POST /api/v1/auth/logout**
* **Mô tả:** Đăng xuất khỏi hệ thống - thu hồi Refresh Token trên server.
* **Headers:** `Authorization: Bearer <JWT_Token>`
* **Request Body:**
```json
{
  "refreshToken": "d8f6g7h8j9k0..."
}
```
* **Response Body (200 OK):**
```json
{
  "success": true,
  "message": "Đăng xuất thành công"
}
```
* **Status Code:** `200 OK`, `401 Unauthorized`.

#### **POST /api/v1/payment/webhook**
* **Mô tả:** Webhook (IPN) tiếp nhận kết quả thanh toán từ VNPAY/MoMo. (Internal - không cần JWT, nhưng phải xác thực Checksum bảo mật của cổng thanh toán).
* **Request Body (Gửi từ VNPAY/MoMo):**
```json
{
  "orderId": "12004",
  "transactionId": "VNP_TXN_20260706_001",
  "amount": 29990000,
  "status": "SUCCESS",
  "secureHash": "a9b8c7d6e5f4..."
}
```
* **Response Body (200 OK - Phản hồi về cho cổng thanh toán):**
```json
{
  "RspCode": "00",
  "Message": "Confirm Success"
}
```
* **Status Code:** `200 OK` (Luôn trả về 200 để cổng thanh toán không retry), ghi nhận kết quả xử lý thực tế qua trường `RspCode`.

---

## 8. BIỂU ĐỒ HỆ THỐNG (MERMAID DIAGRAMS)

Dưới đây là các biểu đồ thiết kế hệ thống trực quan biểu diễn kiến trúc và luồng xử lý nghiệp vụ của Smart E-Shop.

### 8.1. Use Case Diagram
Biểu diễn mối quan hệ giữa các tác nhân và các chức năng cốt lõi của hệ thống.

```mermaid
graph TD
    %% Define Actors
    Visitor[Khách vãng lai]
    Customer[Khách hàng]
    WarehouseStaff[Nhân viên kho]
    Manager[Quản lý]
    PaymentGateway[Cổng thanh toán]

    %% Inheritance of Actors
    Customer --> Visitor

    subgraph Storefront [Storefront - Khách hàng]
        UC_Browse[Xem & Lọc sản phẩm]
        UC_Cart[Quản lý giỏ hàng]
        UC_Checkout[Đặt hàng & Thanh toán]
        UC_Track[Theo dõi đơn hàng]
        UC_RegLog[Đăng ký & Đăng nhập]
    end

    subgraph AdminPortal [Admin Portal - Quản trị]
        UC_CRUD_Product[CRUD Sản phẩm & Danh mục]
        UC_Inventory[Nhập kho & Cảnh báo tồn kho]
        UC_Revenue[Xem báo cáo doanh thu]
        UC_ManageStaff[Quản lý nhân viên & Phân quyền]
    end

    %% Visitor and Customer mappings
    Visitor --> UC_Browse
    Visitor --> UC_RegLog
    Customer --> UC_Cart
    Customer --> UC_Checkout
    Customer --> UC_Track

    %% Warehouse Staff mappings
    WarehouseStaff --> UC_RegLog
    WarehouseStaff --> UC_CRUD_Product
    WarehouseStaff --> UC_Inventory

    %% Manager mappings
    Manager --> UC_RegLog
    Manager --> UC_Revenue
    Manager --> UC_ManageStaff

    %% External System interactions
    UC_Checkout --> PaymentGateway
```

---

### 8.2. Entity-Relationship Diagram (ERD)
Biểu đồ quan hệ cơ sở dữ liệu quan hệ được chuẩn hóa nhằm tối ưu hóa lưu trữ và truy vấn thông tin sản phẩm, đơn đặt hàng, thanh toán và kiểm toán.

```mermaid
erDiagram
    USERS {
        int id PK
        string email UK
        string password_hash
        string name
        string phone
        string address
        string role
        string status
        timestamp created_at
        timestamp updated_at
    }
    CATEGORIES {
        int id PK
        string name
        string slug UK
        string description
        timestamp created_at
        timestamp updated_at
    }
    PRODUCTS {
        int id PK
        int category_id FK
        string name
        string slug UK
        string brand
        decimal price
        int stock_quantity
        jsonb attributes
        string description
        string image_url
        string status
        timestamp created_at
        timestamp updated_at
    }
    ORDERS {
        int id PK
        int user_id FK
        string status
        decimal total_amount
        string payment_method
        string payment_status
        string shipping_address
        string shipping_phone
        timestamp created_at
        timestamp updated_at
    }
    ORDER_ITEMS {
        int id PK
        int order_id FK
        int product_id FK
        int quantity
        decimal unit_price
        decimal subtotal
    }
    AUDIT_LOGS {
        bigint id PK
        int user_id FK
        string action
        string target_table
        int target_id
        jsonb old_value
        jsonb new_value
        string ip_address
        timestamp created_at
    }
    PAYMENT_TRANSACTIONS {
        int id PK
        int order_id FK
        string transaction_reference UK
        decimal amount
        string status
        jsonb gateway_response
        timestamp created_at
    }

    USERS ||--o{ ORDERS : "đặt hàng"
    USERS ||--o{ AUDIT_LOGS : "thao tác quản trị"
    CATEGORIES ||--o{ PRODUCTS : "chứa"
    PRODUCTS ||--o{ ORDER_ITEMS : "được mua trong"
    ORDERS ||--o{ ORDER_ITEMS : "gồm có"
    ORDERS ||--o| PAYMENT_TRANSACTIONS : "thực hiện"
```

---

### 8.3. Login Sequence Flow
Quy trình đăng nhập bảo mật có sử dụng Rate Limit và phân luồng định tuyến người dùng dựa trên vai trò bảo vệ hệ thống.

```mermaid
sequenceDiagram
    autonumber
    actor User as Người dùng (Khách/Nhân viên)
    participant Frontend as SPA Frontend
    participant Gateway as API Gateway / Rate Limiter
    participant AuthService as Authentication Service
    participant DB as PostgreSQL Database
    participant Redis as Redis Cache

    User->>Frontend: Nhập Email/Password và nhấn "Đăng nhập"
    Frontend->>Gateway: POST /api/v1/auth/login (Payload)
    Gateway->>Gateway: Kiểm tra Rate Limit (IP)
    alt Vượt quá giới hạn Rate Limit
        Gateway-->>Frontend: 429 Too Many Requests
        Frontend-->>User: Hiển thị lỗi bắt buộc chờ
    else Trong giới hạn cho phép
        Gateway->>AuthService: Chuyển tiếp yêu cầu đăng nhập
        AuthService->>DB: Truy vấn thông tin người dùng theo Email
        DB-->>AuthService: Trả về thông tin người dùng (Hash, Status, Role)
        alt Tài khoản bị khóa (Status = INACTIVE)
            AuthService-->>Frontend: 403 Forbidden (Tài khoản bị khóa)
            Frontend-->>User: Hiển thị thông báo tài khoản bị khóa
        else Tài khoản hợp lệ (Status = ACTIVE)
            AuthService->>AuthService: So khớp mật khẩu bằng Bcrypt
            alt Sai mật khẩu
                AuthService->>DB: Tăng số lần đăng nhập sai (failed_attempts)
                AuthService-->>Frontend: 401 Unauthorized (Sai thông tin đăng nhập)
                Frontend-->>User: Hiển thị lỗi sai email/mật khẩu
            else Mật khẩu trùng khớp
                AuthService->>DB: Reset số lần đăng nhập sai = 0
                AuthService->>AuthService: Tạo JWT Access Token & Refresh Token
                AuthService->>Redis: Lưu Refresh Token (Whitelisting)
                AuthService-->>Frontend: 200 OK (Trả về JWT & User Role)
                Frontend->>Frontend: Lưu token vào HttpOnly Cookie
                alt Người dùng là CUSTOMER
                    Frontend-->>User: Điều hướng về Storefront (Trang chủ mua sắm)
                else Người dùng là WAREHOUSE_STAFF hoặc MANAGER
                    Frontend-->>User: Điều hướng về Admin Portal Dashboard
                end
            end
        end
    end
```

---

### 8.4. Order Flow
Sơ đồ hoạt động chi tiết của quy trình đặt hàng, kiểm tra đồng thời tồn kho và xử lý bất đồng bộ từ cổng thanh toán trực tuyến.

```mermaid
flowchart TD
    Start([Bắt đầu đặt hàng]) --> Cart[Khách hàng xem giỏ hàng và nhấn Checkout]
    Cart --> AuthCheck{Đã đăng nhập?}
    
    AuthCheck -- Chưa đăng nhập --> Login[Yêu cầu Đăng nhập / Đăng ký] --> AuthCheck
    AuthCheck -- Đã đăng nhập --> ShippingInfo[Nhập địa chỉ giao hàng & Số điện thoại]
    
    ShippingInfo --> PaymentSelect{Chọn phương thức thanh toán}
    
    PaymentSelect -- COD --> DB_Transaction[Bắt đầu Transaction DB: Khóa dòng SP]
    DB_Transaction --> CheckStock{Còn đủ số lượng tồn kho?}
    
    CheckStock -- Không đủ --> Rollback[Hủy Transaction & Phục hồi] --> AlertOut[Thông báo sản phẩm hết hàng] --> Cart
    CheckStock -- Đủ hàng --> DeductStock[Trừ số lượng tồn kho vật lý]
    
    DeductStock --> CreateOrder[Tạo bản ghi đơn hàng trạng thái PENDING]
    CreateOrder --> Commit[Commit Transaction DB]
    Commit --> ClearCart[Xóa giỏ hàng]
    ClearCart --> SendMail[Gửi email xác nhận đặt hàng thành công]
    SendMail --> SuccessScreen[Hiển thị màn hình Hoàn thành đơn hàng] --> End([Kết thúc])
    
    PaymentSelect -- Online Payment --> DB_TransactionOnline[Bắt đầu Transaction DB: Khóa dòng SP]
    DB_TransactionOnline --> CheckStockOnline{Còn đủ số lượng tồn kho?}
    
    CheckStockOnline -- Không đủ --> RollbackOnline[Hủy Transaction] --> AlertOut
    CheckStockOnline -- Đủ hàng --> CreatePendingOrder[Tạo đơn hàng tạm thời, thanh toán PENDING]
    CreatePendingOrder --> GenerateURL[Sinh liên kết thanh toán MoMo/VNPAY]
    GenerateURL --> Redirect[Chuyển hướng người dùng sang Cổng thanh toán]
    
    Redirect --> UserPayment{Người dùng thực hiện thanh toán?}
    
    UserPayment -- Hủy/Thất bại --> IPN_Failed[Cổng thanh toán gọi Webhook báo thất bại]
    IPN_Failed --> UpdateCancel[Cập nhật trạng thái đơn: CANCELLED, thanh toán: FAILED]
    UpdateCancel --> ShowFailScreen[Thông báo thanh toán thất bại, cho phép thử lại] --> End
    
    UserPayment -- Thành công --> IPN_Success[Cổng thanh toán gọi Webhook báo thành công]
    IPN_Success --> VerifySignature{Xác thực chữ ký IPN đúng?}
    
    VerifySignature -- Sai --> SecAlert[Cảnh báo bảo mật hệ thống & Ghi log] --> End
    VerifySignature -- Đúng --> UpdateSuccess[Cập nhật trạng thái đơn: PROCESSING, thanh toán: PAID]
    UpdateSuccess --> DeductStockOnline[Trừ tồn kho vật lý]
    DeductStockOnline --> ClearCartOnline[Xóa giỏ hàng]
    ClearCartOnline --> SendMailOnline[Gửi email hóa đơn]
    SendMailOnline --> SuccessScreen
```

---

## 9. QUY TẮC NGHIỆP VỤ & GIAO DIỆN NGOÀI (BUSINESS RULES & EXTERNAL INTERFACES)

### 9.1. Quy tắc nghiệp vụ (Business Rules)
- **BR-1 (Ràng buộc hủy đơn):** Khách hàng chỉ được phép hủy đơn hàng trực tuyến khi đơn hàng ở trạng thái Chờ xử lý (`PENDING`) và phương thức thanh toán là COD. Với các đơn hàng đã thanh toán qua Cổng thanh toán trực tuyến, khách hàng muốn hủy phải liên hệ trực tiếp Manager qua tổng đài hỗ trợ để thực hiện hoàn tiền thủ công nhằm chống trục lợi.
- **BR-2 (Ràng buộc tồn kho tối thiểu):** Khi sản phẩm chạm ngưỡng cảnh báo tồn kho tối thiểu (dưới 5 sản phẩm), hệ thống phải tự động gửi email thông báo và hiển thị nhãn cảnh báo đỏ trên trang quản trị của Nhân viên kho.
- **BR-3 (Không chồng lấp quyền hạn):** Nhân viên kho tuyệt đối không được phép thao tác các chức năng doanh thu. Nếu nhân viên kho cố tình truy cập thủ công link báo cáo doanh thu, hệ thống phải thực hiện thu hồi phiên làm việc (Revoke JWT) và ghi nhật ký cảnh báo bảo mật.

### 9.2. Giao diện ngoài (External Interfaces)
- **Giao diện Cổng thanh toán:** API kết nối HTTPS RESTful đến máy chủ VNPay/MoMo sử dụng thuật toán HMAC-SHA512 để sinh mã kiểm tra toàn vẹn dữ liệu (Secure Hash).
- **Giao diện Hệ thống Email (Amazon SES/SendGrid):** Gửi email thông báo đặt hàng, đặt lại mật khẩu dưới dạng template HTML thương hiệu TechNova.
- **Giao diện Lưu trữ ảnh (AWS S3/Cloudinary):** API tải lên hình ảnh sản phẩm định dạng đa phương tiện từ Admin Portal.

---

## 10. PHỤ LỤC (APPENDIX)

### 10.1. Bảng Tổng Hợp Yêu Cầu Chức Năng (FR Summary Table)

| Mã FR | Tên chức năng | Actor | Priority | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| FR-001 | Đăng ký tài khoản | Visitor | High | ✅ Defined |
| FR-002 | Đăng nhập & Xác thực JWT | All Users | High | ✅ Defined |
| FR-003 | Xem danh sách & Lọc sản phẩm | Visitor, Customer | High | ✅ Defined |
| FR-004 | Xem chi tiết sản phẩm | Visitor, Customer | High | ✅ Defined |
| FR-005 | Quản lý giỏ hàng | Customer | High | ✅ Defined |
| FR-006 | Đặt hàng & Thanh toán COD/Online | Customer | High | ✅ Defined |
| FR-007 | Xử lý IPN Webhook từ cổng thanh toán | System | High | ✅ Defined |
| FR-008 | CRUD Sản phẩm | Warehouse Staff | High | ✅ Defined |
| FR-009 | Quản lý & Cập nhật tồn kho | Warehouse Staff | High | ✅ Defined |
| FR-010 | Xem Báo cáo Doanh thu | Manager | High | ✅ Defined |
| FR-011 | Quản lý nhân viên & Phân quyền | Manager | High | ✅ Defined |
| FR-012 | Chặn truy cập Admin đối với Customer | System | Critical | ✅ Defined |
| FR-013 | Xem & Hủy lịch sử đơn hàng | Customer | Medium | ✅ Defined |

---

### 10.2. Bảng Tổng Hợp API Endpoints (API Summary Table)

| Method | Endpoint | Mô tả ngắn | Quyền truy cập |
| :--- | :--- | :--- | :--- |
| POST | `/api/v1/auth/register` | Đăng ký tài khoản khách hàng | Public |
| POST | `/api/v1/auth/login` | Đăng nhập, lấy JWT | Public |
| POST | `/api/v1/auth/refresh-token` | Gia hạn Access Token | Authenticated |
| POST | `/api/v1/auth/logout` | Đăng xuất, thu hồi Refresh Token | Authenticated |
| GET | `/api/v1/products` | Danh sách sản phẩm (Public) | Public |
| GET | `/api/v1/products/:slug` | Chi tiết sản phẩm | Public |
| GET | `/api/v1/admin/products` | Danh sách sản phẩm (Admin) | WAREHOUSE_STAFF, MANAGER |
| POST | `/api/v1/admin/products` | Thêm sản phẩm mới | WAREHOUSE_STAFF, MANAGER |
| PUT | `/api/v1/admin/products/:id` | Sửa sản phẩm | WAREHOUSE_STAFF, MANAGER |
| DELETE | `/api/v1/admin/products/:id` | Xóa mềm sản phẩm | WAREHOUSE_STAFF, MANAGER |
| GET | `/api/v1/admin/products/low-stock` | DS sản phẩm tồn kho thấp | WAREHOUSE_STAFF, MANAGER |
| POST | `/api/v1/orders` | Đặt hàng & Thanh toán | CUSTOMER |
| GET | `/api/v1/orders` | Lịch sử đơn hàng (Customer) | CUSTOMER |
| DELETE | `/api/v1/orders/:id` | Hủy đơn hàng (Customer) | CUSTOMER |
| GET | `/api/v1/admin/orders` | Toàn bộ đơn hàng (Admin) | WAREHOUSE_STAFF, MANAGER |
| PUT | `/api/v1/admin/orders/:id/status` | Cập nhật trạng thái đơn | WAREHOUSE_STAFF, MANAGER |
| POST | `/api/v1/payment/webhook` | Tiếp nhận IPN từ cổng thanh toán | Payment Gateway (Internal) |
| GET | `/api/v1/admin/reports/revenue` | Báo cáo doanh thu | MANAGER |
| GET | `/api/v1/admin/reports/revenue/export` | Xuất báo cáo Excel | MANAGER |
| GET | `/api/v1/admin/staff` | Danh sách nhân viên | MANAGER |
| POST | `/api/v1/admin/staff` | Tạo tài khoản nhân viên mới | MANAGER |
| PUT | `/api/v1/admin/staff/:id/role` | Sửa quyền / khóa nhân viên | MANAGER |

---

### 10.3. Script SQL DDL - Khởi tạo cơ sở dữ liệu (PostgreSQL)

```sql
-- ============================================================
-- SMART E-SHOP DATABASE SCHEMA - TechNova
-- Database: PostgreSQL 15+
-- Encoding: UTF-8
-- ============================================================

-- Table 1: users
CREATE TABLE users (
    id            SERIAL PRIMARY KEY,
    email         VARCHAR(150)  NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    name          VARCHAR(100)  NOT NULL,
    phone         VARCHAR(20)   NOT NULL,
    address       TEXT          NOT NULL,
    role          VARCHAR(20)   NOT NULL DEFAULT 'CUSTOMER'
                      CHECK (role IN ('CUSTOMER', 'WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')),
    status        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE'
                      CHECK (status IN ('ACTIVE', 'INACTIVE')),
    failed_login_attempts INT   NOT NULL DEFAULT 0,
    locked_until  TIMESTAMP,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table 2: categories
CREATE TABLE categories (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table 3: products
CREATE TABLE products (
    id             SERIAL PRIMARY KEY,
    category_id    INT           NOT NULL REFERENCES categories(id),
    name           VARCHAR(255)  NOT NULL,
    slug           VARCHAR(255)  NOT NULL UNIQUE,
    brand          VARCHAR(50)   NOT NULL,
    price          DECIMAL(15,2) NOT NULL CHECK (price >= 0),
    stock_quantity INT           NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    attributes     JSONB,
    description    TEXT,
    image_url      VARCHAR(500),
    status         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE'
                       CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table 4: orders
CREATE TABLE orders (
    id               SERIAL PRIMARY KEY,
    user_id          INT           NOT NULL REFERENCES users(id),
    status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                         CHECK (status IN ('PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    total_amount     DECIMAL(15,2) NOT NULL CHECK (total_amount >= 0),
    payment_method   VARCHAR(20)   NOT NULL
                         CHECK (payment_method IN ('COD', 'ONLINE_GATEWAY')),
    payment_status   VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                         CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED')),
    shipping_address TEXT          NOT NULL,
    shipping_phone   VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table 5: order_items
CREATE TABLE order_items (
    id          SERIAL PRIMARY KEY,
    order_id    INT           NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id  INT           NOT NULL REFERENCES products(id),
    quantity    INT           NOT NULL CHECK (quantity > 0),
    unit_price  DECIMAL(15,2) NOT NULL CHECK (unit_price >= 0),
    subtotal    DECIMAL(15,2) NOT NULL CHECK (subtotal >= 0)
);

-- Table 6: payment_transactions
CREATE TABLE payment_transactions (
    id                    SERIAL PRIMARY KEY,
    order_id              INT           NOT NULL REFERENCES orders(id),
    transaction_reference VARCHAR(100)  NOT NULL UNIQUE,
    amount                DECIMAL(15,2) NOT NULL,
    status                VARCHAR(20)   NOT NULL
                              CHECK (status IN ('SUCCESS', 'FAILED', 'PENDING')),
    gateway_response      JSONB,
    created_at            TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table 7: audit_logs
CREATE TABLE audit_logs (
    id           BIGSERIAL PRIMARY KEY,
    user_id      INT         REFERENCES users(id),
    action       VARCHAR(100) NOT NULL,
    target_table VARCHAR(50)  NOT NULL,
    target_id    INT          NOT NULL,
    old_value    JSONB,
    new_value    JSONB,
    ip_address   VARCHAR(45),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================

-- Tìm kiếm sản phẩm nhanh theo slug
CREATE INDEX idx_products_slug ON products(slug);

-- Lọc sản phẩm theo danh mục và giá
CREATE INDEX idx_products_category_price ON products(category_id, price);

-- Tìm kiếm full-text theo tên và thương hiệu (GIN cho ILIKE nhanh)
CREATE INDEX idx_products_name_brand ON products USING gin(
    to_tsvector('simple', name || ' ' || brand)
);

-- Lấy đơn hàng theo khách hàng
CREATE INDEX idx_orders_user_id ON orders(user_id);

-- Lọc đơn hàng theo trạng thái và ngày tạo (cho Admin view)
CREATE INDEX idx_orders_status_created ON orders(status, created_at DESC);

-- Lấy chi tiết đơn hàng
CREATE INDEX idx_order_items_order_id ON order_items(order_id);

-- Tìm giao dịch thanh toán theo đơn hàng
CREATE INDEX idx_payment_order_id ON payment_transactions(order_id);

-- Lọc audit log theo người thực hiện và hành động
CREATE INDEX idx_audit_logs_user_action ON audit_logs(user_id, action, created_at DESC);

-- ============================================================
-- SEED DATA: Danh mục cơ bản
-- ============================================================
INSERT INTO categories (name, slug, description) VALUES
    ('Điện thoại', 'dien-thoai', 'Các dòng điện thoại thông minh cao cấp'),
    ('Laptop', 'laptop', 'Máy tính xách tay phục vụ học tập và công việc');
```

---

### 10.4. Tự đánh giá nghiệp vụ toàn diện (Self-Review Checklist)

Sau khi hoàn thành toàn bộ tài liệu SRS, đây là bảng tự kiểm tra tính đầy đủ và chính xác của tài liệu, đối chiếu với Raw Requirement gốc của TechNova:

| # | Nghiệp vụ cần kiểm tra | Trạng thái | Vị trí trong tài liệu | Ghi chú |
| :- | :--- | :--- | :--- | :--- |
| 1 | Khách hàng xem điện thoại & laptop | ✅ Đầy đủ | FR-003, FR-004, UC-02, API 7.5 GET | Bao gồm cả Public API |
| 2 | Khách hàng bỏ vào giỏ hàng | ✅ Đầy đủ | FR-005, UC-02 | Hỗ trợ LocalStorage cho Visitor |
| 3 | Khách hàng thanh toán | ✅ Đầy đủ | FR-006, FR-007, UC-02, API 7.3, 7.8 | COD + Online Gateway |
| 4 | Đăng ký tài khoản trước khi mua | ✅ Đầy đủ | FR-001, UC-01 | Validate email, hash password |
| 5 | Đăng nhập hệ thống | ✅ Đầy đủ | FR-002, UC-01, API 7.1 | JWT RS256, Brute Force protection |
| 6 | Hệ thống phải bảo mật | ✅ Đầy đủ | NFR 4.2, FR-012 | HTTPS, CSRF, XSS, SQL Injection, Rate Limit |
| 7 | Nhân viên có trang Admin | ✅ Đầy đủ | FR-012, NFR 4.2 | Route guard + Middleware 403 |
| 8 | Nhân viên kho CRUD sản phẩm | ✅ Đầy đủ | FR-008, UC-03, API 7.5 | Soft Delete, cache invalidation |
| 9 | Manager xem doanh thu | ✅ Đầy đủ | FR-010, UC-04, API 7.4 | Excel export + biểu đồ line chart |
| 10 | Manager cấp quyền nhân viên | ✅ Đầy đủ | FR-011, UC-05, API 7.7 | Audit log + email thông báo |
| 11 | Khách hàng không được vào Admin | ✅ Đầy đủ | FR-012, BR-3, NFR 4.2 | 403 Forbidden cả Backend + Frontend |
| 12 | API nhanh cho hàng chục nghìn người | ✅ Đầy đủ | NFR 4.1, 4.3 | Redis Cache, DB Read Replica, Index |
| 13 | Database phải ổn định | ✅ Đầy đủ | NFR 4.5, 10.3 | ACID Transaction, Backup, Row Lock |
| 14 | Xem lịch sử đơn hàng | ✅ Đầy đủ | FR-013, API 7.6 GET | Hủy đơn COD PENDING |
| 15 | Cập nhật trạng thái đơn (Admin) | ✅ Đầy đủ | UC-03, API 7.6 PUT | PROCESSING → SHIPPED → DELIVERED |
| 16 | Đăng xuất & Thu hồi Token | ✅ Đầy đủ | API 7.8 POST logout | Refresh Token Revocation |
| 17 | Cảnh báo tồn kho thấp | ✅ Đầy đủ | FR-009, BR-2, API 7.8 GET | Threshold < 5 sản phẩm |
| 18 | Audit log hành động quản trị | ✅ Đầy đủ | NFR 4.9, FR-011, DB Table | old_value, new_value JSON |
| 19 | Sao lưu & Khôi phục dữ liệu | ✅ Đầy đủ | NFR 4.10 | RTO < 2h, RPO 24h, S3 encrypted |
| 20 | Responsive trên Mobile/Tablet/Desktop | ✅ Đầy đủ | NFR 4.11 | RWD 375px, 768px, 1200px+ |

**Nhận xét tổng thể:**
- Toàn bộ 20 điểm kiểm tra từ raw requirement đều được đề cập đầy đủ và traceability rõ ràng.
- Các **giả định hợp lý** đã được bổ sung tại mục 2.9 cho những điểm khách hàng chưa đề cập cụ thể (cổng thanh toán, email service, image storage).
- Các **Business Rules** (BR-1, BR-2, BR-3) được thiết lập để ngăn chặn các rủi ro nghiệp vụ tiềm ẩn như trục lợi khi hủy đơn, over-selling hàng tồn kho và leo thang quyền hạn trái phép.

---

### 10.5. Từ điển Trạng thái Đơn hàng & Thanh toán (State Glossary)

```mermaid
stateDiagram-v2
    [*] --> PENDING : Khách đặt hàng (COD hoặc Online)
    PENDING --> PROCESSING : Xác nhận đơn hoặc thanh toán Online thành công
    PENDING --> CANCELLED : Khách hủy (chỉ COD) hoặc thanh toán thất bại
    PROCESSING --> SHIPPED : Nhân viên kho xác nhận giao hàng
    SHIPPED --> DELIVERED : Xác nhận giao thành công
    DELIVERED --> [*]
    CANCELLED --> [*]
```

```mermaid
stateDiagram-v2
    [*] --> PENDING : Đơn hàng được tạo
    PENDING --> PAID : Cổng thanh toán xác nhận thành công (IPN)
    PENDING --> FAILED : Cổng thanh toán xác nhận thất bại (IPN)
    PAID --> [*]
    FAILED --> [*]
```

---

### 10.6. Phiên bản tài liệu (Document Version History)

| Phiên bản | Ngày | Tác giả | Thay đổi |
| :--- | :--- | :--- | :--- |
| v1.0 | 2026-07-06 | Senior BA - Solution Architect | Phiên bản khởi tạo đầy đủ theo IEEE 830 |

---

*Tài liệu này được soạn thảo bởi Phòng Phân tích Nghiệp vụ và Kiến trúc Giải pháp, dựa trên yêu cầu thô của TechNova Retail. Mọi thay đổi yêu cầu phải được xem xét và phê duyệt bởi cả hai phía trước khi đưa vào triển khai.*
