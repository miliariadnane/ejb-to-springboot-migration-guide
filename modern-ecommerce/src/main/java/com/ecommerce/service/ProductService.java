package com.ecommerce.service;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductDTO createProduct(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setSku(dto.sku());
        product.setPrice(dto.price());
        product.setCategory(dto.category());
        product.setStockQuantity(dto.stockQuantity() != null ? dto.stockQuantity() : 0);
        product.setImageUrl(dto.imageUrl());
        product.setActive(dto.active() == null || Boolean.TRUE.equals(dto.active()));

        product = productRepository.save(product);
        return toDTO(product);
    }

    public ProductDTO updateProduct(Long productId, ProductDTO dto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setCategory(dto.category());
        product.setStockQuantity(dto.stockQuantity());
        product.setImageUrl(dto.imageUrl());
        product.setActive(dto.active() == null || Boolean.TRUE.equals(dto.active()));

        product = productRepository.save(product);
        return toDTO(product);
    }

    public void updateInventory(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        product.setStockQuantity(quantity);
        productRepository.save(product);
    }

    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        product.decreaseStock(quantity);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public ProductDTO findProductById(Long id) {
        return productRepository.findById(id)
                .map(ProductService::toDTO)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> findProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(ProductService::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProducts() {
        return productRepository.findAvailableProducts().stream()
                .map(ProductService::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductService::toDTO)
                .toList();
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    private static ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getCategory(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getActive()
        );
    }
}
