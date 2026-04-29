package com.aftersale.controller;

import com.aftersale.model.ExchangeRecord;
import com.aftersale.service.ExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exchanges")
@CrossOrigin(origins = "*")
public class ExchangeController {

    @Autowired
    private ExchangeService exchangeService;

    @GetMapping
    public ResponseEntity<List<ExchangeRecord>> getAllExchangeRecords() {
        return ResponseEntity.ok(exchangeService.getAllExchangeRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExchangeRecord> getExchangeRecordById(@PathVariable String id) {
        ExchangeRecord record = exchangeService.getExchangeRecordById(id);
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(record);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ExchangeRecord>> getExchangeRecordsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(exchangeService.getExchangeRecordsByOrderId(orderId));
    }

    @PostMapping("/process/{orderId}")
    public ResponseEntity<?> processExchange(
            @PathVariable String orderId,
            @RequestBody ExchangeService.ExchangeRequest request) {
        try {
            ExchangeRecord record = exchangeService.processExchange(orderId, request);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOldDeviceStatus(
            @PathVariable String id,
            @RequestParam String status) {
        try {
            ExchangeRecord record = exchangeService.updateOldDeviceStatus(id, status);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeExchange(@PathVariable String id) {
        try {
            ExchangeRecord record = exchangeService.completeExchange(id);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
