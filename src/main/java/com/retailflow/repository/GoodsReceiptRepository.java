package com.retailflow.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.retailflow.entity.GoodsReceipt;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {

}
