package com.retailflow.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.retailflow.entity.GoodsReceipt;
import com.retailflow.repository.GoodsReceiptRepository;

import com.retailflow.entity.PurchaseOrder;
import com.retailflow.repository.PurchaseOrderRepository;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import com.retailflow.entity.GoodsReceiptItem;
import com.retailflow.entity.PurchaseOrderItem;
import com.retailflow.repository.GoodsReceiptItemRepository;
import com.retailflow.repository.PurchaseOrderItemRepository;
import com.retailflow.entity.Inventory;

@Service
public class GoodsReceiptService {

	@Autowired
	private GoodsReceiptRepository goodsReceiptRepository;
	@Autowired
	private PurchaseOrderRepository purchaseOrderRepository;
	@Autowired
	private GoodsReceiptItemRepository goodsReceiptItemRepository;
	@Autowired
	private PurchaseOrderItemRepository purchaseOrderItemRepository;
	@Autowired
	private InventoryService inventoryService;
	@Autowired
	private StockMovementService stockMovementService;

	public List<GoodsReceipt> getAllGoodsReceipts() {
		return goodsReceiptRepository.findAll();
	}

	public GoodsReceipt createGoodsReceipt(GoodsReceipt goodsReceipt) {

		// Check whether Purchase Order exists
		PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(goodsReceipt.getPurchaseOrder().getId())
				.orElseThrow(() -> new RuntimeException("Purchase Order not found"));

		// Set verified Purchase Order
		goodsReceipt.setPurchaseOrder(purchaseOrder);

		// Set initial status
		goodsReceipt.setStatus("DRAFT");

		// Save GRN
		return goodsReceiptRepository.save(goodsReceipt);
	}

	@Transactional
	public GoodsReceipt approveGoodsReceipt(Long grnId) {
		// Step 1: Find the GRN
		GoodsReceipt goodsReceipt = goodsReceiptRepository.findById(grnId)
				.orElseThrow(() -> new RuntimeException("Goods Receipt not found"));
		// Step 2: Check GRN status
		if (!"DRAFT".equals(goodsReceipt.getStatus())) {
			throw new RuntimeException("Only DRAFT GRN can be approved");
		}
		// Step 3: Get all items in this GRN
		List<GoodsReceiptItem> receiptItems = goodsReceiptItemRepository.findByGoodsReceiptId(grnId);
		if (receiptItems.isEmpty()) {
			throw new RuntimeException("Cannot approve GRN without items");
		}
		// Step 4: Get Purchase Order details
		Long purchaseOrderId = goodsReceipt.getPurchaseOrder().getId();
		List<PurchaseOrderItem> orderItems = purchaseOrderItemRepository.findByPurchaseOrderId(purchaseOrderId);
		// Step 5: Validate received quantities
		for (GoodsReceiptItem receiptItem : receiptItems) {
			Long productId = receiptItem.getProduct().getId();
			int orderedQuantity = orderItems.stream()
					.filter(orderItem -> orderItem.getProduct().getId().equals(productId))
					.mapToInt(PurchaseOrderItem::getQuantity).sum();
			Long alreadyReceived = goodsReceiptItemRepository.getApprovedReceivedQuantity(purchaseOrderId, productId);
			int currentGrnQuantity = receiptItems.stream().filter(item -> item.getProduct().getId().equals(productId))
					.mapToInt(GoodsReceiptItem::getReceivedQuantity).sum();
			if (orderedQuantity == 0) {
				throw new RuntimeException("Product is not part of this Purchase Order");
			}
			if (alreadyReceived.intValue() + currentGrnQuantity > orderedQuantity) {
				throw new RuntimeException("Received quantity exceeds ordered quantity");
			}
		}
		// Step 6: Increase inventory and record stock movement
		for (GoodsReceiptItem receiptItem : receiptItems) {

			Inventory inventory = inventoryService.increaseStock(receiptItem.getProduct(),
					receiptItem.getReceivedQuantity());

			stockMovementService.recordStockMovement(receiptItem.getProduct(), "IN", receiptItem.getReceivedQuantity(),
					inventory.getAvailableQuantity(), "GRN", goodsReceipt.getId(),
					"Stock received through GRN: " + goodsReceipt.getGrnNumber());
		}
		// Step 7: Calculate Purchase Order status
		Set<Long> productIds = orderItems.stream().map(orderItem -> orderItem.getProduct().getId())
				.collect(Collectors.toSet());
		boolean allItemsReceived = true;
		for (Long productId : productIds) {
			int orderedQuantity = orderItems.stream()
					.filter(orderItem -> orderItem.getProduct().getId().equals(productId))
					.mapToInt(PurchaseOrderItem::getQuantity).sum();
			Long previouslyReceived = goodsReceiptItemRepository.getApprovedReceivedQuantity(purchaseOrderId,
					productId);
			int currentReceived = receiptItems.stream().filter(item -> item.getProduct().getId().equals(productId))
					.mapToInt(GoodsReceiptItem::getReceivedQuantity).sum();
			if (previouslyReceived.intValue() + currentReceived < orderedQuantity) {
				allItemsReceived = false;
				break;
			}
		}
		if (allItemsReceived) {
			goodsReceipt.getPurchaseOrder().setStatus("COMPLETED");
		} else {
			goodsReceipt.getPurchaseOrder().setStatus("PARTIALLY_RECEIVED");
		}
		purchaseOrderRepository.save(goodsReceipt.getPurchaseOrder());
		// Step 8: Approve the GRN
		goodsReceipt.setStatus("APPROVED");
		goodsReceiptRepository.save(goodsReceipt);
		return goodsReceipt;
	}
}
