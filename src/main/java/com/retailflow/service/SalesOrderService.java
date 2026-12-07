
package com.retailflow.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.retailflow.entity.Customer;
import com.retailflow.entity.SalesOrder;
import com.retailflow.repository.CustomerRepository;
import com.retailflow.repository.SalesOrderRepository;

@Service
public class SalesOrderService {

	@Autowired
	private SalesOrderRepository salesOrderRepository;

	@Autowired
	private CustomerRepository customerRepository;

	// Create Sales Order
	public SalesOrder createSalesOrder(SalesOrder salesOrder) {

		Customer customer = customerRepository.findById(salesOrder.getCustomer().getId())
				.orElseThrow(() -> new RuntimeException("Customer not found"));

		salesOrder.setCustomer(customer);

		salesOrder.setStatus("CREATED");

		return salesOrderRepository.save(salesOrder);
	}

	// Get All Sales Orders
	public List<SalesOrder> getAllSalesOrders() {
		return salesOrderRepository.findAll();
	}

	// Get Sales Order By ID
	public SalesOrder getSalesOrderById(Long id) {
		return salesOrderRepository.findById(id).orElseThrow(() -> new RuntimeException("Sales Order not found"));
	}
}
