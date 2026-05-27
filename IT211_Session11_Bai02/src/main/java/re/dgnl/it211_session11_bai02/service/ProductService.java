package re.dgnl.it211_session11_bai02.service;

import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int updateStock(String productId, int quantityChange) {
        // 1. Kiểm tra sản phẩm có tồn tại trong hệ thống hay không
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }

        Product product = productOpt.get();
        int currentStock = product.getStockQuantity();
        int newStock = currentStock + quantityChange;

        // 2. Kiểm tra quy tắc nghiệp vụ: Không cho phép tồn kho âm
        if (newStock < 0) {
            throw new IllegalArgumentException("Resulting stock would be negative");
        }

        product.setStockQuantity(newStock);

        // 3. SỬA LỖI: Gọi hàm save để cập nhật thay đổi chắc chắn vào Database
        productRepository.save(product);

        return newStock;
    }

    // Định nghĩa cấu trúc inner class Product phục vụ bài học
    public static class Product {
        private String id;
        private int stockQuantity;

        public Product(String id, int stockQuantity) {
            this.id = id;
            this.stockQuantity = stockQuantity;
        }

        public String getId() { return id; }
        public int getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    }

    // Định nghĩa Interface Repository phục vụ bài học
    public interface ProductRepository {
        Optional<Product> findById(String id);
        Product save(Product product);
    }
}