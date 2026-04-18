package com.harry.webcustomer.repository;

import com.harry.webcustomer.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByEmail(String email);

    List<Customer> findByNameContainingIgnoreCaseOrCompanyContainingIgnoreCase(String name, String company);
}
