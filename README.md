# BT02 - Phân tích lỗi ProductService

## 3 lỗi logic trong `updateStock`:

### Lỗi 1: Không gọi `save()`
```java
product.setStockQuantity(newStock);
// productRepository.save(product);  // BỊ THIẾU
```
→ Thay đổi tồn kho không được ghi vào database.

### Lỗi 2: Throw sai loại exception
```java
throw new IllegalStateException(...);  // Nên là IllegalArgumentException
```
→ `IllegalStateException` dùng cho trạng thái object không hợp lệ. Lỗi nghiệp vụ (stock âm) nên là `IllegalArgumentException`.

### Lỗi 3: Sửa `IllegalStateException` → `IllegalArgumentException`
Test mock verify `never().save()` trong trường hợp lỗi cần kiểm tra exception type chính xác.
