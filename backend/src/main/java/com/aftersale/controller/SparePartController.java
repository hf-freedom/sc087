package com.aftersale.controller;

import com.aftersale.model.SparePart;
import com.aftersale.service.SparePartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spare-parts")
@CrossOrigin(origins = "*")
public class SparePartController {

    @Autowired
    private SparePartService sparePartService;

    @GetMapping
    public ResponseEntity<List<SparePart>> getAllSpareParts() {
        return ResponseEntity.ok(sparePartService.getAllSpareParts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SparePart> getSparePartById(@PathVariable String id) {
        SparePart part = sparePartService.getSparePartById(id);
        if (part == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(part);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<SparePart> getSparePartByCode(@PathVariable String code) {
        SparePart part = sparePartService.getSparePartByCode(code);
        if (part == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(part);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<SparePart>> getLowStockParts() {
        return ResponseEntity.ok(sparePartService.getLowStockParts());
    }

    @GetMapping("/purchase-suggestions")
    public ResponseEntity<List<SparePartService.PurchaseSuggestion>> getPurchaseSuggestions() {
        return ResponseEntity.ok(sparePartService.getPurchaseSuggestions());
    }

    @GetMapping("/transfer-suggestions")
    public ResponseEntity<List<SparePartService.TransferSuggestion>> getTransferSuggestions() {
        return ResponseEntity.ok(sparePartService.getTransferSuggestions());
    }

    @PostMapping
    public ResponseEntity<SparePart> createSparePart(@RequestBody SparePart part) {
        SparePart created = sparePartService.createSparePart(part);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SparePart> updateSparePart(@PathVariable String id, @RequestBody SparePart part) {
        SparePart updated = sparePartService.updateSparePart(id, part);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/allocate")
    public ResponseEntity<String> allocatePart(@PathVariable String id, @RequestParam int quantity) {
        boolean success = sparePartService.allocatePart(id, quantity);
        if (success) {
            return ResponseEntity.ok("分配成功");
        }
        return ResponseEntity.badRequest().body("库存不足");
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<String> returnPart(@PathVariable String id, @RequestParam int quantity) {
        sparePartService.returnPart(id, quantity);
        return ResponseEntity.ok("归还成功");
    }
}
