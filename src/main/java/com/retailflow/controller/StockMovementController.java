package com.retailflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.retailflow.entity.StockMovement;
import com.retailflow.service.StockMovementService;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {

	@Autowired
	private StockMovementService stockMovementService;

	// Get all stock movements
	@GetMapping
	public List<StockMovement> getAllStockMovements() {

		return stockMovementService.getAllStockMovements();
	}

	// Get stock movements by product ID
	@GetMapping("/product/{productId}")
	public List<StockMovement> getStockMovementsByProductId(@PathVariable Long productId) {

		return stockMovementService.getStockMovementsByProductId(productId);
	}
}