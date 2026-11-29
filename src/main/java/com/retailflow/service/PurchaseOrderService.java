package com.retailflow.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.retailflow.entity.PurchaseOrder;
import com.retailflow.entity.Supplier;
import com.retailflow.repository.PurchaseOrderRepository;
import com.retailflow.repository.SupplierRepository;

@Service
public class PurchaseOrderService {

	@Autowired
	private PurchaseOrderRepository purchaseOrderRepository; 
	@Autowired
	private SupplierRepository supplierRepository;

	public PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder) {

		Supplier supplier = supplierRepository.findById(purchaseOrder.getSupplier().getId())
				.orElseThrow(() -> new RuntimeException("Supplier not found"));

		purchaseOrder.setSupplier(supplier);
		return purchaseOrderRepository.save(purchaseOrder);
	}

	public List<PurchaseOrder> getAllPurchaseOrders() {
		return purchaseOrderRepository.findAll();
	}
	public PurchaseOrder getPurchaseOrderById(Long id) {

	    return purchaseOrderRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Purchase Order not found"));
	}
	public PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrder updatedOrder) {

	    PurchaseOrder existingOrder = getPurchaseOrderById(id);

	    existingOrder.setPoNumber(updatedOrder.getPoNumber());
	    existingOrder.setOrderDate(updatedOrder.getOrderDate());
	    existingOrder.setTotalAmount(updatedOrder.getTotalAmount());
	    existingOrder.setStatus(updatedOrder.getStatus());

	    return purchaseOrderRepository.save(existingOrder);
	}
}