# BÀI LÀM: KIỂM THỬ NGHIỆP VỤ QUẢN LÝ TỒN KHO SẢN PHẨM

## PHẦN 1: PHÂN TÍCH LOGIC CÁC LỖI TRONG MÃ NGUỒN CŨ

Dựa trên các quy tắc nghiệp vụ (Business Rules) được giao, phương thức `updateStock` trong lớp `ProductService` đang dính phải 2 lỗi logic nghiêm trọng khiến dữ liệu tồn kho bị sai lệch:

### 1. Lỗi quên lưu dữ liệu vào Cơ sở dữ liệu (Database Persistence Failure)
- **Quy tắc nghiệp vụ:** Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu.
- **Lỗi logic trong code cũ:** Đoạn code mới chỉ thay đổi trạng thái số lượng tồn kho trên đối tượng Java thuần (`product.setStockQuantity(newStock);`) mà hoàn toàn **quên gọi hàm `productRepository.save(product);`** ở cuối.
- **Hệ quả thực tế:** Khi API chạy xong, bộ nhớ tạm kết thúc luồng, dữ liệu thực tế dưới Database vẫn giữ nguyên như cũ, không hề thay đổi. Điều này khiến số lượng hàng hóa trên hệ thống bị sai lệch hoàn toàn so với thực tế trong kho.

### 2. Sử dụng sai loại Exception khi vi phạm nghiệp vụ (Business Exception Mismatch)
- **Quy tắc nghiệp vụ:** Không cho phép số lượng tồn kho sản phẩm xuống dưới 0.
- **Lỗi logic trong code cũ:** Khi `newStock < 0`, hệ thống ném ra lỗi `IllegalStateException`.
- **Hệ quả thực tế:** Trong lập trình, `IllegalStateException` thường dùng để chỉ trạng thái hệ thống không hợp lệ từ bên trong. Ở đây, việc người dùng truyền vào một lượng hàng trừ quá tay (dữ liệu đầu vào không hợp lệ) thì chuẩn mực cấu trúc xử lý phải ném ra lỗi **`IllegalArgumentException`** để các tầng Controller đón và trả về mã lỗi thích hợp (ví dụ: HTTP 400 Bad Request) cho Client biết họ truyền sai thông tin.