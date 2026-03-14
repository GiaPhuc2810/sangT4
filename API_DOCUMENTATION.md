# Product Management System - API Documentation

## Hệ thống quản lý sản phẩm với RESTful API

### Công nghệ sử dụng
- Spring Boot 4.0.2
- Spring Data JPA
- SQL Server
- File Upload (Commons FileUpload)

### Cấu hình Database
- **Database**: PhanMemDB
- **Username**: hoai
- **Password**: 123
- **Server**: localhost:1433

---

## API Endpoints

### 1. Lấy tất cả sản phẩm
```
GET http://localhost:8080/api/products
```

### 2. Lấy sản phẩm theo ID
```
GET http://localhost:8080/api/products/{id}
```

### 3. Tạo sản phẩm mới (có upload ảnh)
```
POST http://localhost:8080/api/products
Content-Type: multipart/form-data

Form Data:
- name (required): Tên sản phẩm
- price (required): Giá sản phẩm
- description: Mô tả
- category: Danh mục
- brand: Thương hiệu
- stock: Số lượng (mặc định: 0)
- image: File ảnh
```

### 4. Cập nhật sản phẩm (có upload ảnh)
```
PUT http://localhost:8080/api/products/{id}
Content-Type: multipart/form-data

Form Data: (tất cả đều optional)
- name: Tên mới
- price: Giá mới
- description: Mô tả mới
- category: Danh mục mới
- brand: Thương hiệu mới
- stock: Số lượng mới
- image: Ảnh mới
```

### 5. Xóa sản phẩm
```
DELETE http://localhost:8080/api/products/{id}
```

### 6. Lọc theo danh mục
```
GET http://localhost:8080/api/products/category/{category}
```

### 7. Lọc theo thương hiệu
```
GET http://localhost:8080/api/products/brand/{brand}
```

### 8. Tìm kiếm theo tên
```
GET http://localhost:8080/api/products/search?name={searchTerm}
```

---

## Cài đặt SQL Server

### Tạo Database và User
```sql
-- Tạo database
CREATE DATABASE PhanMemDB;
GO

-- Tạo login và user
CREATE LOGIN hoai WITH PASSWORD = '123';
GO

USE PhanMemDB;
GO

CREATE USER hoai FOR LOGIN hoai;
GO

-- Cấp quyền
ALTER ROLE db_owner ADD MEMBER hoai;
GO
```

---

## Chạy ứng dụng

1. Đảm bảo SQL Server đang chạy
2. Đã tạo database PhanMemDB và user hoai
3. Chạy ứng dụng Spring Boot
4. Bảng `products` sẽ được tạo tự động

---

## Test API với Postman

### Tạo sản phẩm mới
1. Method: POST
2. URL: `http://localhost:8080/api/products`
3. Body → form-data:
   - name: iPhone 15 Pro Max
   - price: 29990000
   - description: Điện thoại cao cấp
   - category: Điện thoại
   - brand: Apple
   - stock: 50
   - image: [chọn file ảnh]

### Lấy danh sách sản phẩm
1. Method: GET
2. URL: `http://localhost:8080/api/products`

---

## Lưu ý
- Ảnh được lưu tại: `src/main/resources/static/uploads/products/`
- Kích thước tối đa: 10MB
- Ảnh cũ sẽ tự động xóa khi cập nhật hoặc xóa sản phẩm
- Truy cập ảnh: `http://localhost:8080/uploads/products/{filename}`
