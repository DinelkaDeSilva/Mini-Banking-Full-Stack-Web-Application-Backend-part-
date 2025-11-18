package com.example.minibanking.service;



import com.example.minibanking.entity.Customer;
import com.example.minibanking.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomers(String search) {
        if (search == null || search.trim().isEmpty()) {
            return getAllCustomers();
        }
        return customerRepository.findByFullNameOrNicPassportContainingIgnoreCase(search.trim());
    }

    public Customer saveCustomer(Customer customer) {

        if (customerRepository.existsByNicPassport(customer.getNicPassport())) {
            throw new RuntimeException("Customer with this NIC/Passport already exists");
        }


        if (customerRepository.existsByEmailAddress(customer.getEmailAddress())) {
            throw new RuntimeException("Customer with this email already exists");
        }

        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));


        if (!customer.getNicPassport().equals(customerDetails.getNicPassport()) &&
                customerRepository.existsByNicPassport(customerDetails.getNicPassport())) {
            throw new RuntimeException("Customer with this NIC/Passport already exists");
        }


        if (!customer.getEmailAddress().equals(customerDetails.getEmailAddress()) &&
                customerRepository.existsByEmailAddress(customerDetails.getEmailAddress())) {
            throw new RuntimeException("Customer with this email already exists");
        }

        customer.setFullName(customerDetails.getFullName());
        customer.setNicPassport(customerDetails.getNicPassport());
        customer.setDateOfBirth(customerDetails.getDateOfBirth());
        customer.setAddress(customerDetails.getAddress());
        customer.setMobileNumber(customerDetails.getMobileNumber());
        customer.setEmailAddress(customerDetails.getEmailAddress());

        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }
}