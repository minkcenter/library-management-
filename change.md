
# Project Changelog

## Branch: feature/book-id-primary-key

### Book Management
- [x] Chuyển khóa chính của Book từ ISBN sang bookId (Long).
- [x] Tự động sinh bookId bằng IDENTITY.
- [x] Đảm bảo ISBN không bị trùng lặp.
- [x] Tìm sách theo bookId.
- [x] Thêm sách mới.
- [x] Cập nhật toàn bộ thông tin sách bằng PUT.
- [x] Cập nhật một phần thông tin sách bằng PATCH.
- [x] Xóa sách theo bookId.
- [x] Tìm kiếm sách theo title, author, publishYear và publisher.

### Notes
- ISBN không còn là Primary Key.
- Các thao tác tìm, sửa, xóa sử dụng bookId.
- BookRepository sử dụng JpaRepository<Book, Long>.
