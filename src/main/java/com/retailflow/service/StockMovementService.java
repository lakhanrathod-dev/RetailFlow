package com.retailflow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.retailflow.entity.Product;
import com.retailflow.entity.StockMovement;
import com.retailflow.repository.StockMovementRepository;

@Service
public class StockMovementService {

	@Autowired
	private StockMovementRepository stockMovementRepository;

	// Get all stock movements
	public List<StockMovement> getAllStockMovements() {
		return stockMovementRepository.findAll();
	}

	// Get stock movements by product ID
	public List<StockMovement> getStockMovementsByProductId(Long productId) {
		return stockMovementRepository.findByProductId(productId);
	}

	// Record a stock movement
	public StockMovement recordStockMovement(Product product, String movementType, int quantity, int balanceAfter,
			String referenceType, Long referenceId, String remarks) {

		StockMovement movement = new StockMovement();

		movement.setProduct(product);
		movement.setMovementType(movementType);
		movement.setQuantity(quantity);
		movement.setBalanceAfter(balanceAfter);
		movement.setReferenceType(referenceType);
		movement.setReferenceId(referenceId);
		movement.setMovementDate(LocalDateTime.now());
		movement.setRemarks(remarks);

		return stockMovementRepository.save(movement);
	}
}