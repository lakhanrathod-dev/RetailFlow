package com.retailflow.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.retailflow.entity.Product;
import com.retailflow.entity.SalesOrder;
import com.retailflow.entity.SalesOrderItem;

import com.retailflow.repository.ProductRepository;
import com.retailflow.repository.SalesOrderRepository;
import com.retailflow.repository.SalesOrderItemRepository;

@Service
public class SalesOrderItemService {

	@Autowired
	private SalesOrderItemRepository salesOrderItemRepository;
	@Autowired
	private SalesOrderRepository salesOrderRepository;
	@Autowired
	private ProductRepository productRepository;

	// Add Sales Order Item
	@Transactional
	public SalesOrderItem addSalesOrderItem(SalesOrderItem item) {

		// Validate quantity
		if (item.getQuantity() <= 0) {
			throw new RuntimeException("Quantity must be greater than zero");
		}

		// Find Sales Order
		SalesOrder salesOrder = salesOrderRepository.findById(item.getSalesOrder().getId())
				.orElseThrow(() -> new RuntimeException("Sales Order not found"));

		// Find Product
		Product product = productRepository.findById(item.getProduct().getId())
				.orElseThrow(() -> new RuntimeException("Product not found"));

		// Get price from database
		BigDecimal unitPrice = product.getUnitPrice();

		// Calculate subtotal
		BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

		// Set verified relationships and calculated values
		item.setSalesOrder(salesOrder);
		item.setProduct(product);
		item.setUnitPrice(unitPrice);
		item.setSubtotal(subtotal);

		// Save Sales Order Item
		SalesOrderItem savedItem = salesOrderItemRepository.save(item);

		// Update Sales Order total
		updateSalesOrderTotal(salesOrder.getId());

		return savedItem;
	}

	// Calculate Sales Order Total
	private void updateSalesOrderTotal(Long salesOrderId) {

		List<SalesOrderItem> items = salesOrderItemRepository.findBySalesOrderId(salesOrderId);

		BigDecimal total = BigDecimal.ZERO;

		for (SalesOrderItem item : items) {
			total = total.add(item.getSubtotal());
		}

		SalesOrder salesOrder = salesOrderRepository.findById(salesOrderId)
				.orElseThrow(() -> new RuntimeException("Sales Order not found"));

		salesOrder.setTotalAmount(total);

		salesOrderRepository.save(salesOrder);
	}

	// Get All Sales Order Items
	public List<SalesOrderItem> getAllSalesOrderItems() {
		return salesOrderItemRepository.findAll();
	}

	// Get Items By Sales Order ID
	public List<SalesOrderItem> getItemsBySalesOrderId(Long salesOrderId) {

		if (!salesOrderRepository.existsById(salesOrderId)) {
			throw new RuntimeException("Sales Order not found");
		}
		return salesOrderItemRepository.findBySalesOrderId(salesOrderId);
	}
}
