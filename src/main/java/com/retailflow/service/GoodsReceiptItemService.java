package com.retailflow.service;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.retailflow.entity.GoodsReceiptItem;
import com.retailflow.repository.GoodsReceiptItemRepository;
import com.retailflow.entity.GoodsReceipt;
import com.retailflow.entity.Product;
import com.retailflow.entity.PurchaseOrder;
import com.retailflow.entity.PurchaseOrderItem;
import com.retailflow.repository.GoodsReceiptRepository;
import com.retailflow.repository.ProductRepository;
import com.retailflow.repository.PurchaseOrderItemRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodsReceiptItemService {

	@Autowired
	private GoodsReceiptItemRepository goodsReceiptItemRepository;
	@Autowired
	private GoodsReceiptRepository goodsReceiptRepository;
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private PurchaseOrderItemRepository purchaseOrderItemRepository;

	public List<GoodsReceiptItem> getAllGoodsReceiptItems() {
		return goodsReceiptItemRepository.findAll();
	}

	@Transactional
	public GoodsReceiptItem addGoodsReceiptItem(GoodsReceiptItem item) {

		// Validate received quantity
		if (item.getReceivedQuantity() <= 0) {
			throw new RuntimeException("Received quantity must be greater than zero");
		}
		// Find GRN
		GoodsReceipt goodsReceipt = goodsReceiptRepository.findById(item.getGoodsReceipt().getId())
				.orElseThrow(() -> new RuntimeException("Goods Receipt not found"));
		// Allow adding items only to DRAFT GRN
		if (!"DRAFT".equals(goodsReceipt.getStatus())) {
			throw new RuntimeException("Items can only be added to a DRAFT GRN");
		}
		// Find product
		Product product = productRepository.findById(item.getProduct().getId())
				.orElseThrow(() -> new RuntimeException("Product not found"));
		// Find purchase order
		PurchaseOrder purchaseOrder = goodsReceipt.getPurchaseOrder();
		// Check whether product exists in this purchase order
		List<PurchaseOrderItem> orderItems = purchaseOrderItemRepository.findByPurchaseOrderId(purchaseOrder.getId());
		int orderedQuantity = orderItems.stream()
				.filter(orderItem -> orderItem.getProduct().getId().equals(product.getId()))
				.mapToInt(PurchaseOrderItem::getQuantity).sum();
		if (orderedQuantity == 0) {
			throw new RuntimeException("Product is not part of this Purchase Order");
		}
		// Get already approved received quantity
		Long receivedQuantity = goodsReceiptItemRepository.getApprovedReceivedQuantity(purchaseOrder.getId(),
				product.getId());

		// Get quantity already entered in this DRAFT GRN
		List<GoodsReceiptItem> existingItems =
		        goodsReceiptItemRepository
		                .findByGoodsReceiptIdAndProductId(
		                        goodsReceipt.getId(), product.getId());

		int draftQuantity = existingItems.stream()
		        .mapToInt(GoodsReceiptItem::getReceivedQuantity)
		        .sum();

		// Calculate remaining quantity after existing draft entries
		int remainingQuantity =
		        orderedQuantity - receivedQuantity.intValue() - draftQuantity;

		if (item.getReceivedQuantity() > remainingQuantity) {
			throw new RuntimeException("Received quantity exceeds remaining ordered quantity");
		}
		// Set verified relationships
		item.setGoodsReceipt(goodsReceipt);
		item.setProduct(product);
		// Save GRN item
		return goodsReceiptItemRepository.save(item);
	}
}
