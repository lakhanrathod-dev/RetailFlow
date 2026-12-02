package com.retailflow.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.retailflow.entity.GoodsReceipt;
import com.retailflow.service.GoodsReceiptService;

@RestController
@RequestMapping("/api/goods-receipts")
public class GoodsReceiptController {

    @Autowired
    private GoodsReceiptService goodsReceiptService;
    // Create a new GRN
    @PostMapping
    public GoodsReceipt createGoodsReceipt(
            @RequestBody GoodsReceipt goodsReceipt) {
        return goodsReceiptService.createGoodsReceipt(goodsReceipt);
    }
    // Get all GRNs
    @GetMapping
    public List<GoodsReceipt> getAllGoodsReceipts() {
        return goodsReceiptService.getAllGoodsReceipts();
    }
    // Approve a GRN
    @PutMapping("/{id}/approve")
    public GoodsReceipt approveGoodsReceipt(
            @PathVariable Long id) {
        return goodsReceiptService.approveGoodsReceipt(id);
    }
}