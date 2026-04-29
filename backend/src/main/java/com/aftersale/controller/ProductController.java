package com.aftersale.controller;

import com.aftersale.model.Product;
import com.aftersale.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/serial/{serialNumber}")
    public ResponseEntity<Product> getProductBySerialNumber(@PathVariable String serialNumber) {
        Product product = productService.getProductBySerialNumber(serialNumber);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/check-warranty")
    public ResponseEntity<Map<String, Object>> checkWarranty(@RequestParam String serialNumber) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.getProductBySerialNumber(serialNumber);
        
        if (product == null) {
            result.put("valid", false);
            result.put("inWarranty", false);
            result.put("status", "产品不存在");
            result.put("message", "未找到该序列号的产品");
            return ResponseEntity.ok(result);
        }
        
        boolean inWarranty = productService.checkWarranty(serialNumber);
        String status = productService.getWarrantyStatus(serialNumber);
        
        result.put("valid", inWarranty);
        result.put("inWarranty", inWarranty);
        result.put("status", status);
        result.put("serialNumber", serialNumber);
        
        if (!inWarranty) {
            result.put("message", status);
        } else {
            result.put("message", "产品在保修期内");
        }
        
        Map<String, Object> productMap = new HashMap<>();
        productMap.put("id", product.getId());
        productMap.put("productName", product.getProductName());
        productMap.put("productModel", product.getProductModel());
        productMap.put("serialNumber", product.getSerialNumber());
        productMap.put("purchaseDate", product.getPurchaseDate() != null ? product.getPurchaseDate().toString() : null);
        productMap.put("warrantyStartDate", product.getWarrantyStartDate() != null ? product.getWarrantyStartDate().toString() : null);
        productMap.put("warrantyEndDate", product.getWarrantyEndDate() != null ? product.getWarrantyEndDate().toString() : null);
        productMap.put("warrantyPolicy", product.getWarrantyPolicy());
        result.put("product", productMap);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product created = productService.createProduct(product);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id, @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }
}
