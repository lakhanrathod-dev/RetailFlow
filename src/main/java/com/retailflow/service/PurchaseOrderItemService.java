package com.retailflow.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.retailflow.entity.Product;
import com.retailflow.entity.PurchaseOrder;
import com.retailflow.entity.PurchaseOrderItem;
import com.retailflow.repository.ProductRepository;
import com.retailflow.repository.PurchaseOrderItemRepository;
import com.retailflow.repository.PurchaseOrderRepository;

@Service
public class PurchaseOrderItemService {

	@Autowired
	private PurchaseOrderItemRepository purchaseOrderItemRepository;
	@Autowired
	private PurchaseOrderRepository purchaseOrderRepository;
	@Autowired
	private ProductRepository productRepository;

	public List<PurchaseOrderItem> getAllPurchaseOrderItems() {
		return purchaseOrderItemRepository.findAll();
	}

	@Transactional
	public PurchaseOrderItem addPurchaseOrderItem(PurchaseOrderItem item) {

		if (item.getQuantity() <= 0) {
			throw new RuntimeException("Quantity must be greater than zero");
		}
		if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new RuntimeException("Unit price must be greater than zero");
		}
		// Check whether Purchase Order exists
		PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(item.getPurchaseOrder().getId())
				.orElseThrow(() -> new RuntimeException("Purchase Order not found"));
		// Check whether Product exists
		Product product = productRepository.findById(item.getProduct().getId())
				.orElseThrow(() -> new RuntimeException("Product not found"));
		// Calculate subtotal
		BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
		// Set the verified relationships

		item.setPurchaseOrder(purchaseOrder);
		item.setProduct(product);
		// Set automatically calculated subtotal
		item.setSubtotal(subtotal);
		// Save item in database
		PurchaseOrderItem savedItem = purchaseOrderItemRepository.save(item);
		// Automatically update purchase order total
		updatePurchaseOrderTotal(purchaseOrder.getId());
		return savedItem;

	}

	@Transactional
	public PurchaseOrderItem updatePurchaseOrderItem(Long id, PurchaseOrderItem updatedItem) {

		// Find existing purchase order item
		PurchaseOrderItem existingItem = purchaseOrderItemRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Purchase Order Item not found"));
		// Validate quantity
		if (updatedItem.getQuantity() <= 0) {
			throw new RuntimeException("Quantity must be greater than zero");
		}
		// Validate unit price
		if (updatedItem.getUnitPrice() == null || updatedItem.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new RuntimeException("Unit price must be greater than zero");
		}
		// Calculate new subtotal
		BigDecimal subtotal = updatedItem.getUnitPrice().multiply(BigDecimal.valueOf(updatedItem.getQuantity()));
		// Update item details
		existingItem.setQuantity(updatedItem.getQuantity());
		existingItem.setUnitPrice(updatedItem.getUnitPrice());
		existingItem.setSubtotal(subtotal);

		// Save updated item
		PurchaseOrderItem savedItem = purchaseOrderItemRepository.save(existingItem);

		// Recalculate purchase order total
		updatePurchaseOrderTotal(existingItem.getPurchaseOrder().getId());

		return savedItem;
	}

	public void updatePurchaseOrderTotal(Long purchaseOrderId) {
		List<PurchaseOrderItem> items = purchaseOrderItemRepository.findByPurchaseOrderId(purchaseOrderId);
		BigDecimal total = BigDecimal.ZERO;
		for (PurchaseOrderItem item : items) {
			total = total.add(item.getSubtotal());
		}
		PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(purchaseOrderId)
				.orElseThrow(() -> new RuntimeException("Purchase Order not found"));
		purchaseOrder.setTotalAmount(total);
		purchaseOrderRepository.save(purchaseOrder);
	}

	@Transactional
	public void deletePurchaseOrderItem(Long id) {

		// Find existing purchase order item
		PurchaseOrderItem existingItem = purchaseOrderItemRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Purchase Order Item not found"));

		// Get purchase order ID before deleting item
		Long purchaseOrderId = existingItem.getPurchaseOrder().getId();

		// Delete purchase order item
		purchaseOrderItemRepository.delete(existingItem);

		// Recalculate purchase order total
		updatePurchaseOrderTotal(purchaseOrderId);
	}

}