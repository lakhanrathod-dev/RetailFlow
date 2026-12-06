package com.retailflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.retailflow.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
