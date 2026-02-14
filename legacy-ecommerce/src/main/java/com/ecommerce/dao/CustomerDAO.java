package com.ecommerce.dao;
import com.ecommerce.entity.Customer;
import javax.ejb.Stateless;
import java.util.List;
import java.util.Optional;
@Stateless
public class CustomerDAO extends GenericDAO<Customer, Long> {

    public CustomerDAO() {
        super(Customer.class);
    }

    public Optional<Customer> findByEmail(String email) {
        List<Customer> results = createNamedQuery("Customer.findByEmail")
                .setParameter("email", email)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean emailExists(String email) {
        return findByEmail(email).isPresent();
    }
}
