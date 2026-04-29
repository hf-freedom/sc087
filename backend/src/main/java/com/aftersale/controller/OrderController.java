package com.aftersale.controller;

import com.aftersale.model.AftersaleOrder;
import com.aftersale.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<List<AftersaleOrder>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AftersaleOrder> getOrderById(@PathVariable String id) {
        AftersaleOrder order = orderService.getOrderById(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    @GetMapping("/order-no/{orderNo}")
    public ResponseEntity<AftersaleOrder> getOrderByOrderNo(@PathVariable String orderNo) {
        AftersaleOrder order = orderService.getOrderByOrderNo(orderNo);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<AftersaleOrder>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitOrder(@RequestBody AftersaleOrder orderRequest) {
        try {
            AftersaleOrder order = orderService.submitOrder(orderRequest);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<?> acceptOrder(@PathVariable String id) {
        try {
            AftersaleOrder order = orderService.acceptOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/inspection")
    public ResponseEntity<?> submitInspectionResult(
            @PathVariable String id,
            @RequestBody OrderService.InspectionResult result) {
        try {
            AftersaleOrder order = orderService.submitInspectionResult(id, result);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> customerApprove(
            @PathVariable String id,
            @RequestParam boolean approved) {
        try {
            AftersaleOrder order = orderService.customerApprove(id, approved);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/start-repair")
    public ResponseEntity<?> startRepair(@PathVariable String id) {
        try {
            AftersaleOrder order = orderService.startRepair(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete-repair")
    public ResponseEntity<?> completeRepair(@PathVariable String id) {
        try {
            AftersaleOrder order = orderService.completeRepair(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/ship")
    public ResponseEntity<?> shipOrder(
            @PathVariable String id,
            @RequestBody OrderService.ShippingInfo shippingInfo) {
        try {
            AftersaleOrder order = orderService.shipOrder(id, shippingInfo);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable String id) {
        try {
            AftersaleOrder order = orderService.completeOrder(id);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
