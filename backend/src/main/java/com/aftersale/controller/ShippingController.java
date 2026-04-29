package com.aftersale.controller;

import com.aftersale.model.ShippingRecord;
import com.aftersale.service.ShippingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/shipping")
@CrossOrigin(origins = "*")
public class ShippingController {

    @Autowired
    private ShippingService shippingService;

    @GetMapping
    public ResponseEntity<List<ShippingRecord>> getAllShippingRecords() {
        return ResponseEntity.ok(shippingService.getAllShippingRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShippingRecord> getShippingRecordById(@PathVariable String id) {
        ShippingRecord record = shippingService.getShippingRecordById(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ShippingRecord> getShippingRecordByTrackingNumber(@PathVariable String trackingNumber) {
        ShippingRecord record = shippingService.getShippingRecordByTrackingNumber(trackingNumber);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ShippingRecord>> getShippingRecordsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(shippingService.getShippingRecordsByOrderId(orderId));
    }

    @GetMapping("/lost")
    public ResponseEntity<List<ShippingRecord>> getLostShipments() {
        return ResponseEntity.ok(shippingService.getLostShipments());
    }

    @GetMapping("/pending-compensation")
    public ResponseEntity<List<ShippingRecord>> getPendingCompensation() {
        return ResponseEntity.ok(shippingService.getPendingCompensation());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateShippingStatus(
            @PathVariable String id,
            @RequestParam String status) {
        try {
            ShippingRecord record = shippingService.updateShippingStatus(id, status);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/report-lost")
    public ResponseEntity<?> reportLost(
            @PathVariable String id,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) BigDecimal compensationAmount) {
        try {
            ShippingRecord record = shippingService.reportLost(id, reason, compensationAmount);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
