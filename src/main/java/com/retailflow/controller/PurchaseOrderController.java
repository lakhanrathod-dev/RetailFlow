package com.retailflow.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.retailflow.entity.PurchaseOrder;
import com.retailflow.service.PurchaseOrderService;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;
    
    @PostMapping
    public PurchaseOrder createPurchaseOrder(@RequestBody PurchaseOrder purchaseOrder) {

        return purchaseOrderService.createPurchaseOrder(purchaseOrder);
    }
    @GetMapping
    public List<PurchaseOrder> getAllPurchaseOrders() {

        return purchaseOrderService.getAllPurchaseOrders();
    }
    @GetMapping("/{id}")
    public PurchaseOrder getPurchaseOrderById(@PathVariable Long id) {

        return purchaseOrderService.getPurchaseOrderById(id);
    }
    @PutMapping("/{id}")
    public PurchaseOrder updatePurchaseOrder(
            @PathVariable Long id,
            @RequestBody PurchaseOrder updatedOrder) {

        return purchaseOrderService.updatePurchaseOrder(id, updatedOrder);
    } 
}