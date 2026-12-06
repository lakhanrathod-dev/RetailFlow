package com.retailflow.service;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.retailflow.entity.Customer;
import com.retailflow.repository.CustomerRepository;

@Service
public class CustomerService {

	@Autowired
	private CustomerRepository customerRepository;

	// Add Customer
	public Customer addCustomer(Customer customer) {
		return customerRepository.save(customer);
	}

	// Get All Customers
	public List<Customer> getAllCustomers() {
		return customerRepository.findAll();
	}

	// Get Customer By ID
	public Customer getCustomerById(Long id) {
		return customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found"));
	}

	// Update Customer
	public Customer updateCustomer(Long id, Customer updatedCustomer) {

		Customer existingCustomer = getCustomerById(id);

		existingCustomer.setCustomerName(updatedCustomer.getCustomerName());
		existingCustomer.setEmail(updatedCustomer.getEmail());
		existingCustomer.setPhone(updatedCustomer.getPhone());
		existingCustomer.setAddress(updatedCustomer.getAddress());
		existingCustomer.setCity(updatedCustomer.getCity());

		return customerRepository.save(existingCustomer);
	}
}
