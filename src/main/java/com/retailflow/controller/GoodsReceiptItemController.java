package com.retailflow.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.retailflow.entity.GoodsReceiptItem;
import com.retailflow.service.GoodsReceiptItemService;

@RestController
@RequestMapping("/api/goods-receipt-items")
public class GoodsReceiptItemController {

    @Autowired
    private GoodsReceiptItemService goodsReceiptItemService;
    // Add GRN Item
    @PostMapping
    public GoodsReceiptItem addGoodsReceiptItem(
            @RequestBody GoodsReceiptItem item) {
        return goodsReceiptItemService.addGoodsReceiptItem(item);
    }
    // Get All GRN Items
    @GetMapping
    public List<GoodsReceiptItem> getAllGoodsReceiptItems() {
        return goodsReceiptItemService.getAllGoodsReceiptItems();
    }
}
