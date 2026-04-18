package com.harry.webcustomer.service;

import com.harry.webcustomer.dto.CustomerRequest;
import com.harry.webcustomer.entity.Customer;
import com.harry.webcustomer.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getCustomers(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return customerRepository.findByNameContainingIgnoreCaseOrCompanyContainingIgnoreCase(keyword, keyword);
        }
        return customerRepository.findAll();
    }

    public Customer createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("该邮箱已存在，请换一个邮箱");
        }

        Customer customer = new Customer();
        applyRequest(customer, request);
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("客户不存在"));

        if (customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new IllegalArgumentException("该邮箱已存在，请换一个邮箱");
        }

        applyRequest(customer, request);
        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new EntityNotFoundException("客户不存在");
        }
        customerRepository.deleteById(id);
    }

    private void applyRequest(Customer customer, CustomerRequest request) {
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setCompany(request.getCompany());
        customer.setLevel(request.getLevel());
        customer.setRemark(request.getRemark());
    }
}
