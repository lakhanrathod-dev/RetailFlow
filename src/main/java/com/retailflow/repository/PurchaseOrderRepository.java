package com.retailflow.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.retailflow.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

}