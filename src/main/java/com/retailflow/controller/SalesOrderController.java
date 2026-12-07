package com.retailflow.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.retailflow.entity.SalesOrder;
import com.retailflow.service.SalesOrderService;

@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {
	@Autowired
	private SalesOrderService salesOrderService;

	// Create Sales Order
	@PostMapping
	public SalesOrder createSalesOrder(@RequestBody SalesOrder salesOrder) {
		return salesOrderService.createSalesOrder(salesOrder);
	}

	// Get All Sales Orders
	@GetMapping
	public List<SalesOrder> getAllSalesOrders() {
		return salesOrderService.getAllSalesOrders();
	}

	// Get Sales Order By ID
	@GetMapping("/{id}")
	public SalesOrder getSalesOrderById(@PathVariable Long id) {
		return salesOrderService.getSalesOrderById(id);
	}
}