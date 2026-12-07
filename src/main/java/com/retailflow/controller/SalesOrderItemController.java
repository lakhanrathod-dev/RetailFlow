
package com.retailflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.retailflow.entity.SalesOrderItem;
import com.retailflow.service.SalesOrderItemService;

@RestController
@RequestMapping("/api/sales-order-items")
public class SalesOrderItemController {

	@Autowired
	private SalesOrderItemService salesOrderItemService;

	// Add Sales Order Item
	@PostMapping
	public SalesOrderItem addSalesOrderItem(@RequestBody SalesOrderItem item) {

		return salesOrderItemService.addSalesOrderItem(item);
	}

	// Get All Sales Order Items
	@GetMapping
	public List<SalesOrderItem> getAllSalesOrderItems() {

		return salesOrderItemService.getAllSalesOrderItems();
	}

	// Get Items By Sales Order ID
	@GetMapping("/sales-order/{salesOrderId}")
	public List<SalesOrderItem> getItemsBySalesOrderId(@PathVariable Long salesOrderId) {

		return salesOrderItemService.getItemsBySalesOrderId(salesOrderId);
	}
}
