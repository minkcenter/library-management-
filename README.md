# User Management -- Library Management System

## 1. Tổng quan

User Management là module quản lý người dùng trong Library Management
System, được xây dựng bằng Spring Boot, Spring Data JPA, Hibernate và
MySQL.

Module cung cấp các chức năng tạo, xem, tìm kiếm, cập nhật và xóa người
dùng thông qua RESTful API. Thiết kế tuân theo mô hình phân tầng:

``` text
Client
  |
  v
UserController
  |
  v
UserService
  |
  v
UserRepository
  |
  v
MySQL (users)
```

-   **Controller:** tiếp nhận HTTP request, kiểm tra dữ liệu đầu vào và
    trả HTTP response.
-   **Service:** xử lý nghiệp vụ, kiểm tra username trùng và điều phối
    thao tác.
-   **Repository:** thực hiện truy vấn và thao tác persistence thông qua
    Spring Data JPA.
-   **Entity:** ánh xạ đối tượng Java với bảng `users`.
-   **DTO:** định nghĩa dữ liệu nhận vào và trả ra API, tránh expose
    trực tiếp Entity.

## 2. Công nghệ sử dụng

-   Java
-   Spring Boot
-   Spring Web
-   Spring Data JPA
-   Hibernate
-   Jakarta Bean Validation
-   MySQL
-   Lombok

## 3. Cấu trúc module

Các lớp chính của User Management:

``` text
com.example.library.library
├── controller
│   └── UserController.java
├── service
│   └── UserService.java
├── repository
│   └── UserRepository.java
├── entity
│   └── User.java
└── DTO
    ├── Request
    │   ├── UserRequest.java
    │   ├── UserUpdateRequest.java
    │   └── UserPatchRequest.java
    └── Response
        └── UserResponse.java
```

> Ghi chú: Cấu trúc trên phản ánh cách đặt package hiện tại trong
> project (`DTO/Request` và `DTO/Response`). Có thể chuẩn hóa tên
> package thành chữ thường (`dto/request`, `dto/response`) trong một
> thay đổi riêng sau này.

## 4. User Entity và Database

### User fields

  -----------------------------------------------------------------------
  Java field        Database column   Kiểu dữ liệu      Ý nghĩa
  ----------------- ----------------- ----------------- -----------------
  `id`              `id`              `Long` / `BIGINT` Khóa chính, tự
                                                        tăng

  `username`        `username`        `String` /        Tên đăng nhập
                                      `VARCHAR(50)`     

  `fullName`        `full_name`       `String` /        Họ và tên hiển
                                      `VARCHAR(100)`    thị

  `dateOfBirth`     `date_of_birth`   `LocalDate` /     Ngày sinh
                                      `DATE`            

  `loans`           ---               `List<Loan>`      Quan hệ
                                                        One-to-Many với
                                                        Loan
  -----------------------------------------------------------------------

### Database constraints

-   `id`: Primary Key, `AUTO_INCREMENT`.
-   `username`: `NOT NULL`, `UNIQUE`.
-   `full_name`: `NOT NULL`.
-   `date_of_birth`: cho phép `NULL`.

`username` là định danh đăng nhập; `fullName` là họ tên thật/ tên hiển
thị. Hai thông tin này có mục đích khác nhau và không được dùng thay thế
cho nhau.

## 5. DTO và validation

### `UserRequest`

Dùng khi tạo User.

-   `username`: bắt buộc, tối đa 50 ký tự; cho phép chữ, số, dấu gạch
    dưới (`_`) và dấu chấm (`.`).
-   `fullName`: bắt buộc, tối đa 100 ký tự; hỗ trợ chữ Unicode và khoảng
    trắng giữa các từ, bao gồm tiếng Việt có dấu.
-   `dateOfBirth`: không được nằm trong tương lai; có thể để trống nếu
    DTO cho phép `null`.

### `UserUpdateRequest`

Dùng cho PUT -- cập nhật toàn bộ thông tin User. Các trường bắt buộc
phải được cung cấp và tuân thủ các quy tắc validation tương ứng.

### `UserPatchRequest`

Dùng cho PATCH -- cập nhật một phần User. Các trường không gửi lên hoặc
có giá trị `null` sẽ không bị cập nhật; các trường được gửi lên vẫn phải
thỏa mãn validation tương ứng.

### `UserResponse`

DTO trả về cho client, gồm:

-   `id`
-   `username`
-   `fullName`
-   `dateOfBirth`

API không cần trả trực tiếp Entity `User` hoặc danh sách `loans` trong
response User cơ bản.

## 6. REST API

Base URL:

``` text
/api/users
```

  -----------------------------------------------------------------------------------------
  HTTP method             Endpoint                                  Chức năng
  ----------------------- ----------------------------------------- -----------------------
  `GET`                   `/api/users`                              Lấy danh sách User

  `GET`                   `/api/users/{id}`                         Lấy User theo ID

  `GET`                   `/api/users/search?username={username}`   Tìm User theo username

  `POST`                  `/api/users`                              Tạo User

  `PUT`                   `/api/users/{id}`                         Cập nhật toàn bộ User

  `PATCH`                 `/api/users/{id}`                         Cập nhật một phần User

  `DELETE`                `/api/users/{id}`                         Xóa User
  -----------------------------------------------------------------------------------------

### Ví dụ: tạo User

Request:

``` http
POST /api/users
Content-Type: application/json
```

``` json
{
  "username": "Minh123",
  "fullName": "Đặng Văn Minh",
  "dateOfBirth": "2002-05-15"
}
```

Response thành công thường sử dụng `201 Created` và trả về dữ liệu theo
`UserResponse`.

## 7. Nghiệp vụ và xử lý lỗi

-   Khi tạo User, Service kiểm tra username đã tồn tại hay chưa trước
    khi lưu.
-   Khi cập nhật username, Service kiểm tra trùng với User khác và loại
    trừ chính User đang được cập nhật.
-   Repository hỗ trợ tìm kiếm và kiểm tra username không phân biệt chữ
    hoa/chữ thường.
-   Database có UNIQUE constraint trên `username` để bảo vệ tính duy
    nhất ở tầng lưu trữ, kể cả khi có nhiều request đồng thời.
-   Khi tìm User theo ID mà không tồn tại, API trả lỗi `404 Not Found`.
-   Khi dữ liệu request không hợp lệ, API trả lỗi validation
    `400 Bad Request`.
-   Khi username đã được sử dụng, API nên trả `409 Conflict`.
-   Không cho phép xóa User đang có Loan liên quan; Service xử lý trường
    hợp này bằng `409 Conflict`.

> Kiểm tra trùng ở Service giúp phản hồi thân thiện; UNIQUE constraint ở
> database là lớp bảo vệ cuối cùng. Hai cơ chế bổ trợ cho nhau.

## 8. Luồng xử lý ví dụ: tạo User

1.  Client gửi `POST /api/users` với JSON body.
2.  `UserController` nhận request và kích hoạt Bean Validation thông qua
    `@Valid`.
3.  Nếu dữ liệu không hợp lệ, request bị từ chối.
4.  Nếu hợp lệ, Controller gọi `UserService`.
5.  Service kiểm tra username đã tồn tại chưa thông qua
    `UserRepository`.
6.  Nếu username đã tồn tại, Service trả lỗi xung đột.
7.  Nếu chưa tồn tại, Service tạo Entity `User` và yêu cầu Repository
    lưu xuống MySQL.
8.  Service chuyển Entity thành `UserResponse`.
9.  Controller trả response cho client.

## 9. Kiểm thử

Các trường hợp cần kiểm thử cho User Management:

-   Tạo User với username mới.
-   Tạo User với username đã tồn tại.
-   Tạo User với username rỗng hoặc sai định dạng.
-   Lấy danh sách User.
-   Lấy User tồn tại và User không tồn tại theo ID.
-   Tìm User theo username.
-   PUT với dữ liệu hợp lệ và không hợp lệ.
-   PATCH chỉ một hoặc một số trường.
-   PATCH với giá trị không hợp lệ.
-   Xóa User không có Loan liên quan.
-   Thử xóa User đang có Loan liên quan.

Các API đã được người phát triển kiểm thử thủ công và xác nhận hoạt động
trong quá trình hoàn thiện module. Nên bổ sung automated tests cho
Controller, Service và Repository để tăng độ tin cậy khi phát triển
tiếp.

## 10. Quan hệ với Loan Management

`User` có quan hệ One-to-Many với `Loan`:

-   Một User có thể có nhiều bản ghi Loan.
-   Mỗi Loan tham chiếu đến một User.
-   Trường `loans` trong `User` sử dụng `mappedBy = "user"`.
-   Không nên xóa User khi vẫn còn Loan liên quan, nhằm giữ tính toàn
    vẹn dữ liệu và lịch sử mượn sách.

## 11. Hướng phát triển tiếp theo

-   Hoàn thiện Loan Management: mượn sách, trả sách, gia hạn và kiểm tra
    trạng thái.
-   Bổ sung automated tests.
-   Chuẩn hóa package DTO về chữ thường trong một thay đổi riêng.
-   Bổ sung JWT Authentication và Authorization.
-   Cân nhắc chuẩn hóa username không phân biệt hoa/thường ở cả tầng
    database để tránh race condition và sai khác collation.
-   Bổ sung phân trang và sắp xếp khi danh sách User lớn.

------------------------------------------------------------------------

**Module:** User Management\
**Project:** Library Management System\
**Base endpoint:** `/api/users`
