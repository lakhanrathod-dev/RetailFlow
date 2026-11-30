package com.retailflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.retailflow.entity.PurchaseOrderItem;
import com.retailflow.service.PurchaseOrderItemService;

@RestController
@RequestMapping("/api/purchase-order-items")
public class PurchaseOrderItemController {

	@Autowired
	private PurchaseOrderItemService purchaseOrderItemService;

	// Add Purchase Order Item
	@PostMapping
	public PurchaseOrderItem addPurchaseOrderItem(@RequestBody PurchaseOrderItem item) {

		return purchaseOrderItemService.addPurchaseOrderItem(item);
	}

	// Get All Purchase Order Items
	@GetMapping
	public List<PurchaseOrderItem> getAllPurchaseOrderItems() {

		return purchaseOrderItemService.getAllPurchaseOrderItems();
	}

	// Update Purchase Order Item
	@PutMapping("/{id}")
	public PurchaseOrderItem updatePurchaseOrderItem(@PathVariable Long id, @RequestBody PurchaseOrderItem item) {

		return purchaseOrderItemService.updatePurchaseOrderItem(id, item);
	}

	// Delete Purchase Order Item
	@DeleteMapping("/{id}")
	public String deletePurchaseOrderItem(@PathVariable Long id) {

		purchaseOrderItemService.deletePurchaseOrderItem(id);

		return "Purchase Order Item deleted successfully";
	}
}
