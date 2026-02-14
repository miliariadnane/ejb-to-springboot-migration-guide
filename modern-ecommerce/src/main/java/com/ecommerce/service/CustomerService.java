package com.ecommerce.service;

import com.ecommerce.dto.CustomerDTO;
import com.ecommerce.entity.Customer;
import com.ecommerce.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerDTO createCustomer(CustomerDTO dto) {
        if (customerRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already exists: " + dto.email());
        }

        Customer customer = new Customer();
        customer.setFirstName(dto.firstName());
        customer.setLastName(dto.lastName());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setAddress(dto.address());
        customer.setCity(dto.city());
        customer.setCountry(dto.country());
        customer.setPostalCode(dto.postalCode());

        customer = customerRepository.save(customer);
        return toDTO(customer);
    }

    public CustomerDTO updateCustomer(Long customerId, CustomerDTO dto) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));

        if (!customer.getEmail().equals(dto.email()) && customerRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already exists: " + dto.email());
        }

        customer.setFirstName(dto.firstName());
        customer.setLastName(dto.lastName());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setAddress(dto.address());
        customer.setCity(dto.city());
        customer.setCountry(dto.country());
        customer.setPostalCode(dto.postalCode());

        customer = customerRepository.save(customer);
        return toDTO(customer);
    }

    @Transactional(readOnly = true)
    public CustomerDTO findCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(CustomerService::toDTO)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public CustomerDTO findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(CustomerService::toDTO)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerService::toDTO)
                .toList();
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    private static CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCity(),
                customer.getCountry(),
                customer.getPostalCode()
        );
    }
}
