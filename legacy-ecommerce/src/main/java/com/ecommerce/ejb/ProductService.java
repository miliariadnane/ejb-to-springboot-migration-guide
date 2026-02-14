package com.ecommerce.ejb;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ProductService {

    @EJB
    private ProductDAO productDAO;

    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setSku(productDTO.getSku());
        product.setPrice(productDTO.getPrice());
        product.setCategory(productDTO.getCategory());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setImageUrl(productDTO.getImageUrl());
        product.setActive(productDTO.getActive());
        product = productDAO.create(product);
        return toDTO(product);
    }

    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setCategory(productDTO.getCategory());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setImageUrl(productDTO.getImageUrl());
        product.setActive(productDTO.getActive());
        product = productDAO.update(product);
        return toDTO(product);
    }

    public void updateInventory(Long productId, Integer quantity) {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        product.setStockQuantity(quantity);
        productDAO.update(product);
    }

    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        product.decreaseStock(quantity);
        productDAO.update(product);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public ProductDTO findProductById(Long id) {
        return productDAO.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ProductDTO> findProductsByCategory(String category) {
        return productDAO.findByCategory(category).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ProductDTO> getAvailableProducts() {
        return productDAO.findAvailable().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ProductDTO> getAllProducts() {
        return productDAO.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void deleteProduct(Long id) {
        productDAO.deleteById(id);
    }

    private ProductDTO toDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());
        dto.setCategory(product.getCategory());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setImageUrl(product.getImageUrl());
        dto.setActive(product.getActive());
        return dto;
    }
}
