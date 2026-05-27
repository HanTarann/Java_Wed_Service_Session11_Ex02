package re.dgnl.it211_session11_bai02.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("Kịch bản 1: Thêm số lượng hợp lệ vào sản phẩm hiện có (Happy Path)")
    void testAddStockSuccess() {
        // Giả lập sản phẩm SP001 đang có 10 sản phẩm trong kho
        ProductService.Product mockProduct = new ProductService.Product("SP001", 10);
        when(productRepository.findById("SP001")).thenReturn(Optional.of(mockProduct));

        // Thực hiện nhập thêm 5 sản phẩm
        int updatedStock = productService.updateStock("SP001", 5);

        // Kiểm tra kết quả trả về bằng AssertJ
        assertThat(updatedStock).isEqualTo(15);
        assertThat(mockProduct.getStockQuantity()).isEqualTo(15);

        // Kiểm tra xem hàm save() đã được gọi để ghi nhận vào DB hay chưa
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("Kịch bản 2: Trừ số lượng hợp lệ từ sản phẩm hiện có (Happy Path)")
    void testDeductStockSuccess() {
        // Giả lập sản phẩm SP002 đang có 20 sản phẩm trong kho
        ProductService.Product mockProduct = new ProductService.Product("SP002", 20);
        when(productRepository.findById("SP002")).thenReturn(Optional.of(mockProduct));

        // Thực hiện xuất kho bán đi 8 sản phẩm
        int updatedStock = productService.updateStock("SP002", -8);

        assertThat(updatedStock).isEqualTo(12);
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("Kịch bản 3: Cố gắng trừ số lượng lớn hơn tồn kho hiện có (Unhappy Path)")
    void testDeductStockOverAvailableQuantity() {
        // Giả lập sản phẩm SP003 chỉ có 5 mặt hàng
        ProductService.Product mockProduct = new ProductService.Product("SP003", 5);
        when(productRepository.findById("SP003")).thenReturn(Optional.of(mockProduct));

        // Cố tình trừ đi 10 sản phẩm (khiến kho âm -5 -> Vi phạm nghiệp vụ)
        assertThatThrownBy(() -> productService.updateStock("SP003", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock would be negative");

        // Đảm bảo hệ thống KHÔNG ĐƯỢC gọi hàm save() xuống DB khi gặp lỗi
        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("Kịch bản 4: Cập nhật tồn kho cho sản phẩm không tồn tại (Unhappy Path)")
    void testUpdateStockProductNotFound() {
        // Giả lập tìm kiếm một ID bất kỳ không tồn tại trong DB (Trả về rỗng)
        when(productRepository.findById("SP999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("SP999", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found with ID: SP999");

        // Đảm bảo không có bất kỳ hành vi tương tác lưu dữ liệu nào được phép xảy ra
        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("Kịch bản 5: Đảm bảo kiểm tra phương thức save được gọi đúng hành vi sau khi chạy thành công")
    void testVerifySaveMethodIsCalledCorrectly() {
        ProductService.Product mockProduct = new ProductService.Product("SP005", 100);
        when(productRepository.findById("SP005")).thenReturn(Optional.of(mockProduct));

        productService.updateStock("SP005", -50);

        verify(productRepository, times(1)).save(mockProduct);
    }
}