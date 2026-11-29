package com.retailflow.service;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.retailflow.entity.Product;
import com.retailflow.repository.InventoryRepository;
import com.retailflow.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    // Constructor injection
    public ProductService(
            ProductRepository productRepository,
            InventoryRepository inventoryRepository) {

        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // Add product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Product not found with ID: " + id));
    }

    // Update product and synchronize inventory reorder level
    @Transactional
    public Product updateProduct(Long id, Product updatedProduct) {

        // Step 1: Find existing product
        Product existingProduct = getProductById(id);

        // Step 2: Update product details
        existingProduct.setProductName(updatedProduct.getProductName());
        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setUnitPrice(updatedProduct.getUnitPrice());
        existingProduct.setReorderLevel(updatedProduct.getReorderLevel());

        // Step 3: Save updated product
        Product savedProduct = productRepository.save(existingProduct);

        // Step 4: Find existing inventory record
        inventoryRepository.findByProductId(id)
                .ifPresent(inventory -> {

                    // Step 5: Synchronize reorder level
                    inventory.setReorderLevel(savedProduct.getReorderLevel());

                    inventoryRepository.save(inventory);
                });

        // Step 6: Return updated product
        return savedProduct;
    }
}
