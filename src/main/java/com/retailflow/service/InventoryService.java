package com.retailflow.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.retailflow.entity.Inventory;
import com.retailflow.entity.Product;
import com.retailflow.repository.InventoryRepository;

@Service
public class InventoryService {

	@Autowired
	private InventoryRepository inventoryRepository;

	@Autowired
	private StockMovementService stockMovementService;

	// Get all inventory records
	public List<Inventory> getAllInventory() {
		return inventoryRepository.findAll();
	}
	// Get inventory by product ID
	public Inventory getInventoryByProductId(Long productId) {
		return inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new RuntimeException("Inventory not found"));
	}
	// Increase stock after GRN approval
	@Transactional
	public Inventory increaseStock(Product product, int quantity) {
		Inventory inventory = inventoryRepository.findByProductId(product.getId()).orElseGet(() -> {
			Inventory newInventory = new Inventory();
			newInventory.setProduct(product);
			newInventory.setAvailableQuantity(0);
			newInventory.setReorderLevel(product.getReorderLevel());
			return newInventory;
		});
		inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);
		return inventoryRepository.save(inventory);
	}

	public List<Inventory> getLowStockProducts() {
		return inventoryRepository.findLowStockProducts();
	}
	// Decrease stock and record OUT movement
	@Transactional
	public Inventory decreaseStock(Long productId, int quantity) {

		// Step 1: Validate quantity
		if (quantity <= 0) {
			throw new RuntimeException("Quantity must be greater than zero");
		}

		// Step 2: Find inventory
		Inventory inventory = inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new RuntimeException("Inventory not found"));

		// Step 3: Check available stock
		if (inventory.getAvailableQuantity() < quantity) {
			throw new RuntimeException("Insufficient stock available");
		}

		// Step 4: Decrease available quantity
		inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);

		// Step 5: Save updated inventory
		Inventory savedInventory = inventoryRepository.save(inventory);

		// Step 6: Record stock movement
		stockMovementService.recordStockMovement(inventory.getProduct(), "OUT", quantity,
				savedInventory.getAvailableQuantity(), "MANUAL", null, "Stock reduced manually");

		return savedInventory;
	}
}
