package com.ecommerce.dao;
import com.ecommerce.entity.Product;
import javax.ejb.Stateless;
import java.util.List;
@Stateless
public class ProductDAO extends GenericDAO<Product, Long> {

    public ProductDAO() {
        super(Product.class);
    }

    public List<Product> findByCategory(String category) {
        return createNamedQuery("Product.findByCategory")
                .setParameter("category", category)
                .getResultList();
    }

    public List<Product> findAvailable() {
        return executeNamedQuery("Product.findAvailable");
    }

    public Product findBySku(String sku) {
        return getEntityManager()
                .createQuery("SELECT p FROM Product p WHERE p.sku = :sku", Product.class)
                .setParameter("sku", sku)
                .getSingleResult();
    }
}
