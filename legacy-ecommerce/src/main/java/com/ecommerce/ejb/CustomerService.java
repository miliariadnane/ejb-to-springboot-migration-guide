package com.ecommerce.ejb;
import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.dto.CustomerDTO;
import com.ecommerce.entity.Customer;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class CustomerService {

    @EJB
    private CustomerDAO customerDAO;

    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        if (customerDAO.emailExists(customerDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + customerDTO.getEmail());
        }
        Customer customer = new Customer();
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());
        customer.setCity(customerDTO.getCity());
        customer.setCountry(customerDTO.getCountry());
        customer.setPostalCode(customerDTO.getPostalCode());
        customer = customerDAO.create(customer);
        return toDTO(customer);
    }

    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        if (!customer.getEmail().equals(customerDTO.getEmail()) &&
            customerDAO.emailExists(customerDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + customerDTO.getEmail());
        }
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setEmail(customerDTO.getEmail());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());
        customer.setCity(customerDTO.getCity());
        customer.setCountry(customerDTO.getCountry());
        customer.setPostalCode(customerDTO.getPostalCode());
        customer = customerDAO.update(customer);
        return toDTO(customer);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CustomerDTO findCustomerById(Long id) {
        return customerDAO.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CustomerDTO findCustomerByEmail(String email) {
        return customerDAO.findByEmail(email)
                .map(this::toDTO)
                .orElse(null);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<CustomerDTO> getAllCustomers() {
        return customerDAO.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public void deleteCustomer(Long id) {
        customerDAO.deleteById(id);
    }

    private CustomerDTO toDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setCity(customer.getCity());
        dto.setCountry(customer.getCountry());
        dto.setPostalCode(customer.getPostalCode());
        return dto;
    }
}
