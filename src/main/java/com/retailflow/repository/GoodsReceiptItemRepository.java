package com.retailflow.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.retailflow.entity.GoodsReceiptItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GoodsReceiptItemRepository extends JpaRepository<GoodsReceiptItem, Long> {

	List<GoodsReceiptItem> findByGoodsReceiptId(Long goodsReceiptId);

	@Query("SELECT COALESCE(SUM(item.receivedQuantity), 0) " + "FROM GoodsReceiptItem item "
			+ "WHERE item.goodsReceipt.purchaseOrder.id = :poId " + "AND item.product.id = :productId "
			+ "AND item.goodsReceipt.status = 'APPROVED'")
	Long getApprovedReceivedQuantity(@Param("poId") Long purchaseOrderId, @Param("productId") Long productId);

	List<GoodsReceiptItem> findByGoodsReceiptIdAndProductId(Long goodsReceiptId, Long productId);

}
